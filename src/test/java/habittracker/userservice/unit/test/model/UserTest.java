package habittracker.userservice.unit.test.model;

import habittracker.userservice.model.Role;
import habittracker.userservice.model.User;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class UserTest {

    @Test
    void testGettersAndSetters() {
        User user = new User();

        user.setId(1L);
        user.setUsername("TestUser");
        user.setPassword("Pass123");
        user.setEmail("test@test.com");
        user.setName("mr mr");
        user.setAddress("123 Main Street");
        user.setAvatarUrl("https://example.com/avatar.png");

        Role role1 = new Role();
        role1.setId(1L);
        role1.setName("ROLE_USER");

        Role role2 = new Role();
        role2.setId(2L);
        role2.setName("ROLE_ADMIN");

        Set<Role> roles = new HashSet<>();
        roles.add(role1);
        roles.add(role2);
        user.setRoles(roles);

        user.setAccountNonExpired(false);
        user.setAccountNonLocked(false);
        user.setCredentialsNonExpired(false);
        user.setEnabled(false);

        assertEquals(1L, user.getId());
        assertEquals("TestUser", user.getUsername());
        assertEquals("Pass123", user.getPassword());
        assertEquals("test@test.com", user.getEmail());
        assertEquals("mr mr", user.getName());
        assertEquals("123 Main Street", user.getAddress());
        assertEquals("https://example.com/avatar.png", user.getAvatarUrl());
        assertEquals(roles, user.getRoles());

        assertFalse(user.isAccountNonExpired());
        assertFalse(user.isAccountNonLocked());
        assertFalse(user.isCredentialsNonExpired());
        assertFalse(user.isEnabled());
    }

    @Test
    void testAuthoritiesReturnRoles() {
        User user = new User();

        Role role = new Role();
        role.setName("ROLE_TEST");

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        assertTrue(user.getAuthorities().contains(role), "Authorities must include the role");
    }

    @Test
    void testEqualsAndHashCode() {
        User user1 = new User();
        user1.setId(1L);
        user1.setUsername("User1");

        User user2 = new User();
        user2.setId(1L);
        user2.setUsername("User1");

        assertEquals(user1, user2, "Users with same id and username should be equal");
        assertEquals(user1.hashCode(), user2.hashCode(), "HashCodes must match for equal users");
    }

    @Test
    void testToStringExcludesRolesAndUserActionLog() {
        User user = new User();
        user.setId(10L);
        user.setUsername("MyTestUser");
        user.setEmail("test@mail.com");

        Role role = new Role();
        role.setName("ROLE_GUEST");

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        String toString = user.toString();

        assertTrue(toString.contains("MyTestUser"), "toString must include username");
        assertFalse(toString.contains("roles"), "toString must exclude roles (because of @ToString.Exclude)");
        assertFalse(toString.contains("userActionLog"),
                "toString must exclude userActionLog (because of @ToString.Exclude)");
    }
}

