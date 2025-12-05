package com.example.emailsendproducer;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emails")

public class EmailController {
    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }
    /**
     * Sends an email based on the provided email request.
     *
     * @param emailRequest The email request containing the recipient's email address and the email content.
     * @return A ResponseEntity containing a message indicating that the email was sent successfully.
     */
    @PostMapping
    public ResponseEntity<String>sendEmail(@RequestBody SendEmailRequestDto sendEmailRequestDto){

        emailService.sendEmail(sendEmailRequestDto);
        return ResponseEntity.ok("Email sent successfully");
    }

}
