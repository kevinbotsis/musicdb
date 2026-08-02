package edu.rit.cs.model.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link Follow} class.
 *
 * @author Gavin Borne
 */
public class FollowTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_nullUserFollowing_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new Follow(null, "UserB"));
    }

    @Test
    public void constructor_nullUserFollowed_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new Follow("UserA", null));
    }
  }

  @Nested
  class Equals {
    @Test
    public void equals_sameFollowingAndFollowed_returnsTrue() {
      Follow f1 = new Follow("UserA", "UserB");
      Follow f2 = new Follow("UserA", "UserB");
      assertTrue(f1.equals(f2));
    }

    @Test
    public void equals_differentFollowing_returnsFalse() {
      Follow f1 = new Follow("UserA", "UserB");
      Follow f2 = new Follow("UserC", "UserB");
      assertFalse(f1.equals(f2));
    }

    @Test
    public void equals_differentFollowed_returnsFalse() {
      Follow f1 = new Follow("UserA", "UserB");
      Follow f2 = new Follow("UserA", "UserC");
      assertFalse(f1.equals(f2));
    }

    @Test
    public void equals_null_returnsFalse() {
      Follow f = new Follow("UserA", "UserB");
      assertFalse(f.equals(null));
    }

    @Test
    public void equals_sameInstance_returnsTrue() {
      Follow f = new Follow("UserA", "UserB");
      assertTrue(f.equals(f));
    }

    @SuppressWarnings("unlikely-arg-type")
    @Test
    public void equals_differentClass_returnsFalse() {
      Follow f = new Follow("UserA", "UserB");
      assertFalse(f.equals("UserA"));
    }
  }

  @Nested
  class HashCode {
    @Test
    public void hashCode_sameFollowRelationship_returnsSameValue() {
      Follow f1 = new Follow("UserA", "UserB");
      Follow f2 = new Follow("UserA", "UserB");
      assertEquals(f1.hashCode(), f2.hashCode());
    }

    @Test
    public void hashCode_differentFollowRelationship_returnsDifferentValue() {
      Follow f1 = new Follow("UserA", "UserB");
      Follow f2 = new Follow("UserA", "UserC");
      assertNotEquals(f1.hashCode(), f2.hashCode());
    }
  }
}
