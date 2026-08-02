package edu.rit.cs.data.daos.follow;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import java.sql.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Tests for the {@link StarbugFollowDao} class.
 *
 * @author Gavin Borne
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StarbugFollowDaoTest {

  @Mock Connection connection;
  @Mock PreparedStatement stmt;
  @Mock ResultSet resultSet;
  @Mock UserDao userDAO;

  private StarbugFollowDao dao;
  private Timestamp now;

  @BeforeEach
  void setUp() throws Exception {
    dao = new StarbugFollowDao(connection, userDAO);
    now = new Timestamp(System.currentTimeMillis());

    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
  }

  // --- isFollowing ---

  @Test
  void isFollowing_follows_returnsTrue() throws Exception {
    when(resultSet.next()).thenReturn(true);

    assertTrue(dao.isFollowing("userA", "userB"));
  }

  @Test
  void isFollowing_notFollowing_returnsFalse() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertFalse(dao.isFollowing("userA", "userB"));
  }

  @Test
  void isFollowing_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.isFollowing("userA", "userB"));
  }

  // --- followUser ---

  @Test
  void followUser_notAlreadyFollowing_returnsTrue() throws Exception {
    StarbugFollowDao spyDao = spy(dao);
    doReturn(false).when(spyDao).isFollowing(anyString(), anyString());
    when(stmt.executeUpdate()).thenReturn(1);

    assertTrue(spyDao.followUser("userA", "userB"));
  }

  @Test
  void followUser_alreadyFollowing_returnsFalse() throws Exception {
    StarbugFollowDao spyDao = spy(dao);
    doReturn(true).when(spyDao).isFollowing(anyString(), anyString());

    assertFalse(spyDao.followUser("userA", "userB"));
  }

  @Test
  void followUser_sqlException_throwsDatabaseErrorException() throws Exception {
    StarbugFollowDao spyDao = spy(dao);
    doReturn(false).when(spyDao).isFollowing(anyString(), anyString());
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> spyDao.followUser("userA", "userB"));
  }

  // --- unfollowUser ---

  @Test
  void unfollowUser_following_returnsTrue() throws Exception {
    StarbugFollowDao spyDao = spy(dao);
    doReturn(true).when(spyDao).isFollowing(anyString(), anyString());
    when(stmt.executeUpdate()).thenReturn(1);

    assertTrue(spyDao.unfollowUser("userA", "userB"));
  }

  @Test
  void unfollowUser_notFollowing_returnsFalse() throws Exception {
    StarbugFollowDao spyDao = spy(dao);
    doReturn(false).when(spyDao).isFollowing(anyString(), anyString());

    assertFalse(spyDao.unfollowUser("userA", "userB"));
  }

  @Test
  void unfollowUser_sqlException_throwsDatabaseErrorException() throws Exception {
    StarbugFollowDao spyDao = spy(dao);
    doReturn(true).when(spyDao).isFollowing(anyString(), anyString());
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> spyDao.unfollowUser("userA", "userB"));
  }

  // --- searchByEmail ---

  @Test
  void searchByEmail_found_returnsUser() throws Exception {
    when(resultSet.next()).thenReturn(true);
    when(resultSet.getString("username")).thenReturn("userA");
    when(resultSet.getString("firstname")).thenReturn("User");
    when(resultSet.getString("lastname")).thenReturn("A");
    when(resultSet.getString("email")).thenReturn("user@example.com");
    when(resultSet.getTimestamp("creationdate")).thenReturn(now);
    when(resultSet.getTimestamp("lastaccess")).thenReturn(now);

    Optional<User> result = dao.searchByEmail("user@example.com");

    assertTrue(result.isPresent());
    assertEquals("userA", result.get().getUsername());
  }

  @Test
  void searchByEmail_notFound_returnsEmpty() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertTrue(dao.searchByEmail("notfound@example.com").isEmpty());
  }

  @Test
  void searchByEmail_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.searchByEmail("user@example.com"));
  }

  // --- listFollow ---

  @Test
  void listFollow_empty_returnsEmptyList() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertEquals(0, dao.listFollow("userA").size());
  }

  @Test
  void listFollow_withResults_returnsList() throws Exception {
    when(resultSet.next()).thenReturn(true, true, false);
    when(resultSet.getString("userfollowed")).thenReturn("userB", "userC");

    List<String> result = dao.listFollow("userA");

    assertEquals(2, result.size());
  }

  @Test
  void listFollow_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.listFollow("userA"));
  }

  // --- null args ---

  @Test
  void isFollowing_nullUserFollowing_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.isFollowing(null, "userB"));
  }

  @Test
  void isFollowing_nullUserFollowed_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.isFollowing("userA", null));
  }

  @Test
  void followUser_nullUserFollowing_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.followUser(null, "userB"));
  }

  @Test
  void followUser_nullUserFollowed_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.followUser("userA", null));
  }

  @Test
  void unfollowUser_nullUserFollowing_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.unfollowUser(null, "userB"));
  }

  @Test
  void unfollowUser_nullUserFollowed_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.unfollowUser("userA", null));
  }

  @Test
  void searchByEmail_nullEmail_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.searchByEmail(null));
  }

  @Test
  void listFollow_nullUsername_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.listFollow(null));
  }

  // --- constructor ---

  @Test
  void constructor_nullConnection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugFollowDao(null, userDAO));
  }

  @Test
  void constructor_nullUserDao_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugFollowDao(connection, null));
  }
}
