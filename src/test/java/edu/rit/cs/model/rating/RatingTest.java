package edu.rit.cs.model.rating;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link Rating} class.
 *
 * @author Gavin Borne
 */
public class RatingTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_nullUsername_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new Rating(null, 1, 5));
    }
  }

  @Nested
  class Equals {
    @Test
    public void equals_sameUsernameAndSongId_returnsTrue() {
      Rating r1 = new Rating("UserA", 10, 4);
      Rating r2 = new Rating("UserA", 10, 5);
      assertTrue(r1.equals(r2));
    }

    @Test
    public void equals_differentSongId_returnsFalse() {
      Rating r1 = new Rating("UserA", 10, 4);
      Rating r2 = new Rating("UserA", 20, 4);
      assertFalse(r1.equals(r2));
    }

    @Test
    public void equals_differentUsername_returnsFalse() {
      Rating r1 = new Rating("UserA", 10, 4);
      Rating r2 = new Rating("UserB", 10, 4);
      assertFalse(r1.equals(r2));
    }

    @Test
    public void equals_null_returnsFalse() {
      Rating r = new Rating("UserA", 10, 4);
      assertFalse(r.equals(null));
    }

    @Test
    public void equals_sameInstance_returnsTrue() {
      Rating r = new Rating("UserA", 10, 4);
      assertTrue(r.equals(r));
    }

    @SuppressWarnings("unlikely-arg-type")
    @Test
    public void equals_differentClass_returnsFalse() {
      Rating r = new Rating("UserA", 10, 4);
      assertFalse(r.equals("UserA"));
    }
  }

  @Nested
  class HashCode {
    @Test
    public void hashCode_sameUsernameAndSongId_returnsSameValue() {
      Rating r1 = new Rating("UserA", 10, 4);
      Rating r2 = new Rating("UserA", 10, 5);
      assertEquals(r1.hashCode(), r2.hashCode());
    }

    @Test
    public void hashCode_differentSongId_returnsDifferentValue() {
      Rating r1 = new Rating("UserA", 10, 4);
      Rating r2 = new Rating("UserA", 20, 4);
      assertNotEquals(r1.hashCode(), r2.hashCode());
    }
  }
}
