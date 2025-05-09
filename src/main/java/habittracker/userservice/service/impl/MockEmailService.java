package habittracker.userservice.service.impl;

import habittracker.userservice.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Slf4j
@Primary
@Service
public class MockEmailService implements EmailService {

    @Override
    public void sendEmail(SimpleMailMessage message) {
        log.info("\n=== MOCK EMAIL ===\nTo: {}\nSubject: {}\nText:\n{}\n================",
                Arrays.toString(message.getTo()),
                message.getSubject(),
                message.getText());
    }
}