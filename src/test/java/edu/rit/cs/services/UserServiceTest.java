package edu.rit.cs.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.rit.cs.data.daos.follow.FollowDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link UserService} class.
 *
 * @author Gavin Borne
 */
public class UserServiceTest {

  private User makeUser(String username) {
    Timestamp now = new Timestamp(System.currentTimeMillis());
    return new User(username, "First", "Last", "email@test.com", now, now);
  }

  @Nested
  class Constructor {
    @Test
    public void constructor_nullDAO_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new UserService(null));
    }
  }

  @Nested
  class FollowUser {
    @Test
    public void followUser_success_returnsTrue() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.followUser("UserA", "UserB")).thenReturn(true);

      // act & assert
      assertTrue(service.followUser("UserA", "UserB"));
      verify(dao, times(1)).followUser("UserA", "UserB");
    }

    @Test
    public void followUser_failure_returnsFalse() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.followUser("UserA", "UserB")).thenReturn(false);

      // act & assert
      assertFalse(service.followUser("UserA", "UserB"));
    }

    @Test
    public void followUser_nullFollowing_throwsNullPointerException() {
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      assertThrows(NullPointerException.class, () -> service.followUser(null, "UserB"));
    }

    @Test
    public void followUser_nullFollowed_throwsNullPointerException() {
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      assertThrows(NullPointerException.class, () -> service.followUser("UserA", null));
    }

    @Test
    public void followUser_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.followUser("UserA", "UserB")).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.followUser("UserA", "UserB"));
    }
  }

  @Nested
  class UnfollowUser {
    @Test
    public void unfollowUser_success_returnsTrue() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.unfollowUser("UserA", "UserB")).thenReturn(true);

      // act & assert
      assertTrue(service.unfollowUser("UserA", "UserB"));
      verify(dao, times(1)).unfollowUser("UserA", "UserB");
    }

    @Test
    public void unfollowUser_failure_returnsFalse() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.unfollowUser("UserA", "UserB")).thenReturn(false);

      // act & assert
      assertFalse(service.unfollowUser("UserA", "UserB"));
    }

    @Test
    public void unfollowUser_nullFollowing_throwsNullPointerException() {
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      assertThrows(NullPointerException.class, () -> service.unfollowUser(null, "UserB"));
    }

    @Test
    public void unfollowUser_nullFollowed_throwsNullPointerException() {
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      assertThrows(NullPointerException.class, () -> service.unfollowUser("UserA", null));
    }

    @Test
    public void unfollowUser_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.unfollowUser("UserA", "UserB")).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.unfollowUser("UserA", "UserB"));
    }
  }

  @Nested
  class IsFollowing {
    @Test
    public void isFollowing_userIsFollowing_returnsTrue() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.isFollowing("UserA", "UserB")).thenReturn(true);

      // act & assert
      assertTrue(service.isFollowing("UserA", "UserB"));
      verify(dao, times(1)).isFollowing("UserA", "UserB");
    }

    @Test
    public void isFollowing_userIsNotFollowing_returnsFalse() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.isFollowing("UserA", "UserB")).thenReturn(false);

      // act & assert
      assertFalse(service.isFollowing("UserA", "UserB"));
    }

    @Test
    public void isFollowing_nullFollowing_throwsNullPointerException() {
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      assertThrows(NullPointerException.class, () -> service.isFollowing(null, "UserB"));
    }

    @Test
    public void isFollowing_nullFollowed_throwsNullPointerException() {
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      assertThrows(NullPointerException.class, () -> service.isFollowing("UserA", null));
    }

    @Test
    public void isFollowing_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.isFollowing("UserA", "UserB")).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.isFollowing("UserA", "UserB"));
    }
  }

  @Nested
  class SearchByEmail {
    @Test
    public void searchByEmail_userFound_returnsUser() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      User user = makeUser("UserA");
      when(dao.searchByEmail("user@example.com")).thenReturn(Optional.of(user));

      // act
      Optional<User> result = service.searchByEmail("user@example.com");

      // assert
      assertTrue(result.isPresent());
      assertEquals(user, result.get());
      verify(dao, times(1)).searchByEmail("user@example.com");
    }

    @Test
    public void searchByEmail_userNotFound_returnsEmpty() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.searchByEmail("nobody@example.com")).thenReturn(Optional.empty());

      // act
      Optional<User> result = service.searchByEmail("nobody@example.com");

      // assert
      assertTrue(result.isEmpty());
    }

    @Test
    public void searchByEmail_nullEmail_throwsNullPointerException() {
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      assertThrows(NullPointerException.class, () -> service.searchByEmail(null));
    }

    @Test
    public void searchByEmail_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.searchByEmail("user@example.com")).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.searchByEmail("user@example.com"));
    }
  }

  @Nested
  class ListFollowing {
    @Test
    public void listFollowing_usersExist_returnsList() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      List<String> following = List.of("UserB", "UserC");
      when(dao.listFollow("UserA")).thenReturn(following);

      // act
      List<String> result = service.listFollowing("UserA");

      // assert
      assertEquals(following, result);
      verify(dao, times(1)).listFollow("UserA");
    }

    @Test
    public void listFollowing_noFollowing_returnsEmptyList() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.listFollow("UserA")).thenReturn(List.of());

      // act & assert
      assertEquals(List.of(), service.listFollowing("UserA"));
    }

    @Test
    public void listFollowing_nullUsername_throwsNullPointerException() {
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      assertThrows(NullPointerException.class, () -> service.listFollowing(null));
    }

    @Test
    public void listFollowing_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      FollowDao dao = mock(FollowDao.class);
      UserService service = new UserService(dao);
      when(dao.listFollow("UserA")).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.listFollowing("UserA"));
    }
  }
}
