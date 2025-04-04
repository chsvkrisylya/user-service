package habittracker.userservice.repository;

import habittracker.userservice.model.UserAvatar;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserAvatarRepository extends MongoRepository<UserAvatar, String> {
    UserAvatar findByUserId(Long userId);
}