package edu.rit.cs.data.daos.listen;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import java.sql.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Tests for the {@link StarbugListenDao} class.
 *
 * @author Gavin Borne
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StarbugListenDaoTest {

  @Mock Connection connection;
  @Mock PreparedStatement stmt;
  @Mock ResultSet resultSet;
  @Mock UserDao userDAO;

  private StarbugListenDao dao;
  private User user;

  @BeforeEach
  void setUp() throws Exception {
    dao = new StarbugListenDao(connection, userDAO);
    Timestamp now = new Timestamp(System.currentTimeMillis());
    user = new User("alice", "Alice", "Smith", "alice@example.com", now, now);

    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
  }

  // --- listenSong ---

  @Test
  void listenSong_songAndUserExist_returnsTrue() throws Exception {
    when(resultSet.next()).thenReturn(true); // checkSong: song exists
    when(userDAO.getUser(anyString())).thenReturn(Optional.of(user));

    assertTrue(dao.listenSong("alice", 1));
    verify(stmt).executeUpdate();
  }

  @Test
  void listenSong_songNotFound_returnsFalse() throws Exception {
    when(resultSet.next()).thenReturn(false); // checkSong: song not found
    when(userDAO.getUser(anyString())).thenReturn(Optional.of(user));

    assertFalse(dao.listenSong("alice", 999));
  }

  @Test
  void listenSong_userNotFound_returnsFalse() throws Exception {
    when(resultSet.next()).thenReturn(true); // checkSong: song exists
    when(userDAO.getUser(anyString())).thenReturn(Optional.empty());

    assertFalse(dao.listenSong("unknown", 1));
  }

  @Test
  void listenSong_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.listenSong("alice", 1));
  }

  // --- listenCollection ---

  @Test
  void listenCollection_collectionAndUserExist_noSongs_returnsTrue() throws Exception {
    // first next(): checkCollection → true; second next(): while-loop → false (no songs)
    when(resultSet.next()).thenReturn(true, false);
    when(userDAO.getUser(anyString())).thenReturn(Optional.of(user));

    assertTrue(dao.listenCollection("alice", "favorites"));
    verify(stmt).executeBatch();
  }

  @Test
  void listenCollection_collectionAndUserExist_withSongs_returnsTrue() throws Exception {
    // first next(): checkCollection → true; second/third: one song then stop
    when(resultSet.next()).thenReturn(true, true, false);
    when(resultSet.getInt("songid")).thenReturn(42);
    when(userDAO.getUser(anyString())).thenReturn(Optional.of(user));

    assertTrue(dao.listenCollection("alice", "favorites"));
    verify(stmt).executeBatch();
  }

  @Test
  void listenCollection_collectionNotFound_returnsFalse() throws Exception {
    when(resultSet.next()).thenReturn(false); // checkCollection: not found
    when(userDAO.getUser(anyString())).thenReturn(Optional.of(user));

    assertFalse(dao.listenCollection("alice", "missing"));
  }

  @Test
  void listenCollection_userNotFound_returnsFalse() throws Exception {
    when(resultSet.next()).thenReturn(true); // checkCollection: exists
    when(userDAO.getUser(anyString())).thenReturn(Optional.empty());

    assertFalse(dao.listenCollection("unknown", "favorites"));
  }

  @Test
  void listenCollection_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.listenCollection("alice", "favorites"));
  }

  // --- null args ---

  @Test
  void listenSong_nullUsername_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.listenSong(null, 1));
  }

  @Test
  void listenCollection_nullUsername_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.listenCollection(null, "favorites"));
  }

  @Test
  void listenCollection_nullCollectionName_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.listenCollection("alice", null));
  }

  // --- constructor ---

  @Test
  void constructor_nullConnection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugListenDao(null, userDAO));
  }

  @Test
  void constructor_nullUserDao_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugListenDao(connection, null));
  }
}
