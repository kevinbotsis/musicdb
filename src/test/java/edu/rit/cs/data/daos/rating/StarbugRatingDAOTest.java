package edu.rit.cs.data.daos.rating;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.rit.cs.errors.DatabaseErrorException;
import java.sql.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for the {@link StarbugRatingDao} class.
 *
 * @author Gavin Borne
 */
@ExtendWith(MockitoExtension.class)
class StarbugRatingDaoTest {

  @Mock Connection connection;
  @Mock PreparedStatement stmt;

  private StarbugRatingDao dao;

  @BeforeEach
  void setUp() {
    dao = new StarbugRatingDao(connection);
  }

  @Test
  void rateSong_success_executesUpdate() throws Exception {
    when(connection.prepareStatement(anyString())).thenReturn(stmt);

    assertDoesNotThrow(() -> dao.rateSong("alice", 1, 5));
    verify(stmt).executeUpdate();
  }

  @Test
  void rateSong_sqlException_throwsDatabaseErrorException() throws Exception {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("insert failed"));

    assertThrows(DatabaseErrorException.class, () -> dao.rateSong("alice", 1, 5));
  }

  @Test
  void rateSong_nullUsername_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> dao.rateSong(null, 1, 5));
  }

  @Test
  void constructor_nullConnection_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new StarbugRatingDao(null));
  }
}
