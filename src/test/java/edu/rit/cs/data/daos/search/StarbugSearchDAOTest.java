package edu.rit.cs.data.daos.search;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.SongSearch;
import edu.rit.cs.model.song.SongSearchType;
import java.sql.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Tests for the {@link StarbugSearchDao} class.
 *
 * @author Gavin Borne
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StarbugSearchDaoTest {

  @Mock Connection connection;
  @Mock PreparedStatement stmt;
  @Mock ResultSet resultSet;

  private StarbugSearchDao dao;

  @BeforeEach
  void setUp() throws Exception {
    dao = new StarbugSearchDao(connection);

    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
  }

  // --- searchSongs with results ---

  @Test
  void searchSongs_songName_withResults_returnsList() throws Exception {
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getInt("songid")).thenReturn(1);
    when(resultSet.getString("songtitle")).thenReturn("Test Song");
    when(resultSet.getTimestamp("songreleasedate")).thenReturn(new Timestamp(1000L));
    when(resultSet.getInt("length")).thenReturn(180);
    when(resultSet.getString("artistname")).thenReturn("Artist");
    when(resultSet.getString("albumname")).thenReturn("Album");
    when(resultSet.getInt("albumid")).thenReturn(1);
    when(resultSet.getString("genrename")).thenReturn("Rock");
    when(resultSet.getInt("listencount")).thenReturn(5);

    List<SongSearch> result = dao.searchSongs("test", SongSearchType.SONG_NAME, "alice", true);

    assertEquals(1, result.size());
    assertEquals(1, result.get(0).getSong().getSongId());
  }

  // --- empty results for each search type ---

  @Test
  void searchSongs_songName_empty_returnsEmptyList() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertEquals(0, dao.searchSongs("test", SongSearchType.SONG_NAME, "alice", true).size());
  }

  @Test
  void searchSongs_artistName_empty_returnsEmptyList() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertEquals(0, dao.searchSongs("artist", SongSearchType.ARTIST_NAME, "alice", true).size());
  }

  @Test
  void searchSongs_albumName_empty_returnsEmptyList() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertEquals(0, dao.searchSongs("album", SongSearchType.ALBUM_NAME, "alice", true).size());
  }

  @Test
  void searchSongs_genreName_empty_returnsEmptyList() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertEquals(0, dao.searchSongs("rock", SongSearchType.GENRE_NAME, "alice", true).size());
  }

  @Test
  void searchSongs_releaseYear_empty_returnsEmptyList() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertEquals(0, dao.searchSongs("2020", SongSearchType.RELEASE_YEAR, "alice", true).size());
  }

  // --- descending order ---

  @Test
  void searchSongs_descending_returnsEmptyList() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertEquals(0, dao.searchSongs("test", SongSearchType.SONG_NAME, "alice", false).size());
  }

  // --- exception ---

  @Test
  void searchSongs_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("query failed"));

    assertThrows(
        DatabaseErrorException.class,
        () -> dao.searchSongs("test", SongSearchType.SONG_NAME, "alice", true));
  }

  // --- null args ---

  @Test
  void searchSongs_nullTerm_throwsNullPointerException() {
    assertThrows(
        NullPointerException.class,
        () -> dao.searchSongs(null, SongSearchType.SONG_NAME, "alice", true));
  }

  @Test
  void searchSongs_nullSearchType_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.searchSongs("test", null, "alice", true));
  }

  @Test
  void searchSongs_nullUsername_throwsNullPointerException() {
    assertThrows(
        NullPointerException.class,
        () -> dao.searchSongs("test", SongSearchType.SONG_NAME, null, true));
  }

  // --- constructor ---

  @Test
  void constructor_nullConnection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugSearchDao(null));
  }
}
