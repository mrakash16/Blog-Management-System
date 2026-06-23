package com.blog.management.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void notifyPostAuthorForNewComment(String authorEmail, String postTitle) {
        if (authorEmail == null || authorEmail.isBlank()) {
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(authorEmail);
            message.setSubject("New comment on your post");
            message.setText("A new comment was added to your post: " + postTitle);
            mailSender.send(message);

        } catch (Exception ex) {
            System.err.println("Failed to send email: "+ ex.getMessage());
        }
    }

}
