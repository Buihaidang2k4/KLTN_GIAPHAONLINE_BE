# Thông báo realtime

![Sơ đồ luồng thông báo realtime](images/realtime-notification-flow.png)

## Nguyên tắc

Bảng `notifications` là nguồn dữ liệu. Tin đẩy qua WebSocket **chỉ là tín hiệu** "có thông báo mới", không mang
nội dung: `{"notificationId": 12}`. Trình duyệt nhận được tín hiệu thì gọi REST để tải lại danh sách và số chưa đọc.

Vì vậy tin đẩy có mất thì thông báo vẫn còn, và phần này không cần outbox như [email](email-outbox.md): trình duyệt
lúc nào cũng hỏi lại được.

## Đường bình thường

1. Nghiệp vụ lưu dòng `notifications` trong cùng transaction.
2. Commit xong, `NotificationServiceImpl` đẩy tín hiệu. Đẩy lỗi chỉ ghi log, không làm hỏng nghiệp vụ.
3. RabbitMQ (STOMP, cổng 61613) chuyển tới đúng người nhận (`/user/queue/notifications`).
4. Trình duyệt nhận qua `/api/ws` (SockJS). Đăng nhập được kiểm tra bằng cookie lúc bắt tay.
5. Frontend gọi REST tải lại.

## Khi kết nối đứt

Mất mạng, khởi động lại backend hoặc RabbitMQ đều làm đứt socket của trình duyệt.

| | Frontend làm gì |
|---|---|
| Nối lại | Tự thử lại sau 5, 10, 20 rồi tối đa 30 giây một lần. |
| Trong lúc đứt | Hỏi REST mỗi 60 giây (tạm dừng khi tab bị ẩn). Nếu access token đã hết hạn thì lần hỏi này làm mới token, nhờ đó lần nối sau được chấp nhận. |
| Vừa nối được | Tải lại ngay một lần, vì tín hiệu trong lúc đứt đã mất. |

Chuông thông báo hiện lại (đổi layout) thì cũng tải lại.

Các file liên quan ở frontend: `shared/composables/websocket/useWebSocket.ts`,
`widgets/notification-dropdown/ui/NotificationDropdown.vue`, `entities/notification/api/useNotification.ts`.

## Cấu hình

**RabbitMQ phải bật plugin `rabbitmq_stomp`.**

- Docker Compose: đã khai báo trong `rabbitmq/enabled_plugins`.
- Container có sẵn: `docker exec rabbitmq rabbitmq-plugins enable rabbitmq_stomp`, và mở cổng 61613.

**Backend** kết nối STOMP qua các biến (mặc định `localhost`, `61613`, `guest`, `guest`):
`APP_WEBSOCKET_STOMP_HOST`, `APP_WEBSOCKET_STOMP_PORT`, `APP_WEBSOCKET_STOMP_USERNAME`,
`APP_WEBSOCKET_STOMP_PASSWORD`.

**Khi triển khai thật** (không còn proxy của Vite), reverse proxy phải chuyển `/api/ws` sang `/ws` của backend và
cho phép nâng cấp kết nối (`Upgrade`, `Connection`). Repo chưa có cấu hình này.

## Giới hạn

- Chỉ chạy **một** backend. Từ hai instance trở lên cần cấu hình thêm `userDestinationBroadcast` và
  `userRegistryBroadcast` thì tín hiệu mới tới được người dùng đang nối vào instance khác.
- "Đăng xuất tất cả thiết bị" không ngắt socket đang mở. Thiết bị đó chỉ nhận được tín hiệu, còn gọi REST để lấy
  nội dung thì bị từ chối.
- Request bắt tay `/api/ws` cũng tính vào giới hạn 50 request mỗi phút của một IP.
