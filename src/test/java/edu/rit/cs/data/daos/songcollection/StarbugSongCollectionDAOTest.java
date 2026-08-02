package edu.rit.cs.data.daos.songcollection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.songcollection.SongCollection;
import java.sql.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link StarbugSongCollectionDao} class.
 *
 * @author Kevin Botsis
 */
class StarbugSongCollectionDaoTest {

  private Connection connection;
  private PreparedStatement stmt;
  private ResultSet resultSet;

  private StarbugSongCollectionDao dao;

  @BeforeEach
  void setup() throws Exception {
    connection = mock(Connection.class);
    stmt = mock(PreparedStatement.class);
    resultSet = mock(ResultSet.class);

    dao = new StarbugSongCollectionDao(connection);

    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
  }

  @Test
  void testGetSongCollectionNames() throws Exception {
    when(resultSet.next()).thenReturn(true, true, false);
    when(resultSet.getString("name")).thenReturn("c1", "c2");

    List<String> result = dao.getSongCollectionNames("user1");

    assertEquals(2, result.size());
  }

  @Test
  void testGetSongCollectionFound() throws Exception {
    when(resultSet.next()).thenReturn(true);
    when(resultSet.getString("username")).thenReturn("user1");
    when(resultSet.getString("collectionname")).thenReturn("fav");

    assertTrue(dao.getSongCollection("user1", "fav").isPresent());
  }

  @Test
  void testGetSongCollectionNotFound() throws Exception {
    when(resultSet.next()).thenReturn(false);

    assertTrue(dao.getSongCollection("user1", "fav").isEmpty());
  }

  @Test
  void testCreateSongCollectionSuccess() throws Exception {
    StarbugSongCollectionDao spyDao = spy(dao);

    doReturn(Optional.empty()).when(spyDao).getSongCollection(anyString(), anyString());

    when(stmt.executeUpdate()).thenReturn(1);

    assertTrue(spyDao.createSongCollection(new SongCollection("user1", "fav")));
  }

  @Test
  void testCreateSongCollectionAlreadyExists() throws Exception {
    StarbugSongCollectionDao spyDao = spy(dao);

    doReturn(Optional.of(new SongCollection("user1", "fav")))
        .when(spyDao)
        .getSongCollection(anyString(), anyString());

    assertFalse(spyDao.createSongCollection(new SongCollection("user1", "fav")));
  }

  @Test
  void testUpdateSongCollectionNameSuccess() throws Exception {
    StarbugSongCollectionDao spyDao = spy(dao);

    doReturn(Optional.empty()).when(spyDao).getSongCollection(anyString(), eq("newName"));
    doReturn(Optional.of(new SongCollection("user1", "oldName")))
        .when(spyDao)
        .getSongCollection(anyString(), eq("oldName"));

    when(stmt.executeUpdate()).thenReturn(1);

    assertTrue(spyDao.updateSongCollectionName(new SongCollection("user1", "oldName"), "newName"));
  }

  @Test
  void testUpdateSongCollectionNameConflict() throws Exception {
    StarbugSongCollectionDao spyDao = spy(dao);

    doReturn(Optional.of(new SongCollection("user1", "newName")))
        .when(spyDao)
        .getSongCollection(anyString(), eq("newName"));

    assertFalse(spyDao.updateSongCollectionName(new SongCollection("user1", "oldName"), "newName"));
  }

  @Test
  void testDeleteSongCollectionSuccess() throws Exception {
    StarbugSongCollectionDao spyDao = spy(dao);

    doReturn(Optional.of(new SongCollection("user1", "fav")))
        .when(spyDao)
        .getSongCollection(anyString(), anyString());

    when(stmt.executeUpdate()).thenReturn(1);

    assertTrue(spyDao.deleteSongCollection("user1", "fav"));
  }

  @Test
  void testDeleteSongCollectionNotFound() throws Exception {
    StarbugSongCollectionDao spyDao = spy(dao);

    doReturn(Optional.empty()).when(spyDao).getSongCollection(anyString(), anyString());

    assertFalse(spyDao.deleteSongCollection("user1", "fav"));
  }

  @Test
  void testSQLExceptionHandling() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.getSongCollectionNames("user1"));
  }

  @Test
  void testGetSongCollectionSQLException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> dao.getSongCollection("user1", "fav"));
  }

  @Test
  void testCreateSongCollectionSQLException() throws Exception {
    StarbugSongCollectionDao spyDao = spy(dao);
    doReturn(Optional.empty()).when(spyDao).getSongCollection(anyString(), anyString());
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(
        DatabaseErrorException.class,
        () -> spyDao.createSongCollection(new SongCollection("user1", "fav")));
  }

  @Test
  void testUpdateSongCollectionNameSQLException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(
        DatabaseErrorException.class,
        () -> dao.updateSongCollectionName(new SongCollection("user1", "oldName"), "newName"));
  }

  @Test
  void testDeleteSongCollectionSQLException() throws Exception {
    StarbugSongCollectionDao spyDao = spy(dao);
    doReturn(Optional.of(new SongCollection("user1", "fav")))
        .when(spyDao)
        .getSongCollection(anyString(), anyString());
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

    assertThrows(DatabaseErrorException.class, () -> spyDao.deleteSongCollection("user1", "fav"));
  }

  @Test
  void constructor_nullConnection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugSongCollectionDao(null));
  }

  @Test
  void getSongCollectionNames_nullUsername_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.getSongCollectionNames(null));
  }

  @Test
  void getSongCollection_nullUsername_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.getSongCollection(null, "fav"));
  }

  @Test
  void getSongCollection_nullName_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.getSongCollection("user1", null));
  }

  @Test
  void createSongCollection_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.createSongCollection(null));
  }

  @Test
  void updateSongCollectionName_nullCollection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.updateSongCollectionName(null, "newName"));
  }

  @Test
  void updateSongCollectionName_nullName_throwsNullPointerException() {
    assertThrows(
        NullPointerException.class,
        () -> dao.updateSongCollectionName(new SongCollection("user1", "fav"), null));
  }

  @Test
  void deleteSongCollection_nullUsername_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.deleteSongCollection(null, "fav"));
  }

  @Test
  void deleteSongCollection_nullName_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.deleteSongCollection("user1", null));
  }
}
