package edu.rit.cs.data.daos.songcollection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.album.Album;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.songcollection.SongCollection;
import java.sql.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link StarbugCollectionAddDao} class.
 *
 * @author Kevin Botsis
 */
class StarbugCollectionAddDaoTest {

  private Connection connection;
  private PreparedStatement stmt;
  private ResultSet resultSet;

  private StarbugCollectionAddDao dao;
  private StarbugSongCollectionDao collectionDAO;
  private SongCollection collection;

  @BeforeEach
  void setup() throws Exception {
    connection = mock(Connection.class);
    stmt = mock(PreparedStatement.class);
    resultSet = mock(ResultSet.class);

    collectionDAO = mock(StarbugSongCollectionDao.class);
    dao = new StarbugCollectionAddDao(connection, collectionDAO);
    collection = new SongCollection("user1", "favorites");

    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
  }

  @Test
  void testGetSongCollectionLength() throws Exception {
    when(resultSet.next()).thenReturn(true);
    when(resultSet.getInt("songcount")).thenReturn(2);

    assertEquals(2, dao.getSongCollectionLength(collection));
  }

  @Test
  void testGetPlaylistEmpty() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertEquals(0, dao.getPlaylist(collection).size());
  }

  @Test
  void testGetPlaylistWithResults() throws Exception {
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getInt("songid")).thenReturn(1);
    when(resultSet.getString("songtitle")).thenReturn("Test Song");
    when(resultSet.getTimestamp("songreleasedate")).thenReturn(new java.sql.Timestamp(1000L));
    when(resultSet.getInt("length")).thenReturn(180);

    assertEquals(1, dao.getPlaylist(collection).size());
  }

  @Test
  void testGetTotalPlayTime() throws Exception {
    when(resultSet.next()).thenReturn(true);
    when(resultSet.getInt("total")).thenReturn(300);

    assertEquals(5, dao.getTotalPlayTime(collection));
  }

  @Test
  void testAddSongSuccess() throws Exception {
    StarbugCollectionAddDao spyDao = spy(dao);

    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    doReturn(Optional.empty()).when(spyDao).getPlaylistSong(any(), anyInt());

    when(stmt.executeUpdate()).thenReturn(1);

    Song song = mock(Song.class);
    when(song.getSongId()).thenReturn(1);

    assertTrue(spyDao.addSong(collection, song));
  }

  @Test
  void testAddSongAlreadyExists() throws Exception {
    StarbugCollectionAddDao spyDao = spy(dao);

    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    doReturn(Optional.of(mock(Song.class))).when(spyDao).getPlaylistSong(any(), anyInt());

    Song song = mock(Song.class);
    when(song.getSongId()).thenReturn(1);

    assertFalse(spyDao.addSong(collection, song));
  }

  @Test
  void testDeleteSongSuccess() throws Exception {
    StarbugCollectionAddDao spyDao = spy(dao);

    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    doReturn(Optional.of(mock(Song.class))).when(spyDao).getPlaylistSong(any(), anyInt());

    when(stmt.executeUpdate()).thenReturn(1);

    Song song = mock(Song.class);
    when(song.getSongId()).thenReturn(1);

    assertTrue(spyDao.deleteSong(collection, song));
  }

  @Test
  void testDeleteSongNotFound() throws Exception {
    StarbugCollectionAddDao spyDao = spy(dao);

    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    doReturn(Optional.empty()).when(spyDao).getPlaylistSong(any(), anyInt());

    Song song = mock(Song.class);
    when(song.getSongId()).thenReturn(1);

    assertFalse(spyDao.deleteSong(collection, song));
  }

  @Test
  void testDeleteSongCollectionSuccess() throws Exception {
    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());

    when(stmt.executeUpdate()).thenReturn(1);

    assertTrue(dao.deleteSongCollection(collection));
  }

  @Test
  void testGetPlaylistSongNotFound() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertTrue(dao.getPlaylistSong(collection, 1).isEmpty());
  }

  @Test
  void testGetPlaylistSongFound() throws Exception {
    when(resultSet.next()).thenReturn(true);
    when(resultSet.getInt("songid")).thenReturn(1);
    when(resultSet.getString("songtitle")).thenReturn("Test Song");
    when(resultSet.getTimestamp("songreleasedate")).thenReturn(new java.sql.Timestamp(1000L));
    when(resultSet.getInt("length")).thenReturn(180);

    assertTrue(dao.getPlaylistSong(collection, 1).isPresent());
  }

  @Test
  void testAddAlbumCollectionNotFound() throws Exception {
    doReturn(Optional.empty()).when(collectionDAO).getSongCollection(anyString(), anyString());

    Album album = mock(Album.class);
    assertFalse(dao.addAlbum(collection, album));
  }

  @Test
  void testAddAlbumSuccess() throws Exception {
    StarbugCollectionAddDao spyDao = spy(dao);
    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    doReturn(Optional.empty()).when(spyDao).getPlaylistSong(any(), anyInt());

    PreparedStatement selectStmt = mock(PreparedStatement.class);
    PreparedStatement insertStmt = mock(PreparedStatement.class);
    ResultSet albumResult = mock(ResultSet.class);

    when(connection.prepareStatement(anyString())).thenReturn(selectStmt, insertStmt);
    when(selectStmt.executeQuery()).thenReturn(albumResult);
    when(albumResult.next()).thenReturn(true, false);
    when(albumResult.getInt("songid")).thenReturn(5);

    Album album = mock(Album.class);
    when(album.getAlbumId()).thenReturn(1);

    assertTrue(spyDao.addAlbum(collection, album));
    verify(insertStmt).executeBatch();
  }

  @Test
  void testDeleteAlbumCollectionNotFound() throws Exception {
    doReturn(Optional.empty()).when(collectionDAO).getSongCollection(anyString(), anyString());

    Album album = mock(Album.class);
    assertFalse(dao.deleteAlbum(collection, album));
  }

  @Test
  void testDeleteAlbumSuccess() throws Exception {
    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    when(stmt.executeUpdate()).thenReturn(1);

    Album album = mock(Album.class);
    when(album.getAlbumId()).thenReturn(1);

    assertTrue(dao.deleteAlbum(collection, album));
  }

  @Test
  void testSQLExceptionHandling() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.getSongCollectionLength(collection));
  }

  @Test
  void getPlaylist_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.getPlaylist(collection));
  }

  @Test
  void getTotalPlayTime_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.getTotalPlayTime(collection));
  }

  @Test
  void getPlaylistSong_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.getPlaylistSong(collection, 1));
  }

  @Test
  void addSong_sqlException_throwsDatabaseErrorException() throws Exception {
    StarbugCollectionAddDao spyDao = spy(dao);
    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    doReturn(Optional.empty()).when(spyDao).getPlaylistSong(any(), anyInt());
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    Song song = mock(Song.class);
    when(song.getSongId()).thenReturn(1);

    assertThrows(DatabaseErrorException.class, () -> spyDao.addSong(collection, song));
  }

  @Test
  void deleteSong_sqlException_throwsDatabaseErrorException() throws Exception {
    StarbugCollectionAddDao spyDao = spy(dao);
    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    doReturn(Optional.of(mock(Song.class))).when(spyDao).getPlaylistSong(any(), anyInt());
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    Song song = mock(Song.class);
    when(song.getSongId()).thenReturn(1);

    assertThrows(DatabaseErrorException.class, () -> spyDao.deleteSong(collection, song));
  }

  @Test
  void addAlbum_sqlException_throwsDatabaseErrorException() throws Exception {
    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    Album album = mock(Album.class);
    when(album.getAlbumId()).thenReturn(1);

    assertThrows(DatabaseErrorException.class, () -> dao.addAlbum(collection, album));
  }

  @Test
  void deleteAlbum_sqlException_throwsDatabaseErrorException() throws Exception {
    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    Album album = mock(Album.class);
    when(album.getAlbumId()).thenReturn(1);

    assertThrows(DatabaseErrorException.class, () -> dao.deleteAlbum(collection, album));
  }

  @Test
  void deleteSongCollection_sqlException_throwsDatabaseErrorException() throws Exception {
    doReturn(Optional.of(collection))
        .when(collectionDAO)
        .getSongCollection(anyString(), anyString());
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.deleteSongCollection(collection));
  }

  @Test
  void constructor_nullConnection_throwsNullPointerException() {
    assertThrows(
        NullPointerException.class, () -> new StarbugCollectionAddDao(null, collectionDAO));
  }

  @Test
  void constructor_nullCollectionDAO_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugCollectionAddDao(connection, null));
  }

  @Test
  void getPlaylist_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.getPlaylist(null));
  }

  @Test
  void getSongCollectionLength_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.getSongCollectionLength(null));
  }

  @Test
  void getTotalPlayTime_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.getTotalPlayTime(null));
  }

  @Test
  void addSong_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.addSong(null, mock(Song.class)));
  }

  @Test
  void addSong_nullSong_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.addSong(collection, null));
  }

  @Test
  void deleteSong_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.deleteSong(null, mock(Song.class)));
  }

  @Test
  void deleteSong_nullSong_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.deleteSong(collection, null));
  }

  @Test
  void addAlbum_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.addAlbum(null, mock(Album.class)));
  }

  @Test
  void addAlbum_nullAlbum_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.addAlbum(collection, null));
  }

  @Test
  void deleteAlbum_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.deleteAlbum(null, mock(Album.class)));
  }

  @Test
  void deleteAlbum_nullAlbum_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.deleteAlbum(collection, null));
  }

  @Test
  void deleteSongCollection_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.deleteSongCollection(null));
  }

  @Test
  void getPlaylistSong_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.getPlaylistSong(null, 1));
  }
}
