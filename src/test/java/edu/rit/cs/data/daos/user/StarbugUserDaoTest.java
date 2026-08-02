package edu.rit.cs.data.daos.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for the {@link StarbugUserDao} class.
 *
 * @author Gavin Borne
 */
@ExtendWith(MockitoExtension.class)
public class StarbugUserDaoTest {
  @Mock Connection mockConn;
  @Mock PreparedStatement mockStmt;
  @Mock ResultSet mockResultSet;

  private StarbugUserDao dao;
  private Timestamp now;
  private User user;

  @BeforeEach
  public void setUp() throws Exception {
    this.dao = new StarbugUserDao(mockConn);
    this.now = new Timestamp(System.currentTimeMillis());
    this.user = new User("GavinB", "Gavin", "Borne", "grb9856@rit.edu", now, now);
  }

  @Nested
  class RegisterUser {

    @Test
    public void registerUser_newUser_returnsTrue() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeQuery()).thenReturn(mockResultSet);
      when(mockResultSet.next()).thenReturn(false);

      boolean result = dao.registerUser(user, "hashedPassword");

      assertTrue(result);
      verify(mockStmt).executeUpdate();
    }

    @Test
    public void registerUser_existingUser_returnsFalse() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeQuery()).thenReturn(mockResultSet);
      when(mockResultSet.next()).thenReturn(true);
      when(mockResultSet.getString("username")).thenReturn(user.getUsername());
      when(mockResultSet.getString("firstname")).thenReturn(user.getFirstName());
      when(mockResultSet.getString("lastname")).thenReturn(user.getLastName());
      when(mockResultSet.getString("email")).thenReturn(user.getEmail());
      when(mockResultSet.getTimestamp("creationdate")).thenReturn(now);
      when(mockResultSet.getTimestamp("lastaccess")).thenReturn(now);

      boolean result = dao.registerUser(user, "hashedPassword");

      assertFalse(result);
      verify(mockStmt, never()).executeUpdate();
    }

    @Test
    public void registerUser_sqlException_throwsDatabaseErrorException() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeQuery()).thenReturn(mockResultSet);
      when(mockResultSet.next()).thenReturn(false);
      when(mockStmt.executeUpdate()).thenThrow(new SQLException("insert failed"));

      assertThrows(DatabaseErrorException.class, () -> dao.registerUser(user, "hashedPassword"));
    }

    @Test
    public void registerUser_nullUser_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> dao.registerUser(null, "hashedPassword"));
    }

    @Test
    public void registerUser_nullPasswordHash_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> dao.registerUser(user, null));
    }
  }

  @Nested
  class GetUser {

    @Test
    public void getUser_existingUser_returnsUser() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeQuery()).thenReturn(mockResultSet);
      when(mockResultSet.next()).thenReturn(true);
      when(mockResultSet.getString("username")).thenReturn(user.getUsername());
      when(mockResultSet.getString("firstname")).thenReturn(user.getFirstName());
      when(mockResultSet.getString("lastname")).thenReturn(user.getLastName());
      when(mockResultSet.getString("email")).thenReturn(user.getEmail());
      when(mockResultSet.getTimestamp("creationdate")).thenReturn(now);
      when(mockResultSet.getTimestamp("lastaccess")).thenReturn(now);

      Optional<User> result = dao.getUser(user.getUsername());

      assertTrue(result.isPresent());
      assertEquals(user, result.get());
    }

    @Test
    public void getUser_nonExistentUser_returnsEmpty() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeQuery()).thenReturn(mockResultSet);
      when(mockResultSet.next()).thenReturn(false);

      Optional<User> result = dao.getUser("nonexistent");

      assertFalse(result.isPresent());
    }

    @Test
    public void getUser_sqlException_throwsDatabaseErrorException() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenThrow(new SQLException("query failed"));

      assertThrows(DatabaseErrorException.class, () -> dao.getUser(user.getUsername()));
    }

    @Test
    public void getUser_nullUsername_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> dao.getUser(null));
    }
  }

  @Nested
  class GetPasswordHash {

    @Test
    public void getPasswordHash_existingUser_returnsHash() throws Exception {
      String hash = "hashedPassword";
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeQuery()).thenReturn(mockResultSet);
      when(mockResultSet.next()).thenReturn(true);
      when(mockResultSet.getString("passwordhash")).thenReturn(hash);

      Optional<String> result = dao.getPasswordHash(user.getUsername());

      assertTrue(result.isPresent());
      assertEquals(hash, result.get());
    }

    @Test
    public void getPasswordHash_nonExistentUser_returnsEmpty() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeQuery()).thenReturn(mockResultSet);
      when(mockResultSet.next()).thenReturn(false);

      Optional<String> result = dao.getPasswordHash("nonexistent");

      assertFalse(result.isPresent());
    }

    @Test
    public void getPasswordHash_sqlException_throwsDatabaseErrorException() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenThrow(new SQLException("query failed"));

      assertThrows(DatabaseErrorException.class, () -> dao.getPasswordHash(user.getUsername()));
    }

    @Test
    public void getPasswordHash_nullUsername_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> dao.getPasswordHash(null));
    }
  }

  @Nested
  class UpdateLastAccess {

    @Test
    public void updateLastAccess_rowUpdated_returnsTrue() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeUpdate()).thenReturn(1);

      boolean result = dao.updateLastAccess(user.getUsername(), now);

      assertTrue(result);
      verify(mockStmt).setTimestamp(1, now);
      verify(mockStmt).setString(2, user.getUsername());
    }

    @Test
    public void updateLastAccess_noRowUpdated_returnsFalse() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeUpdate()).thenReturn(0);

      boolean result = dao.updateLastAccess(user.getUsername(), now);

      assertFalse(result);
    }

    @Test
    public void updateLastAccess_sqlException_throwsDatabaseErrorException() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenThrow(new SQLException("update failed"));

      assertThrows(
          DatabaseErrorException.class, () -> dao.updateLastAccess(user.getUsername(), now));
    }

    @Test
    public void updateLastAccess_nullUsername_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> dao.updateLastAccess(null, now));
    }

    @Test
    public void updateLastAccess_nullTimestamp_throwsNullPointerException() {
      assertThrows(
          NullPointerException.class, () -> dao.updateLastAccess(user.getUsername(), null));
    }
  }

  @Nested
  class EmailTaken {

    @Test
    public void emailTaken_existingEmail_returnsTrue() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeQuery()).thenReturn(mockResultSet);
      when(mockResultSet.next()).thenReturn(true);

      boolean result = dao.emailTaken(user.getEmail());

      assertTrue(result);
    }

    @Test
    public void emailTaken_nonExistentEmail_returnsFalse() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
      when(mockStmt.executeQuery()).thenReturn(mockResultSet);
      when(mockResultSet.next()).thenReturn(false);

      boolean result = dao.emailTaken("nonexistent");

      assertFalse(result);
    }

    @Test
    public void emailTaken_SQLException_throwsDatabaseErrorException() throws Exception {
      when(mockConn.prepareStatement(anyString())).thenThrow(new SQLException("query failed"));

      assertThrows(DatabaseErrorException.class, () -> dao.emailTaken(user.getEmail()));
    }

    @Test
    public void emailTaken_nullEmail_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> dao.emailTaken(null));
    }
  }

  @Nested
  class Constructor {
    @Test
    public void constructor_nullConnection_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new StarbugUserDao(null));
    }
  }
}
