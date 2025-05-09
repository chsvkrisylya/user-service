package habittracker.userservice.repository;

import feign.Param;
import habittracker.userservice.model.PasswordResetToken;
import habittracker.userservice.model.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    @Query("SELECT t FROM PasswordResetToken t WHERE t.token = :token")
    Optional<PasswordResetToken> findByToken(@Param("token") String token);

    @Query("SELECT t FROM PasswordResetToken t WHERE t.user = :user")
    Optional<PasswordResetToken> findByUser(@Param("user") User user);

    @Transactional
    @Modifying
    @Query("DELETE FROM PasswordResetToken t WHERE t.user = :user")
    void deleteByUser(@Param("user") User user);

    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END FROM PasswordResetToken t WHERE t.user = :user")
    boolean existsByUser(@Param("user") User user);
}