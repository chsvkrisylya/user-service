package habittracker.userservice.unit.test.model;

import habittracker.userservice.model.UserAvatar;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class UserAvatarTest {

    @Test
    void testGettersAndSetters() {
        UserAvatar avatar = new UserAvatar();

        String expectedId = "abc123";
        Long expectedUserId = 42L;
        byte[] expectedData = new byte[]{1, 2, 3, 4, 5};

        avatar.setId(expectedId);
        avatar.setUserId(expectedUserId);
        avatar.setAvatarData(expectedData);

        assertEquals(expectedId, avatar.getId(), "ID should match");
        assertEquals(expectedUserId, avatar.getUserId(), "User ID should match");
        assertArrayEquals(expectedData, avatar.getAvatarData(), "Avatar data should match");
    }

    @Test
    void testEqualsAndHashCode() {
        UserAvatar avatar1 = new UserAvatar();
        avatar1.setId("unique_id_123");

        UserAvatar avatar2 = new UserAvatar();
        avatar2.setId("unique_id_123");

        assertEquals(avatar1, avatar2, "Avatars with the same ID should be equal");
        assertEquals(avatar1.hashCode(), avatar2.hashCode(), "HashCodes should match for equal avatars");
    }

    @Test
    void testDifferentInstancesShouldNotBeSameObject() {
        UserAvatar avatar1 = new UserAvatar();
        avatar1.setId("id1");

        UserAvatar avatar2 = new UserAvatar();
        avatar2.setId("id2");

        assertNotSame(avatar1, avatar2, "Different instances should not be the same object");
    }
}

