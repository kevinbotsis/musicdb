package edu.rit.cs.model.genre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link Genre} class.
 *
 * @author Gavin Borne
 */
public class GenreTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_nullName_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new Genre(1, null));
    }
  }

  @Nested
  class Equals {
    @Test
    public void equals_sameGenreID_returnsTrue() {
      Genre g1 = new Genre(5, "Rock");
      Genre g2 = new Genre(5, "Jazz");
      assertTrue(g1.equals(g2));
    }

    @Test
    public void equals_differentGenreID_returnsFalse() {
      Genre g1 = new Genre(1, "Rock");
      Genre g2 = new Genre(2, "Rock");
      assertFalse(g1.equals(g2));
    }

    @Test
    public void equals_null_returnsFalse() {
      Genre g = new Genre(1, "Rock");
      assertFalse(g.equals(null));
    }

    @Test
    public void equals_sameInstance_returnsTrue() {
      Genre g = new Genre(1, "Rock");
      assertTrue(g.equals(g));
    }

    @SuppressWarnings("unlikely-arg-type")
    @Test
    public void equals_differentClass_returnsFalse() {
      Genre g = new Genre(1, "Rock");
      assertFalse(g.equals("Rock"));
    }
  }

  @Nested
  class HashCode {
    @Test
    public void hashCode_sameGenreID_returnsSameValue() {
      Genre g1 = new Genre(5, "Rock");
      Genre g2 = new Genre(5, "Jazz");
      assertEquals(g1.hashCode(), g2.hashCode());
    }

    @Test
    public void hashCode_differentGenreID_returnsDifferentValue() {
      Genre g1 = new Genre(1, "Rock");
      Genre g2 = new Genre(2, "Rock");
      assertNotEquals(g1.hashCode(), g2.hashCode());
    }
  }
}
