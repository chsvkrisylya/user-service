package habittracker.userservice.service.impl;

import habittracker.userservice.audit.UserActionLog;
import habittracker.userservice.dto.UserDto;
import habittracker.userservice.model.Role;
import habittracker.userservice.model.User;
import habittracker.userservice.model.UserAvatar;
import habittracker.userservice.repository.RoleRepository;
import habittracker.userservice.repository.UserActionLogRepository;
import habittracker.userservice.repository.UserAvatarRepository;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService, UserDetailsService {

    private static final String USER_NOT_FOUND_MESSAGE = "User not found";
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserAvatarRepository userAvatarRepository;
    private UserActionLogRepository userActionLogRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           @Lazy PasswordEncoder passwordEncoder,
                           UserActionLogRepository userActionLogRepository, RoleRepository roleRepository,
                           UserAvatarRepository userAvatarRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userActionLogRepository = userActionLogRepository;
        this.roleRepository = roleRepository;
        this.userAvatarRepository = userAvatarRepository;
    }

    public UserDto verifyCredentials(String username, String password) {
        try {
            User user = userRepository.findByName(username);
            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            }
            Set<String> roles = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());
            return new UserDto(user.getUsername(), roles);
        } catch (ResponseStatusException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @Override
    public UserDto getUserDtoByUsername(String username) {
        try {
            User user = userRepository.findByName(username);
            return convertToDto(user);
        } catch (ResponseStatusException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private UserDto convertToDto(User user) {
        return new UserDto(
                user.getUsername(),
                user.getRoles().stream()
                        .map(this::convertRoleToString)
                        .collect(Collectors.toSet())
        );
    }

    private String convertRoleToString(Role role) {
        return role.getName(); // Получаем имя роли из Entity
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByName(username);
        if (user == null) {
            throw new UsernameNotFoundException(USER_NOT_FOUND_MESSAGE + username);
        }

        Set<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toSet());

        return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), authorities);
    }

    @Override
    public User addUser(String username, String password, String email) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        userRepository.save(user);
        userRepository.flush();

        UserActionLog userActionLog = new UserActionLog();
        userActionLog.setUser(user); // Теперь user имеет id
        user.setUserActionLog(userActionLog);

        userActionLogRepository.save(userActionLog);
        return user;
    }

    @Override
    public User getUserByName(String name) {
        return userRepository.findByName(name);
    }

    @Override
    public void updateUser(String name, String address, Long id) {
        if (name == null || name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }

        User user = userRepository.findById(id).orElseThrow(() ->
                new UsernameNotFoundException(USER_NOT_FOUND_MESSAGE));

        user.setName(name);
        user.setAddress(address);
        userRepository.save(user);
    }

    @Override
    public void banUser(Long id) {
        Optional<User> userBan = userRepository.findById(id);
        if (userBan.isPresent()) {
            userBan.get().setAccountNonLocked(false);
        } else {
            throw new UsernameNotFoundException(USER_NOT_FOUND_MESSAGE);
        }
        userRepository.save(userBan.get());
    }

    @Override
    public void unbanUser(Long id) {
        Optional<User> userBan = userRepository.findById(id);
        if (userBan.isPresent()) {
            userBan.get().setAccountNonLocked(true);
        } else {
            throw new UsernameNotFoundException(USER_NOT_FOUND_MESSAGE);
        }
        userRepository.save(userBan.get());
    }

    @Override
    public User getUserById(long id) {
        Optional<User> user = userRepository.findByIdWithRoles(id);
        if (user.isPresent()) {
            return user.get();
        }
        throw new UsernameNotFoundException(USER_NOT_FOUND_MESSAGE);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public void deleteUser(long id) {
        userRepository.deleteById(id);
    }

    @Override
    public void assignRoleToUser(String email, Role role) {
        Role existingRole = roleRepository.findByName(role.getName());
        if (existingRole == null) {
            existingRole = roleRepository.save(role);
        }

        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND_MESSAGE));

        user.getRoles().add(existingRole);
        userRepository.save(user);
    }

    @Override
    public String uploadAvatar(String username, MultipartFile file) throws IOException {
        String contentType = file.getContentType();
        if (contentType == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file type: Content type is null");
        }
        if (!contentType.startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid file type: Only image files are allowed");
        }

        User user = userRepository.findByName(username);

        if (user == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        byte[] avatarData = file.getBytes();

        UserAvatar userAvatar = userAvatarRepository.findByUserId(user.getId());
        if (userAvatar == null) {
            userAvatar = new UserAvatar();
            userAvatar.setUserId(user.getId());
        }
        userAvatar.setAvatarData(avatarData);

        userAvatarRepository.save(userAvatar);

        return userAvatar.getId();
    }

}
