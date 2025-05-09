package habittracker.userservice.unit.test.model;

import habittracker.userservice.model.Role;
import habittracker.userservice.model.User;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RoleTest {

    @Test
    void testGettersAndSetters() {
        Role role = new Role();

        role.setId(1L);
        role.setName("ROLE_ADMIN");
        role.setDescription("Administrator role");

        User user1 = new User();
        user1.setId(100L);

        User user2 = new User();
        user2.setId(200L);

        Set<User> userSet = new HashSet<>();
        userSet.add(user1);
        userSet.add(user2);
        role.setUsers(userSet);

        assertEquals(1L, role.getId());
        assertEquals("ROLE_ADMIN", role.getName());
        assertEquals("Administrator role", role.getDescription());
        assertEquals(2, role.getUsers().size());
    }

    @Test
    void testGetAuthority() {
        Role role = new Role();
        role.setName("ROLE_USER");

        assertEquals("ROLE_USER", role.getAuthority(), "Authority should return role name");
    }

    @Test
    void testEqualsAndHashCode() {
        Role role1 = new Role();
        role1.setId(1L);
        role1.setName("ROLE_TEST");

        Role role2 = new Role();
        role2.setId(1L);
        role2.setName("ROLE_TEST");

        assertEquals(role1, role2, "Roles with same id and name should be equal");
        assertEquals(role1.hashCode(), role2.hashCode(), "HashCodes must be equal for equal roles");
    }

    @Test
    void testToStringExcludesUsers() {
        Role role = new Role();
        role.setId(10L);
        role.setName("ROLE_MANAGER");
        role.setDescription("Manager privileges");

        User user = new User();
        user.setId(99L);

        Set<User> users = new HashSet<>();
        users.add(user);
        role.setUsers(users);

        String toString = role.toString();

        assertTrue(toString.contains("ROLE_MANAGER"), "toString must contain role name");
        assertFalse(toString.contains("users"), "toString must exclude users set");
    }
}

