package com.jagadesh.notificationservice.service;

import com.jagadesh.notificationservice.exception.MailNotFoundException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendWelcomeNotification(String emailId, String userName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(emailId);
            message.setSubject("Welcome to Our Service!");
            message.setText("Dear " + userName + ",\n\nWelcome to our E-Commerce Service! We're glad to have you on board.\n\nBest regards,\nThe Team");
            mailSender.send(message);
        }catch(MailNotFoundException e) {
            throw new MailNotFoundException("Email address not found: " + emailId);
        }
    }

    public void sendPasswordResetNotification(String emailId, String resetLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(emailId);
            message.setSubject("Password Reset Request");
            message.setText("Dear User,\n\n\nWe received a request to reset your password. Please use the following link to set a new password:\n\n" + resetLink + "\n\nIf you did not request a password reset, please ignore this email.\n\n\nBest regards,\nThe Team");
            mailSender.send(message);
        }catch(MailNotFoundException e) {
            throw new MailNotFoundException("Email address not found: " + emailId);
        }
    }

    public void sendPasswordChangeNotification(String emailId) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(emailId);
            message.setSubject("Password Changed Successfully");
            message.setText("Dear User,\n\n\nThis is a confirmation that your password has been changed successfully. If you did not make this change, please contact our support team immediately.\n\n\nBest regards,\nThe Team");
            mailSender.send(message);
        }catch(MailNotFoundException e) {
            throw new MailNotFoundException("Email address not found: " + emailId);
        }
    }
}
