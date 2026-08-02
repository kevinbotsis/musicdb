package edu.rit.cs.data.daos.song;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.Song;
import java.sql.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for the {@link StarbugSongDao} class.
 *
 * @author Gavin Borne
 */
@ExtendWith(MockitoExtension.class)
class StarbugSongDaoTest {

  @Mock Connection connection;
  @Mock PreparedStatement stmt;
  @Mock ResultSet resultSet;

  private StarbugSongDao dao;

  @BeforeEach
  void setUp() {
    dao = new StarbugSongDao(connection);
  }

  @Test
  void getSong_exists_returnsSong() throws Exception {
    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(true);
    when(resultSet.getInt("songid")).thenReturn(1);
    when(resultSet.getString("songtitle")).thenReturn("Test Song");
    when(resultSet.getTimestamp("songreleasedate")).thenReturn(new Timestamp(1000L));
    when(resultSet.getInt("length")).thenReturn(180);

    Optional<Song> result = dao.getSong(1);

    assertTrue(result.isPresent());
    assertEquals(1, result.get().getSongId());
    assertEquals("Test Song", result.get().getSongTitle());
  }

  @Test
  void getSong_notExists_returnsEmpty() throws Exception {
    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(false);

    assertTrue(dao.getSong(999).isEmpty());
  }

  @Test
  void getSong_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("query failed"));

    assertThrows(DatabaseErrorException.class, () -> dao.getSong(1));
  }

  @Test
  void constructor_nullConnection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugSongDao(null));
  }
}
