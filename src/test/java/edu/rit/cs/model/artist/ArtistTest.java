package edu.rit.cs.model.artist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link Artist} class.
 *
 * @author Gavin Borne
 */
public class ArtistTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_nullName_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new Artist(1, null));
    }
  }

  @Nested
  class Equals {
    @Test
    public void equals_sameArtistID_returnsTrue() {
      Artist a1 = new Artist(10, "Queen");
      Artist a2 = new Artist(10, "Different Name");
      assertTrue(a1.equals(a2));
    }

    @Test
    public void equals_differentArtistID_returnsFalse() {
      Artist a1 = new Artist(1, "Queen");
      Artist a2 = new Artist(2, "Queen");
      assertFalse(a1.equals(a2));
    }

    @Test
    public void equals_null_returnsFalse() {
      Artist a = new Artist(1, "Queen");
      assertFalse(a.equals(null));
    }

    @Test
    public void equals_sameInstance_returnsTrue() {
      Artist a = new Artist(1, "Queen");
      assertTrue(a.equals(a));
    }

    @SuppressWarnings("unlikely-arg-type")
    @Test
    public void equals_differentClass_returnsFalse() {
      Artist a = new Artist(1, "Queen");
      assertFalse(a.equals("Queen"));
    }
  }

  @Nested
  class HashCode {
    @Test
    public void hashCode_sameArtistID_returnsSameValue() {
      Artist a1 = new Artist(10, "Queen");
      Artist a2 = new Artist(10, "Other Name");
      assertEquals(a1.hashCode(), a2.hashCode());
    }

    @Test
    public void hashCode_differentArtistID_returnsDifferentValue() {
      Artist a1 = new Artist(1, "Queen");
      Artist a2 = new Artist(2, "Queen");
      assertNotEquals(a1.hashCode(), a2.hashCode());
    }
  }
}
