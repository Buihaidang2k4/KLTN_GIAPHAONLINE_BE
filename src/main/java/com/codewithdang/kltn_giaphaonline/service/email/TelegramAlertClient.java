package com.codewithdang.kltn_giaphaonline.service.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Map;

/** Kênh cảnh báo nằm ngoài email, dùng được cả khi SMTP đang hỏng. */
@Slf4j
@Component
public class TelegramAlertClient {

    private final String botToken;
    private final String chatId;
    private final RestClient restClient;

    public TelegramAlertClient(@Value("${app.alert.telegram.bot-token:}") String botToken,
                               @Value("${app.alert.telegram.chat-id:}") String chatId) {
        this.botToken = botToken;
        this.chatId = chatId;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .baseUrl("https://api.telegram.org")
                .build();
    }

    /** true nếu Telegram đã nhận; false nếu chưa cấu hình hoặc gửi lỗi. */
    public boolean send(String text) {
        if (botToken.isBlank() || chatId.isBlank()) return false;
        try {
            restClient.post()
                    .uri("/bot{token}/sendMessage", botToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("chat_id", chatId, "text", text))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception e) {
            // Không log message của exception: URL trong đó chứa bot token.
            log.warn("Telegram alert failed: {}", e.getClass().getSimpleName());
            return false;
        }
    }
}
