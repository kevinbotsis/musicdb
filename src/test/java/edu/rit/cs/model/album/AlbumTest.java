package edu.rit.cs.model.album;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AlbumTest {
  private Timestamp timestamp;

  @BeforeEach
  public void setUp() {
    this.timestamp = new Timestamp(System.currentTimeMillis());
  }

  @Test
  public void constructorThrowsNullPointerExceptionOnNullName() throws Exception {
    // arrange
    int id = 12380124;
    String name = null;
    // assert
    assertThrows(NullPointerException.class, () -> new Album(id, name, timestamp));
  }

  @Test
  public void equalsReturnsTrueForEqualUsers() {
    // arrange
    int id = 12380124;
    String name = "Graduation";
    Album album1 = new Album(id, name, timestamp);
    Album album2 = new Album(id, name, timestamp);
    // assert
    assertTrue(album1.equals(album2));
  }

  @Test
  public void equalsReturnsFalseForNonEqualUsers() {
    // arrange
    int id = 12380124;
    String name = "Graduation";
    Album album1 = new Album(id, name, timestamp);
    Album album2 = new Album(478219442, name, timestamp);
    // assert
    assertFalse(album1.equals(album2));
  }

  @Test
  public void equalsReturnsFalseForNull() {
    // arrange
    int id = 12380124;
    String name = "Graduation";
    Album album1 = new Album(id, name, timestamp);
    // assert
    assertFalse(album1.equals(null));
  }

  @Test
  public void equalsReturnsTrueForSameInstance() {
    Album album = new Album(12380124, "Graduation", timestamp);
    assertTrue(album.equals(album));
  }

  @SuppressWarnings("unlikely-arg-type")
  @Test
  public void equalsReturnsFalseForDifferentClass() {
    Album album = new Album(12380124, "Graduation", timestamp);
    assertFalse(album.equals("not an album"));
  }

  @Test
  public void hashCodeIsConsistentForEqualAlbums() {
    Album album1 = new Album(12380124, "Graduation", timestamp);
    Album album2 = new Album(12380124, "Graduation", timestamp);
    assertEquals(album1.hashCode(), album2.hashCode());
  }
}
