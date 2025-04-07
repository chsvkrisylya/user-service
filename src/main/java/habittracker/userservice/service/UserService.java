package habittracker.userservice.service;

import habittracker.userservice.dto.UserDto;
import habittracker.userservice.model.Role;
import habittracker.userservice.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface UserService extends UserDetailsService {
    User addUser(String username, String password, String email);

    void updateUser(String username, String address, Long id);

    void banUser(Long id);

    void unbanUser(Long id);

    User getUserById(long id);

    User getUserByName(String name);

    List<User> getAllUsers();

    void deleteUser(long id);

    void assignRoleToUser(String email, Role role);

    String uploadAvatar(String username, MultipartFile file) throws IOException;

    UserDto getUserDtoByUsername(String username);
}
