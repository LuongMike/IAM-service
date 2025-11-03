package com.team4.LaboratoryManagement.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Override
    public void sendPasswordResetEmail(String to, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Yêu cầu đặt lại mật khẩu - Laboratory Manegement");

        String resetUrl = frontendUrl + "/reset-password?token=" +token;

        message.setText("Bạn đã yêu cầu đặt lại mật khẩu của mình.\n\n"
                + "Vui lòng nhấp vào liên kết dưới đây để đặt lại mật khẩu:\n"
                + resetUrl + "\n\n"
                + "Nếu bạn không yêu cầu điều này, vui lòng bỏ qua email này. "
                + "Liên kết sẽ hết hạn sau 5 phút.");

        mailSender.send(message);
    }
}
