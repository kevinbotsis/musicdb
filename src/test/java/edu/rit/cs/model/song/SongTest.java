package edu.rit.cs.model.song;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link Song} class.
 *
 * @author Gavin Borne
 */
public class SongTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_nullTitle_throwsNullPointerException() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      assertThrows(NullPointerException.class, () -> new Song(1, null, now, 180));
    }

    @Test
    public void constructor_nullReleaseDate_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new Song(1, "Bohemian Rhapsody", null, 354));
    }
  }

  @Nested
  class Equals {
    @Test
    public void equals_sameSongID_returnsTrue() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      Song song1 = new Song(42, "Song A", now, 200);
      Song song2 = new Song(42, "Song B", now, 300);
      assertTrue(song1.equals(song2));
    }

    @Test
    public void equals_differentSongID_returnsFalse() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      Song song1 = new Song(1, "Song A", now, 200);
      Song song2 = new Song(2, "Song A", now, 200);
      assertFalse(song1.equals(song2));
    }

    @Test
    public void equals_null_returnsFalse() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      Song song = new Song(1, "Song A", now, 200);
      assertFalse(song.equals(null));
    }

    @Test
    public void equals_sameInstance_returnsTrue() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      Song song = new Song(1, "Song A", now, 200);
      assertTrue(song.equals(song));
    }

    @SuppressWarnings("unlikely-arg-type")
    @Test
    public void equals_differentClass_returnsFalse() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      Song song = new Song(1, "Song A", now, 200);
      assertFalse(song.equals("not a song"));
    }
  }

  @Nested
  class HashCode {
    @Test
    public void hashCode_sameSongID_returnsSameValue() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      Song song1 = new Song(42, "Song A", now, 200);
      Song song2 = new Song(42, "Song B", now, 300);
      assertEquals(song1.hashCode(), song2.hashCode());
    }

    @Test
    public void hashCode_differentSongID_returnsDifferentValue() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      Song song1 = new Song(1, "Song A", now, 200);
      Song song2 = new Song(2, "Song A", now, 200);
      assertNotEquals(song1.hashCode(), song2.hashCode());
    }
  }
}
