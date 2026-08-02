package edu.rit.cs.data;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import edu.rit.cs.data.connection.ConnectionFactory;
import edu.rit.cs.data.daos.songcollection.SongCollectionDao;
import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.data.ssh.SessionFactory;
import edu.rit.cs.errors.DatabaseErrorException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.AbstractMap.SimpleEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Tests for the {@link Starbug} class.
 *
 * @author Gavin Borne
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class StarbugTest {
  @Mock SessionFactory mockSessionFactory;
  @Mock ConnectionFactory mockConnectionFactory;
  @Mock Session mockSession;
  @Mock Connection mockConn;
  @TempDir Path tempDir;

  private Starbug starbug;
  private Path envFile;

  @BeforeEach
  public void setUp() throws Exception {
    this.starbug = new Starbug(this.mockSessionFactory, this.mockConnectionFactory);
    this.envFile = tempDir.resolve(".env");
    Files.writeString(this.envFile, "USERNAME=alice\nPASSWORD=secret\n");

    when(this.mockSessionFactory.createSession("alice", "starbug.cs.rit.edu", 22))
        .thenReturn(this.mockSession);
    when(this.mockSession.setPortForwardingL(anyInt(), any(), anyInt())).thenReturn(5432);
    when(this.mockConnectionFactory.createConnection(any(), any())).thenReturn(this.mockConn);
    when(this.mockConn.createStatement()).thenReturn(mock(Statement.class));
  }

  @Nested
  class Constructor {
    @Test
    public void constructor_called_initializesFactories() {
      assertDoesNotThrow(() -> new Starbug());
    }
  }

  @Nested
  class Connect {
    @Test
    public void connect_validCredentials_returnsConnection() throws Exception {
      Session mockSession = mock(Session.class);
      Connection mockConnection = mock(Connection.class);

      when(mockSessionFactory.createSession(any(), any(), anyInt())).thenReturn(mockSession);
      when(mockSession.setPortForwardingL(anyInt(), any(), anyInt())).thenReturn(5432);
      when(mockConnectionFactory.createConnection(any(), any())).thenReturn(mockConnection);
      when(mockConnection.createStatement()).thenReturn(mock(Statement.class));

      Files.writeString(envFile, "USERNAME=alice\nPASSWORD=secret\n");

      Starbug s = new Starbug(mockSessionFactory, mockConnectionFactory);
      Connection conn = s.connect(envFile);
      assertEquals(mockConnection, conn);
    }

    @Test
    public void connect_validCredentials_setsPasswordAndConnects()
        throws DatabaseErrorException, JSchException {
      starbug.connect(envFile);

      verify(mockSession).setPassword("secret");
      verify(mockSession).connect();
    }

    @Test
    public void connect_sessionException_throwsDatabaseErrorException() throws Exception {
      when(mockSessionFactory.createSession(any(), any(), anyInt()))
          .thenThrow(new JSchException("SSH failed"));

      Files.writeString(envFile, "USERNAME=alice\nPASSWORD=secret\n");

      Starbug s = new Starbug(mockSessionFactory, mockConnectionFactory);
      assertThrows(DatabaseErrorException.class, () -> s.connect(envFile));
    }

    @Test
    public void connect_missingUsername_throwsDatabaseErrorException() throws Exception {
      Files.writeString(envFile, "PASSWORD=secret\n");

      assertThrows(DatabaseErrorException.class, () -> starbug.connect(envFile));
      verify(mockSessionFactory, never()).createSession(any(), any(), anyInt());
    }

    @Test
    public void connect_missingPassword_throwsDatabaseErrorException() throws Exception {
      Files.writeString(envFile, "USERNAME=alice\n");

      assertThrows(DatabaseErrorException.class, () -> starbug.connect(envFile));
      verify(mockSessionFactory, never()).createSession(any(), any(), anyInt());
    }

    @Test
    public void connect_dbConnectionException_throwsDatabaseErrorException() throws Exception {
      when(mockConnectionFactory.createConnection(any(), any()))
          .thenThrow(new SQLException("refused"));

      assertThrows(DatabaseErrorException.class, () -> starbug.connect(envFile));
    }
  }

  @Nested
  class Close {
    @BeforeEach
    public void setUp() {
      starbug = new Starbug(mockConn);
    }

    @Test
    public void close_openConnection_closesConnection() throws IOException, SQLException {
      when(mockConn.isClosed()).thenReturn(false);
      starbug.close();
      verify(mockConn).close();
    }

    @Test
    public void close_alreadyClosedConnection_doesNotClose() throws IOException, SQLException {
      when(mockConn.isClosed()).thenReturn(true);
      starbug.close();
      verify(mockConn, never()).close();
    }

    @Test
    public void close_isClosedThrowsSQLException_doesNotThrow() throws IOException, SQLException {
      when(mockConn.isClosed()).thenThrow(new SQLException());
      assertDoesNotThrow(() -> starbug.close());
    }

    @Test
    public void close_connectedSession_disconnectsSession() throws Exception {
      Session mockSession = mock(Session.class);
      Connection mockConnection = mock(Connection.class);

      when(mockSessionFactory.createSession(any(), any(), anyInt())).thenReturn(mockSession);
      when(mockSession.setPortForwardingL(anyInt(), any(), anyInt())).thenReturn(5432);
      when(mockConnectionFactory.createConnection(any(), any())).thenReturn(mockConnection);
      when(mockConnection.createStatement()).thenReturn(mock(Statement.class));
      when(mockSession.isConnected()).thenReturn(true);
      when(mockConnection.isClosed()).thenReturn(true);

      Files.writeString(envFile, "USERNAME=alice\nPASSWORD=secret\n");

      Starbug s = new Starbug(mockSessionFactory, mockConnectionFactory);
      s.connect(envFile);
      s.close();
      verify(mockSession).disconnect();
    }
  }

  @Nested
  class GetCredentials {
    @Test
    public void getCredentials_validEnvFile_returnsCredentials() throws IOException {
      Files.writeString(envFile, "USERNAME=alice\nPASSWORD=secret\n");
      SimpleEntry<String, String> credentials = Starbug.getCredentials(envFile);

      assertEquals("alice", credentials.getKey());
      assertEquals("secret", credentials.getValue());
    }

    @Test
    public void getCredentials_missingUsername_returnsNullKey() throws IOException {
      Files.writeString(envFile, "PASSWORD=secret\n");
      SimpleEntry<String, String> credentials = Starbug.getCredentials(envFile);

      assertNull(credentials.getKey());
      assertEquals("secret", credentials.getValue());
    }

    @Test
    public void getCredentials_missingPassword_returnsNullValue() throws IOException {
      Files.writeString(envFile, "USERNAME=alice\n");
      SimpleEntry<String, String> credentials = Starbug.getCredentials(envFile);

      assertEquals("alice", credentials.getKey());
      assertNull(credentials.getValue());
    }

    @Test
    public void getCredentials_emptyFile_returnsBothNull() throws IOException {
      Files.writeString(envFile, "");
      SimpleEntry<String, String> credentials = Starbug.getCredentials(envFile);

      assertNull(credentials.getKey());
      assertNull(credentials.getValue());
    }

    @Test
    public void getCredentials_missingFile_throwsIOException() throws IOException {
      Path missing = tempDir.resolve("nonexistent.env");
      assertThrows(IOException.class, () -> Starbug.getCredentials(missing));
    }

    @Test
    public void getCredentials_unknownKeys_ignoresThem() throws IOException {
      Files.writeString(envFile, "UNKNOWN=value\nUSERNAME=alice\nPASSWORD=secret\n");
      SimpleEntry<String, String> credentials = Starbug.getCredentials(envFile);
      assertEquals("alice", credentials.getKey());
      assertEquals("secret", credentials.getValue());
    }
  }

  @Nested
  class RunAsSingleTransaction {

    @Test
    public void notConnected_throwsDatabaseErrorException() {
      Starbug s = new Starbug(mockSessionFactory, mockConnectionFactory);
      assertThrows(DatabaseErrorException.class, () -> s.runAsSingleTransaction(() -> null));
    }

    @Test
    public void nullWork_throwsNullPointerException() {
      Starbug s = new Starbug(mockConn);
      assertThrows(
          NullPointerException.class,
          () -> s.runAsSingleTransaction((java.util.concurrent.Callable<Void>) null));
    }

    @Test
    public void success_returnsResult() throws Exception {
      Starbug s = new Starbug(mockConn);
      String result = s.runAsSingleTransaction(() -> "hello");
      assertEquals("hello", result);
      verify(mockConn).commit();
    }

    @Test
    public void workThrows_rollsBackAndThrowsDatabaseErrorException() throws Exception {
      Starbug s = new Starbug(mockConn);
      assertThrows(
          DatabaseErrorException.class,
          () ->
              s.runAsSingleTransaction(
                  () -> {
                    throw new RuntimeException("fail");
                  }));
      verify(mockConn).rollback();
    }

    @Test
    public void rollbackThrows_stillThrowsDatabaseErrorException() throws Exception {
      Starbug s = new Starbug(mockConn);
      doThrow(new SQLException("rollback failed")).when(mockConn).rollback();
      assertThrows(
          DatabaseErrorException.class,
          () ->
              s.runAsSingleTransaction(
                  () -> {
                    throw new RuntimeException("fail");
                  }));
    }
  }

  @Nested
  class FactoryMethods {

    private Starbug connectedStarbug;
    private Starbug disconnectedStarbug;
    private UserDao mockUserDao;
    private SongCollectionDao mockSongCollectionDao;

    @BeforeEach
    public void setUp() {
      connectedStarbug = new Starbug(mockConn);
      disconnectedStarbug = new Starbug(mockSessionFactory, mockConnectionFactory);
      mockUserDao = mock(UserDao.class);
      mockSongCollectionDao = mock(SongCollectionDao.class);
    }

    @Test
    public void getUserDao_connected_returnsNonNull() throws Exception {
      assertNotNull(connectedStarbug.getUserDao());
    }

    @Test
    public void getUserDao_notConnected_throwsDatabaseErrorException() {
      assertThrows(DatabaseErrorException.class, () -> disconnectedStarbug.getUserDao());
    }

    @Test
    public void getSearchDao_connected_returnsNonNull() throws Exception {
      assertNotNull(connectedStarbug.getSearchDao());
    }

    @Test
    public void getSearchDao_notConnected_throwsDatabaseErrorException() {
      assertThrows(DatabaseErrorException.class, () -> disconnectedStarbug.getSearchDao());
    }

    @Test
    public void getSongDao_connected_returnsNonNull() throws Exception {
      assertNotNull(connectedStarbug.getSongDao());
    }

    @Test
    public void getSongDao_notConnected_throwsDatabaseErrorException() {
      assertThrows(DatabaseErrorException.class, () -> disconnectedStarbug.getSongDao());
    }

    @Test
    public void getListenDao_connected_returnsNonNull() throws Exception {
      assertNotNull(connectedStarbug.getListenDao(mockUserDao));
    }

    @Test
    public void getListenDao_notConnected_throwsDatabaseErrorException() {
      assertThrows(
          DatabaseErrorException.class, () -> disconnectedStarbug.getListenDao(mockUserDao));
    }

    @Test
    public void getListenDao_nullUserDao_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> connectedStarbug.getListenDao(null));
    }

    @Test
    public void getRatingDao_connected_returnsNonNull() throws Exception {
      assertNotNull(connectedStarbug.getRatingDao());
    }

    @Test
    public void getRatingDao_notConnected_throwsDatabaseErrorException() {
      assertThrows(DatabaseErrorException.class, () -> disconnectedStarbug.getRatingDao());
    }

    @Test
    public void getSongCollectionDao_connected_returnsNonNull() throws Exception {
      assertNotNull(connectedStarbug.getSongCollectionDao());
    }

    @Test
    public void getSongCollectionDao_notConnected_throwsDatabaseErrorException() {
      assertThrows(DatabaseErrorException.class, () -> disconnectedStarbug.getSongCollectionDao());
    }

    @Test
    public void getCollectionAddDao_connected_returnsNonNull() throws Exception {
      assertNotNull(connectedStarbug.getCollectionAddDao(mockSongCollectionDao));
    }

    @Test
    public void getCollectionAddDao_notConnected_throwsDatabaseErrorException() {
      assertThrows(
          DatabaseErrorException.class,
          () -> disconnectedStarbug.getCollectionAddDao(mockSongCollectionDao));
    }

    @Test
    public void getCollectionAddDao_nullArg_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> connectedStarbug.getCollectionAddDao(null));
    }

    @Test
    public void getFollowDao_connected_returnsNonNull() throws Exception {
      assertNotNull(connectedStarbug.getFollowDao(mockUserDao));
    }

    @Test
    public void getFollowDao_notConnected_throwsDatabaseErrorException() {
      assertThrows(
          DatabaseErrorException.class, () -> disconnectedStarbug.getFollowDao(mockUserDao));
    }

    @Test
    public void getFollowDao_nullUserDao_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> connectedStarbug.getFollowDao(null));
    }

    @Test
    public void getGenreDao_connected_returnsNonNull() throws Exception {
      assertNotNull(connectedStarbug.getGenreDao());
    }

    @Test
    public void getGenreDao_notConnected_throwsDatabaseErrorException() {
      assertThrows(DatabaseErrorException.class, () -> disconnectedStarbug.getGenreDao());
    }
  }
}
