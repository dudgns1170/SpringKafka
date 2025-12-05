package com.example.emailsendproducer;

public class EmailSendMessage {
    // Kafka에 전달할 메시지 객체
    private String from;    // 발신자
    private String to;      // 수신자
    private String subject; //이메일 제목
    private String body;

    public EmailSendMessage(String from, String to, String subject, String body) {
        this.from = from;
        this.to = to;
        this.subject = subject;
        this.body = body;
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
