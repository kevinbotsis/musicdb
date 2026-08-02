package edu.rit.cs.model.listen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link Listen} class.
 *
 * @author Gavin Borne
 */
public class ListenTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_nullUsername_throwsNullPointerException() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      assertThrows(NullPointerException.class, () -> new Listen(null, 1, now));
    }

    @Test
    public void constructor_nullDate_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new Listen("UserA", 1, null));
    }
  }

  @Nested
  class Equals {
    @Test
    public void equals_sameUsernameAndSongIdAndDate_returnsTrue() {
      Timestamp ts = new Timestamp(1000L);
      Listen l1 = new Listen("UserA", 10, ts);
      Listen l2 = new Listen("UserA", 10, ts);
      assertTrue(l1.equals(l2));
    }

    @Test
    public void equals_differentSongId_returnsFalse() {
      Timestamp ts = new Timestamp(1000L);
      Listen l1 = new Listen("UserA", 10, ts);
      Listen l2 = new Listen("UserA", 99, ts);
      assertFalse(l1.equals(l2));
    }

    @Test
    public void equals_differentUsername_returnsFalse() {
      Timestamp ts = new Timestamp(1000L);
      Listen l1 = new Listen("UserA", 10, ts);
      Listen l2 = new Listen("UserB", 10, ts);
      assertFalse(l1.equals(l2));
    }

    @Test
    public void equals_differentDate_returnsFalse() {
      Listen l1 = new Listen("UserA", 10, new Timestamp(1000L));
      Listen l2 = new Listen("UserA", 10, new Timestamp(2000L));
      assertFalse(l1.equals(l2));
    }

    @Test
    public void equals_null_returnsFalse() {
      Listen l = new Listen("UserA", 10, new Timestamp(1000L));
      assertFalse(l.equals(null));
    }

    @Test
    public void equals_sameInstance_returnsTrue() {
      Listen l = new Listen("UserA", 10, new Timestamp(1000L));
      assertTrue(l.equals(l));
    }

    @SuppressWarnings("unlikely-arg-type")
    @Test
    public void equals_differentClass_returnsFalse() {
      Listen l = new Listen("UserA", 10, new Timestamp(1000L));
      assertFalse(l.equals("UserA"));
    }
  }

  @Nested
  class HashCode {
    @Test
    public void hashCode_sameFields_returnsSameValue() {
      Timestamp ts = new Timestamp(1000L);
      Listen l1 = new Listen("UserA", 10, ts);
      Listen l2 = new Listen("UserA", 10, ts);
      assertEquals(l1.hashCode(), l2.hashCode());
    }

    @Test
    public void hashCode_differentSongId_returnsDifferentValue() {
      Timestamp ts = new Timestamp(1000L);
      Listen l1 = new Listen("UserA", 10, ts);
      Listen l2 = new Listen("UserA", 99, ts);
      assertNotEquals(l1.hashCode(), l2.hashCode());
    }
  }
}
