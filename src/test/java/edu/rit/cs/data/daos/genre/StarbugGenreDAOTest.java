package edu.rit.cs.data.daos.genre;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.genre.Genre;
import java.sql.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for the {@link StarbugGenreDao} class.
 *
 * @author Gavin Borne
 */
@ExtendWith(MockitoExtension.class)
class StarbugGenreDaoTest {

  @Mock Connection connection;
  @Mock PreparedStatement stmt;
  @Mock ResultSet resultSet;

  private StarbugGenreDao dao;

  @BeforeEach
  void setUp() {
    dao = new StarbugGenreDao(connection);
  }

  @Test
  void getGenre_exists_returnsGenre() throws Exception {
    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(true);
    when(resultSet.getInt("genreid")).thenReturn(1);
    when(resultSet.getString("genrename")).thenReturn("Rock");

    Optional<Genre> result = dao.getGenre(1);

    assertTrue(result.isPresent());
    assertEquals(1, result.get().getGenreId());
    assertEquals("Rock", result.get().getGenreName());
  }

  @Test
  void getGenre_notExists_returnsEmpty() throws Exception {
    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(false);

    assertTrue(dao.getGenre(999).isEmpty());
  }

  @Test
  void getGenre_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("query failed"));

    assertThrows(DatabaseErrorException.class, () -> dao.getGenre(1));
  }

  @Test
  void getGenreSong_exists_returnsGenre() throws Exception {
    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(true);
    when(resultSet.getInt("genreid")).thenReturn(2);
    when(resultSet.getString("genrename")).thenReturn("Jazz");

    Optional<Genre> result = dao.getGenreSong(5);

    assertTrue(result.isPresent());
    assertEquals(2, result.get().getGenreId());
  }

  @Test
  void getGenreSong_notExists_returnsEmpty() throws Exception {
    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(false);

    assertTrue(dao.getGenreSong(5).isEmpty());
  }

  @Test
  void getGenreSong_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("query failed"));

    assertThrows(DatabaseErrorException.class, () -> dao.getGenreSong(5));
  }

  @Test
  void constructor_nullConnection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugGenreDao(null));
  }
}
