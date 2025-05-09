package habittracker.userservice.service;

public interface PasswordResetService {
    void forgotPassword(String email) throws Exception;

    void resetPassword(String token, String newPassword);

    void sendPasswordResetEmail(String to, String resetUrl) throws Exception;
}
