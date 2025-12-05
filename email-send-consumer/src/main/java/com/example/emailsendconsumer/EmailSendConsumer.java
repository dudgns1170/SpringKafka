package com.example.emailsendconsumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Service;

@Service
public class EmailSendConsumer {
    @KafkaListener(topics = "email.send", groupId = "email-send-group")
    @RetryableTopic(attempts = "5")
    public void consume(String message) {
        EmailSendMessage emailSendMessage = EmailSendMessage.fromJson(message);
        
        // 이메일 발송 로직 (실제 구현 시 SMTP 연동)
        // 실패 시 @RetryableTopic에 의해 자동 재시도 (최대 5회)
        // 재시도 실패 시 DLT(Dead Letter Topic)로 이동하여 별도 관리
        processEmail(emailSendMessage);
    }
    
    private void processEmail(EmailSendMessage emailSendMessage) {
        // 실제 이메일 발송 로직 구현 위치
        // ex) JavaMailSender, AWS SES 등 연동
    }

}
