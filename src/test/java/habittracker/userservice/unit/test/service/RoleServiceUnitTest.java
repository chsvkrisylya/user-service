package habittracker.userservice.unit.test.service;

import habittracker.userservice.model.Role;
import habittracker.userservice.repository.RoleRepository;
import habittracker.userservice.service.impl.RoleServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleServiceUnitTest {
    @Mock
    private RoleRepository roleRepository;
    @InjectMocks
    private RoleServiceImpl roleService;

    private Role role;

    private String testname;

    @Test
    void getRoleByNameTest() {
        testname = "USER";
        role = new Role();
        role.setName("USER");
        when(roleRepository.findByName(testname)).thenReturn(role);
        Role result = roleService.getRoleByName(testname);
        assertThat(result)
                .isNotNull()
                .extracting(Role::getName)
                .isEqualTo(testname);
    }

    @Test
    void getRoleByNameWithExceptionTest() {
        when(roleRepository.findByName("ROLE_UNKNOWN")).thenReturn(null);
        assertThatThrownBy(() -> roleService.getRoleByName("ROLE_UNKNOWN"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("Role not found");
    }
}

