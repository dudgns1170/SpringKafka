package com.example.emailsendconsumer;

import org.springframework.boot.json.JsonParseException;
import tools.jackson.databind.ObjectMapper;

public class EmailSendMessage {
    private String from;
    private String to;
    private String subject;
    private String body;

    //역직렬화를 위한 빈생성자 생성
    public EmailSendMessage() {
    }

    //전체생성자를 위한 생성자 생성
    public EmailSendMessage(String from, String to, String subject, String body) {
        this.from = from;
        this.to = to;
        this.subject = subject;
        this.body = body;
    }
    //json값을 역직렬화 변환 메서드
    public static EmailSendMessage fromJson(String json) {
        try {
            ObjectMapper op = new ObjectMapper();
            return op.readValue(json, EmailSendMessage.class);

        }catch (JsonParseException e) {
            throw new RuntimeException("json파싱 실패");
        }
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }
}
