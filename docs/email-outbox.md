# Luồng gửi email (Transactional Outbox)

![Sơ đồ luồng gửi email với outbox](images/email-outbox-flow.png)

## Vì sao cần outbox

Trước đây listener chờ nghiệp vụ commit xong mới đẩy mail thẳng vào RabbitMQ. Nếu lúc đó RabbitMQ lỗi thì mail
mất mà không để lại dấu vết; mail gửi hỏng nằm trong dead letter queue cũng không ai biết.

Outbox là một bảng (`email_outbox`) ghi lại **ý định gửi mail** trong cùng transaction với dữ liệu nghiệp vụ.
Nghiệp vụ commit thì chắc chắn có phiếu gửi mail; nghiệp vụ rollback thì không có phiếu nào.

## Luồng thành công

1. Người dùng thao tác (đăng ký, quên mật khẩu, mời thành viên) hoặc job 7h sáng nhắc sự kiện.
2. **Một transaction** ghi dữ liệu nghiệp vụ và một phiếu `email_outbox` trạng thái `PENDING`.
3. `EmailOutboxRelay` đẩy phiếu vào `email.queue`: đẩy ngay sau commit, và có job quét mỗi 10 giây để bắt những
   phiếu bị sót. Chỉ khi RabbitMQ **xác nhận đã nhận** thì phiếu mới thành `PUBLISHED`.
4. `EmailConsumer` kiểm tra phiếu (đã xong hoặc quá hạn thì bỏ qua), rồi gửi qua SMTP.
5. Gửi được thì phiếu thành `SENT` và xoá `payload` (nội dung có thể chứa OTP, token).

## Khi lỗi

| Lỗi ở đâu | Xử lý |
|---|---|
| RabbitMQ không nhận | Phiếu vẫn `PENDING`, 30 giây sau đẩy lại. Không tính vào số lần thử. Người dùng không thấy lỗi. |
| SMTP lỗi | Consumer thử 5 lần liền (cách 1, 2, 4, 8 giây). Hết thì message vào `email.dead.letter.queue`. |
| Message nằm trong `email.queue` quá 10 phút | Cũng vào dead letter queue, tính là một đợt thất bại. |

`EmailDeadLetterConsumer` đọc dead letter queue và quyết định:

- còn lượt và còn hạn: phiếu về `PENDING`, hẹn giờ thử lại (quay về bước 3);
- hết lượt: `DEAD`;
- đã quá hạn, hoặc lần thử kế tiếp sẽ quá hạn: `EXPIRED`.

| Loại mail (`email_type`) | Hạn gửi | Hẹn giờ thử lại |
|---|---|---|
| `PASSWORD_RESET`, `OTP` | 5 phút (bằng hạn của mã) | 30 giây, 1 phút, 2 phút |
| `INVITATION` | theo hạn của lời mời | 1 phút, 5 phút, 30 phút, 2 giờ |
| `FAMILY_EVENT_REMINDER` | hết ngày diễn ra sự kiện | 1 phút, 5 phút, 30 phút, 2 giờ |
| `VERIFY_ACCOUNT`, `WELCOME` | 24 giờ | 1 phút, 5 phút, 30 phút, 2 giờ |

## Cảnh báo

`EmailFailureAlertJob` chạy mỗi 5 phút, gom các phiếu `DEAD` (và `EXPIRED` do gửi lỗi) chưa báo:

- thông báo trong app cho mọi tài khoản `SYSTEM_ADMIN` (loại `EMAIL_DELIVERY_FAILED`, kèm lỗi gần nhất);
- tin nhắn Telegram, chỉ gồm số lượng và loại mail.

Cảnh báo không đi qua `email.queue`, vì đó chính là thứ đang hỏng. Khi RabbitMQ tắt, thông báo vẫn được lưu
nhưng không đẩy realtime được (realtime cũng chạy qua RabbitMQ), nên Telegram là kênh nên bật.

## Trạng thái phiếu

| `status` | Ý nghĩa | `is_active` |
|---|---|---|
| `PENDING` | chờ đẩy vào hàng đợi (mới ghi hoặc đang hẹn giờ) | 1 |
| `PUBLISHED` | RabbitMQ đã nhận, chờ gửi | 1 |
| `SENT` | đã gửi | 0 |
| `DEAD` | hết lượt thử, cần người xử lý | 0 |
| `EXPIRED` | quá hạn, gửi nữa cũng vô ích | 0 |

Phiếu `PUBLISHED` quá 30 phút không có kết quả (ví dụ hàng đợi bị xoá) sẽ được đẩy lại.

Đảm bảo gửi là **ít nhất một lần**: nếu ứng dụng chết đúng lúc SMTP đã nhận mail nhưng phiếu chưa kịp ghi
`SENT`, người nhận có thể nhận hai mail.

## Triển khai

**1. Database đã có sẵn:** chạy một lần
`src/main/resources/db/migration/V20261224002__Add_email_delivery_failed_notification_type.sql`.
Flyway đang tắt và `ddl-auto=update` không sửa được check constraint của `notifications.type`; bỏ qua bước này thì
thông báo cho admin sẽ lỗi. Bảng `email_outbox` thì Hibernate tự tạo.

**2. Telegram (không bắt buộc):** đặt biến môi trường `TELEGRAM_BOT_TOKEN` và `TELEGRAM_CHAT_ID`. Để trống thì
chỉ báo trong app.

**3. Cấu hình** (`application.properties`):

```properties
app.email.outbox.sweep-interval=PT10S
app.email.outbox.alert-interval=PT5M
app.email.outbox.retry-delays=1m,5m,30m,2h
app.email.outbox.otp-retry-delays=30s,1m,2m
```

**4. Message lỗi cũ** đang nằm trong dead letter queue sẽ được đọc ra khi ứng dụng khởi động, lưu thành phiếu
`DEAD` và báo cho admin. Chúng không tự gửi lại.

## Vận hành

Xem các mail gửi hỏng:

```sql
SELECT id, email_type, recipient_email, status, attempts, last_error, created_at, expires_at
FROM email_outbox
WHERE status IN ('DEAD', 'EXPIRED')
ORDER BY id DESC;
```

Sau khi sửa được nguyên nhân (ví dụ đổi lại mật khẩu SMTP), cho gửi lại các phiếu `DEAD` còn hạn:

```sql
UPDATE email_outbox
SET status = 'PENDING', is_active = 1, attempts = 0, next_attempt_at = now(), alerted_at = NULL
WHERE status = 'DEAD' AND expires_at > now();
```

## Thêm một loại mail mới

1. Tạo lớp kế thừa `EmailBase`, thêm một dòng vào enum `EmailType` (lớp, hạn gửi, có cần thử lại gấp không).
2. Thêm handler và một `@RabbitHandler` trong `EmailConsumer`.
3. Ghi phiếu bằng `EmailOutboxService.enqueue(...)` bên trong transaction của nghiệp vụ. Không gọi thẳng
   `EmailProducer`.
