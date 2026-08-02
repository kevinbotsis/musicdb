package edu.rit.cs.model.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link User} class.
 *
 * @author Gavin Borne
 */
public class UserTest {
  @Nested
  class Constructor {
    @Test
    public void constructor_nullUsername_throwsNullPointerException() throws Exception {
      // arrange
      String username = null;
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      // assert
      assertThrows(
          NullPointerException.class,
          () -> new User(username, firstName, lastName, email, now, now));
    }

    @Test
    public void constructor_nullFirstName_throwsNullPointerException() throws Exception {
      // arrange
      String username = "BenW";
      String firstName = null;
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      // assert
      assertThrows(
          NullPointerException.class,
          () -> new User(username, firstName, lastName, email, now, now));
    }

    @Test
    public void constructor_nullLastName_throwsNullPointerException() throws Exception {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = null;
      String email = "bmw3158@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      // assert
      assertThrows(
          NullPointerException.class,
          () -> new User(username, firstName, lastName, email, now, now));
    }

    @Test
    public void constructor_nullEmail_throwsNullPointerException() throws Exception {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = null;
      Timestamp now = new Timestamp(System.currentTimeMillis());
      // assert
      assertThrows(
          NullPointerException.class,
          () -> new User(username, firstName, lastName, email, now, now));
    }

    @Test
    public void constructor_nullCreationDate_throwsNullPointerException() throws Exception {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp dateCreated = null;
      // assert
      assertThrows(
          NullPointerException.class,
          () ->
              new User(
                  username,
                  firstName,
                  lastName,
                  email,
                  dateCreated,
                  new Timestamp(System.currentTimeMillis())));
    }

    @Test
    public void constructor_nullLastAccess_throwsNullPointerException() throws Exception {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp lastAccess = null;
      // assert
      assertThrows(
          NullPointerException.class,
          () ->
              new User(
                  username,
                  firstName,
                  lastName,
                  email,
                  new Timestamp(System.currentTimeMillis()),
                  lastAccess));
    }
  }

  @Nested
  class Equals {
    @Test
    public void equals_sameObject_returnsTrue() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      User user = new User("BenW", "Ben", "Wingerter", "bmw3158@rit.edu", now, now);
      assertTrue(user.equals(user));
    }

    @Test
    public void equals_equalUsers_returnsTrue() {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      User user1 = new User(username, firstName, lastName, email, now, now);
      User user2 = new User(username, firstName, lastName, email, now, now);
      // assert
      assertTrue(user1.equals(user2));
    }

    @Test
    public void equals_differentUsername_returnsFalse() {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      User user1 = new User(username, firstName, lastName, email, now, now);
      User user2 = new User("KevinB", firstName, lastName, email, now, now);
      // assert
      assertFalse(user1.equals(user2));
    }

    @Test
    public void equals_null_returnsFalse() {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      User user1 = new User(username, firstName, lastName, email, now, now);
      // assert
      assertFalse(user1.equals(null));
    }

    @SuppressWarnings("unlikely-arg-type")
    @Test
    public void equals_differentClass_returnsFalse() {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      User user1 = new User(username, firstName, lastName, email, now, now);
      // assert
      assertFalse(user1.equals(""));
    }
  }

  @Nested
  class HashCode {
    @Test
    public void hashCode_equalUsers_returnsSameValue() {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      User user1 = new User(username, firstName, lastName, email, now, now);
      User user2 = new User(username, firstName, lastName, email, now, now);
      // assert
      assertEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    public void hashCode_differentUsers_returnsDifferentValue() {
      // arrange
      String username = "BenW";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      User user1 = new User(username, firstName, lastName, email, now, now);
      User user2 = new User("KevinB", firstName, lastName, email, now, now);
      // assert
      assertNotEquals(user1.hashCode(), user2.hashCode());
    }
  }
}
