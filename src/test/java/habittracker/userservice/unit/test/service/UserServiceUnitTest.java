package habittracker.userservice.unit.test.service;

import habittracker.userservice.audit.UserActionLog;
import habittracker.userservice.dto.UserDto;
import habittracker.userservice.model.Role;
import habittracker.userservice.model.User;
import habittracker.userservice.model.UserAvatar;
import habittracker.userservice.repository.RoleRepository;
import habittracker.userservice.repository.UserActionLogRepository;
import habittracker.userservice.repository.UserAvatarRepository;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Fail.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("dev")
class UserServiceUnitTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserActionLogRepository userActionLogRepository;

    @Mock
    private UserAvatarRepository userAvatarRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private User testUser2;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testUser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password");
        testUser.setId(111L);

        Role existingRole = new Role();
        existingRole.setName("ROLE_USER");

        Set<Role> roles = new HashSet<>();
        roles.add(existingRole);

        testUser.setRoles(roles);

        testUser2 = new User();
        testUser2.setUsername("testUser2");
        testUser2.setEmail("test2@example.com");
        testUser2.setPassword("password2");
        testUser2.setId(222L);

        Role anotherRole = new Role();
        anotherRole.setName("ROLE_ADMIN");

        Set<Role> roles2 = new HashSet<>();
        roles2.add(anotherRole);

        testUser2.setRoles(roles2);
    }

    @Test
    void loadUserByUsername() {
        when(userRepository.findByName(testUser.getUsername())).thenReturn(testUser);

        UserDetails userDetails = userService.loadUserByUsername(testUser.getUsername());

        assertThat(userDetails)
                .isNotNull()
                .satisfies(details -> {
                    assertThat(details.getUsername()).isEqualTo(testUser.getEmail());
                    assertThat(details.getPassword()).isEqualTo(testUser.getPassword());
                    assertThat(details.getAuthorities()).hasSameSizeAs(testUser.getRoles());
                });
        verify(userRepository, times(1)).findByName(testUser.getUsername());
    }

    @Test
    void loadUserByUsernameUserNotFound() {
        // Arrange
        when(userRepository.findByName(testUser.getUsername())).thenReturn(null);

        String testUserStr = testUser.getUsername();
        assertThatThrownBy(() -> userService.loadUserByUsername(testUserStr))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found" + testUserStr);  // <-- Измените сообщение

        verify(userRepository, times(1)).findByName(testUser.getUsername());
    }

    @Test
    void testCreateUser() {
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        userService.addUser("testUser", "password123", "test@test.com");

        verify(passwordEncoder).encode("password123");

        verify(userRepository).save(any(User.class));

        verify(userActionLogRepository).save(any(UserActionLog.class));
    }

    @Test
    void getUserByUserByName() {
        when(userRepository.findByName(testUser.getUsername())).thenReturn(testUser);

        User foundUser = userService.getUserByName(testUser.getUsername());

        assertThat(foundUser).isEqualTo(testUser);
        verify(userRepository, times(1)).findByName(testUser.getUsername());
    }

    @Test
    void updateUser() {
        String name = "name";
        String address = "address";

        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        userService.updateUser(name, address, testUser.getId());

        verify(userRepository, times(1)).save(testUser);
        assertThat(testUser.getName()).isEqualTo(name);
        assertThat(testUser.getAddress()).isEqualTo(address);
    }

    @Test
    void updateUserUserNotFound() {
        String name = "name";
        String address = "address";
        Long userId = 999L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(name, address, userId))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void banUser() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        userService.banUser(testUser.getId());

        verify(userRepository, times(1)).save(testUser);
        assertThat(testUser.isAccountNonLocked()).isFalse();
    }

    @Test
    void banUserUserNotFound() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.empty());

        Long userId = testUser.getId();
        assertThatThrownBy(() -> userService.banUser(userId))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");

        verify(userRepository, times(0)).save(any(User.class));
    }

    @Test
    void unbanUser() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        userService.unbanUser(testUser.getId());

        verify(userRepository, times(1)).save(testUser);
        assertThat(testUser.isAccountNonLocked()).isTrue();
    }

    @Test
    void unbanUserUserNotFound() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.empty());

        Long userId = testUser.getId();
        assertThatThrownBy(() -> userService.unbanUser(userId))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");

        verify(userRepository, times(0)).save(any(User.class));
    }

    @Test
    void getUserById() {
        when(userRepository.findByIdWithRoles(testUser.getId())).thenReturn(Optional.of(testUser));

        User result = userService.getUserById(testUser.getId());

        assertThat(result)
                .isNotNull()
                .satisfies(user -> {
                    assertThat(user).isEqualTo(testUser);
                    assertThat(user.getUsername()).isEqualTo("testUser");
                    assertThat(user.getEmail()).isEqualTo("test@example.com");
                    assertThat(user.getPassword()).isEqualTo("password");
                    assertThat(user.getRoles()).isNotNull();
                    assertThat(user.getRoles()).anyMatch(role -> role.getName().equals("ROLE_USER"));
                });

        verify(userRepository, times(1)).findByIdWithRoles(testUser.getId());
    }

    @Test
    void getUserByIdUserNotFound() {
        when(userRepository.findByIdWithRoles(testUser.getId())).thenReturn(Optional.empty());

        Long userId = testUser.getId();
        assertThatThrownBy(() -> userService.getUserById(userId))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");

        verify(userRepository, times(1)).findByIdWithRoles(testUser.getId());
    }

    @Test
    void getAllUsers() {
        List<User> mockUsers = Arrays.asList(testUser, testUser2);

        when(userRepository.findAll()).thenReturn(mockUsers);

        List<User> result = userService.getAllUsers();

        assertThat(result)
                .hasSize(2)
                .containsExactly(testUser, testUser2);

        verify(userRepository, times(1)).findAll();
    }

    @Test
    void deleteUser() {
        doNothing().when(userRepository).deleteById(testUser.getId());

        userService.deleteUser(testUser.getId());

        verify(userRepository, times(1)).deleteById(testUser.getId());
    }

    @Test
    void assignRoleToUser() {
        Role newRole = new Role();
        newRole.setName("ROLE_TEST");

        when(userRepository.findByEmailWithRoles(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(roleRepository.findByName(newRole.getName())).thenReturn(null);
        when(roleRepository.save(any(Role.class))).thenReturn(newRole);

        userService.assignRoleToUser(testUser.getEmail(), newRole);

        verify(roleRepository, times(1)).save(newRole); // Проверяем, что новая роль сохранена
        verify(userRepository, times(1)).save(testUser); // Проверяем, что пользователь обновлен

        assertThat(testUser.getRoles())
                .hasSize(2)
                .contains(newRole);
    }

    @Test
    void assignRoleToUserUserNotFound() {
        Role newRole = new Role();
        newRole.setName("ROLE_TEST");

        when(userRepository.findByEmailWithRoles(testUser.getEmail())).thenReturn(Optional.empty());

        String email = testUser.getEmail();
        assertThatThrownBy(() -> userService.assignRoleToUser(email, newRole))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void uploadAvatarSuccessfully() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);

        when(mockFile.getContentType()).thenReturn("image/png");
        when(mockFile.getBytes()).thenReturn(new byte[]{1, 2, 3});
        when(userRepository.findByName(testUser.getUsername())).thenReturn(testUser);
        when(userAvatarRepository.findByUserId(testUser.getId())).thenReturn(null);

        when(userAvatarRepository.save(any(UserAvatar.class)))
                .thenAnswer(invocation -> {
                    UserAvatar avatar = invocation.getArgument(0);
                    avatar.setId("test-avatar-id");
                    return avatar;
                });

        String avatarId = userService.uploadAvatar(testUser.getUsername(), mockFile);

        assertThat(avatarId).isEqualTo("test-avatar-id");
        verify(userAvatarRepository, times(1)).save(any(UserAvatar.class));
    }

    @Test
    void verifyCredentialsSuccessully() {
        //Given
        String username = testUser.getUsername();
        String correctPassword = "correctPassword";

        //When
        when(userRepository.findByName(username)).thenReturn(testUser);
        when(passwordEncoder.matches(correctPassword, testUser.getPassword())).thenReturn(true);

        //Then
        UserDto userDto = userService.verifyCredentials(username, correctPassword);
        assertThat(userDto).isNotNull();
        assertThat(userDto.username()).isEqualTo(username);
        assertThat(userDto.roles()).contains("ROLE_USER");
    }

    @Test
    void verifyCredentialsWhenPasswordIsInvalid() {
        String username = testUser.getUsername();
        String rawPassword = "wrongPassword";
        String encodedPassword = testUser.getPassword();

        when(userRepository.findByName(username)).thenReturn(testUser);
        when(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(false);

        assertThatThrownBy(() ->
                userService.verifyCredentials(testUser.getUsername(), rawPassword))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("status", HttpStatus.UNAUTHORIZED);
        verify(passwordEncoder).matches(rawPassword, encodedPassword);
    }

    @Test
    void verifyCredentialsUserNotFound() {
        //Given
        String username = "someUser";
        String somePassword = "somePassword";

        //When
        when(userRepository.findByName(username)).thenReturn(null);

        //Then
        try {
            userService.verifyCredentials(username, somePassword);
            fail("ResponseStatusException was not thrown");
        } catch (ResponseStatusException e) {
            assertThat(e).isInstanceOf(ResponseStatusException.class);
            assertThat(e).hasFieldOrPropertyWithValue("status", HttpStatus.NOT_FOUND);
        }
    }

    @Test
    void getUserDtoByUsernameSuccessfully() {
        //Given
        String username = testUser.getUsername();

        //When
        when(userRepository.findByName(username)).thenReturn(testUser);

        //Then
        UserDto userDto = userService.getUserDtoByUsername(username);
        assertThat(userDto).isNotNull();
        assertThat(userDto.username()).isEqualTo(username);
        assertThat(userDto.roles()).contains("ROLE_USER");
    }
}