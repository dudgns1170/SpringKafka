package com.example.emailsendproducer;

import org.springframework.boot.json.JsonParseException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class EmailService {
                   //객체         key  , value
    private final KafkaTemplate<String, String> kafkaTemplate;

    public EmailService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEmail(SendEmailRequestDto req){
        EmailSendMessage emailSendMessage = new EmailSendMessage(
                req.getFrom(),
                req.getTo(),
                req.getSubject(),
                req.getBody()
        );

        this.kafkaTemplate.send("email.send", toJsonString(emailSendMessage));
    }
    public String toJsonString(Object object){
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsString(object);
        }
        catch (JsonParseException e){
            throw new RuntimeException("직렬화 실패");
        }

    }
}
