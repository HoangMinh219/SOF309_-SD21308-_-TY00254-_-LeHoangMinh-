package com.polycoffee.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/** Gửi mail qua SMTP, cấu hình trong mail.properties (xem mail.properties.example). */
public class SmtpMailSender implements MailSender {

    @Override
    public void send(String to, String subject, String body) {
        Properties config = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("mail.properties")) {
            if (in == null) {
                throw new IllegalStateException("Chưa cấu hình mail.properties");
            }
            config.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được mail.properties", e);
        }
        Properties smtp = new Properties();
        smtp.put("mail.smtp.host", config.getProperty("mail.host"));
        smtp.put("mail.smtp.port", config.getProperty("mail.port", "587"));
        smtp.put("mail.smtp.auth", "true");
        smtp.put("mail.smtp.starttls.enable", "true");
        Session session = Session.getInstance(smtp, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(config.getProperty("mail.username"), config.getProperty("mail.password"));
            }
        });
        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(config.getProperty("mail.from", config.getProperty("mail.username"))));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject, "UTF-8");
            message.setText(body, "UTF-8");
            Transport.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Gửi email thất bại: " + e.getMessage(), e);
        }
    }
}
