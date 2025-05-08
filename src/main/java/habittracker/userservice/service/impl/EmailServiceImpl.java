package habittracker.userservice.service.impl;

import habittracker.userservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;

    @Override
    public void sendEmail(SimpleMailMessage message) throws Exception {
        try {
            mailSender.send(message);
            log.info("Email sent to {}", Arrays.toString(message.getTo()));
        } catch (MailException e) {
            log.error("Failed to send email to {}", Arrays.toString(message.getTo()), e);
            throw new Exception("Failed to send email", e);
        }
    }
}