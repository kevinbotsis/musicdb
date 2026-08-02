package edu.rit.cs.data.daos.album;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.album.Album;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for the {@link StarbugAlbumDao} class.
 *
 * @author Ben Wingerter
 */
@ExtendWith(MockitoExtension.class)
public class StarbugAlbumDAOTest {
  @Mock Connection connection;
  @Mock PreparedStatement stmt;
  @Mock ResultSet resultSet;

  private StarbugAlbumDao dao;

  @BeforeEach
  public void setUp() {
    this.dao = new StarbugAlbumDao(connection);
  }

  @Test
  public void getAlbumWhenExists() throws Exception {
    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);

    when(resultSet.next()).thenReturn(true);
    when(resultSet.getInt("albumid")).thenReturn(1);
    when(resultSet.getString("albumname")).thenReturn("Test Album");
    when(resultSet.getTimestamp("albumreleasedate")).thenReturn(new Timestamp(0));

    Optional<Album> result = dao.getAlbum(1);

    assertTrue(result.isPresent());
    assertEquals(1, result.get().getAlbumId());
    assertEquals("Test Album", result.get().getAlbumName());
  }

  @Test
  public void getAlbumNotExists() throws Exception {
    when(connection.prepareStatement(anyString())).thenReturn(stmt);
    when(stmt.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(false);

    Optional<Album> result = dao.getAlbum(999);
    assertFalse(result.isPresent());
  }

  @Test
  public void getAlbumThrowsDatabaseExpcetion() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("query failed"));
    assertThrows(DatabaseErrorException.class, () -> dao.getAlbum(1));
  }

  @Test
  public void constructorThrowsNullPointerExpcetion() throws Exception {
    assertThrows(NullPointerException.class, () -> new StarbugAlbumDao(null));
  }
}
