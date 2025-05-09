package habittracker.userservice.service.impl;

import habittracker.userservice.model.PasswordResetToken;
import habittracker.userservice.model.User;
import habittracker.userservice.repository.PasswordResetTokenRepository;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.EmailService;
import habittracker.userservice.service.PasswordResetService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class PasswordResetServiceImpl implements PasswordResetService {
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    @Value("${app.password-reset.base-url}")
    private String baseResetUrl;

    @Autowired
    public PasswordResetServiceImpl(PasswordResetTokenRepository passwordResetTokenRepository,
                                    UserRepository userRepository, @Lazy PasswordEncoder passwordEncoder,
                                    EmailService emailService) {
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Override
    public void forgotPassword(String email) throws Exception {
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new RuntimeException("User with email " + email + " not found"));

        // Удаляем старые токены
        passwordResetTokenRepository.deleteByUser(user);

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken(token, user);
        passwordResetTokenRepository.save(resetToken);

        String resetUrl = baseResetUrl + "/reset-password?token=" + token;
        sendPasswordResetEmail(user.getEmail(), resetUrl);
    }

    @Override
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        // Проверка на истекший токен
        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            LOGGER.warn("Attempt to reset password with expired token");
            return; // Если токен истек, ничего не делаем
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Логирование успешного сброса пароля
        LOGGER.info("Password reset successfully for user {}", user.getEmail());
    }

    @Override
    public void sendPasswordResetEmail(String to, String resetUrl) throws Exception {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Password Reset Request");
        message.setText("To reset your password, click the link below:\n" + resetUrl);

        emailService.sendEmail(message);
    }
}
