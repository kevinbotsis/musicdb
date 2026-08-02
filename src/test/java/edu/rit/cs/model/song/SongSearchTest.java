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
 * Tests for the {@link SongSearch} class.
 *
 * @author Gavin Borne
 */
public class SongSearchTest {

  private static Song makeSong(int id) {
    return new Song(id, "Title", new Timestamp(1000L), 180);
  }

  @Nested
  class Constructor {
    @Test
    public void constructor_nullSong_throwsNullPointerException() {
      assertThrows(
          NullPointerException.class, () -> new SongSearch(null, "Artist", "Album", 1, "Rock", 0));
    }

    @Test
    public void constructor_nullArtistName_throwsNullPointerException() {
      assertThrows(
          NullPointerException.class,
          () -> new SongSearch(makeSong(1), null, "Album", 1, "Rock", 0));
    }

    @Test
    public void constructor_nullAlbumName_throwsNullPointerException() {
      assertThrows(
          NullPointerException.class,
          () -> new SongSearch(makeSong(1), "Artist", null, 1, "Rock", 0));
    }

    @Test
    public void constructor_nullGenreName_throwsNullPointerException() {
      assertThrows(
          NullPointerException.class,
          () -> new SongSearch(makeSong(1), "Artist", "Album", 1, null, 0));
    }
  }

  @Nested
  class Equals {
    @Test
    public void equals_sameSong_returnsTrue() {
      SongSearch s1 = new SongSearch(makeSong(10), "ArtistA", "AlbumA", 1, "Rock", 5);
      SongSearch s2 = new SongSearch(makeSong(10), "ArtistB", "AlbumB", 2, "Jazz", 10);
      assertTrue(s1.equals(s2));
    }

    @Test
    public void equals_differentSong_returnsFalse() {
      SongSearch s1 = new SongSearch(makeSong(1), "Artist", "Album", 1, "Rock", 0);
      SongSearch s2 = new SongSearch(makeSong(2), "Artist", "Album", 1, "Rock", 0);
      assertFalse(s1.equals(s2));
    }

    @Test
    public void equals_null_returnsFalse() {
      SongSearch s = new SongSearch(makeSong(1), "Artist", "Album", 1, "Rock", 0);
      assertFalse(s.equals(null));
    }

    @Test
    public void equals_sameInstance_returnsTrue() {
      SongSearch s = new SongSearch(makeSong(1), "Artist", "Album", 1, "Rock", 0);
      assertTrue(s.equals(s));
    }

    @SuppressWarnings("unlikely-arg-type")
    @Test
    public void equals_differentClass_returnsFalse() {
      SongSearch s = new SongSearch(makeSong(1), "Artist", "Album", 1, "Rock", 0);
      assertFalse(s.equals("not a song search"));
    }
  }

  @Nested
  class SongSearchTypeToString {
    @Test
    public void toString_songName_returnsTitleCase() {
      assertEquals("Song Name", SongSearchType.SONG_NAME.toString());
    }

    @Test
    public void toString_artistName_returnsTitleCase() {
      assertEquals("Artist Name", SongSearchType.ARTIST_NAME.toString());
    }
  }

  @Nested
  class HashCode {
    @Test
    public void hashCode_sameSong_returnsSameValue() {
      SongSearch s1 = new SongSearch(makeSong(10), "ArtistA", "AlbumA", 1, "Rock", 5);
      SongSearch s2 = new SongSearch(makeSong(10), "ArtistB", "AlbumB", 2, "Jazz", 10);
      assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void hashCode_differentSong_returnsDifferentValue() {
      SongSearch s1 = new SongSearch(makeSong(1), "Artist", "Album", 1, "Rock", 0);
      SongSearch s2 = new SongSearch(makeSong(2), "Artist", "Album", 1, "Rock", 0);
      assertNotEquals(s1.hashCode(), s2.hashCode());
    }
  }
}
