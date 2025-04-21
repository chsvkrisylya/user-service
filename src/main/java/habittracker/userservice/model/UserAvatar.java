package habittracker.userservice.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "user_avatars")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserAvatar {

    @Id
    private String id;

    private Long userId;

    private byte[] avatarData;
}
