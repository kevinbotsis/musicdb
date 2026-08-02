package edu.rit.cs.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link PasswordService} class.
 *
 * @author Gavin Borne
 */
public class PasswordServiceTest {
  @Nested
  class Constructor {

    @Test
    public void constructor_utilityClass_throwsIllegalStateException() throws Exception {
      java.lang.reflect.Constructor<PasswordService> constructor =
          PasswordService.class.getDeclaredConstructor();
      constructor.setAccessible(true);
      InvocationTargetException ex =
          assertThrows(InvocationTargetException.class, () -> constructor.newInstance());
      assertInstanceOf(IllegalStateException.class, ex.getCause());
    }
  }

  @Nested
  class Hash {

    @Test
    public void hash_nullPassword_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> PasswordService.hash(null));
    }
  }

  @Nested
  class Verify {

    @Test
    public void verify_correctPassword_returnsTrue() throws Exception {
      // arrange
      String password = "Password1!";
      String hashed = PasswordService.hash(password);
      // assert
      assertTrue(PasswordService.verify(password, hashed));
    }

    @Test
    public void verify_incorrectPassword_returnsFalse() throws Exception {
      // arrange
      String password = "Password1!";
      String hashed = PasswordService.hash("Password2!");
      // assert
      assertFalse(PasswordService.verify(password, hashed));
    }

    @Test
    public void verify_nullPassword_throwsNullPointerException() throws Exception {
      // arrange
      String password = null;
      String hashed = PasswordService.hash("Password2!");
      // assert
      assertThrows(NullPointerException.class, () -> PasswordService.verify(password, hashed));
    }

    @Test
    public void verify_nullHash_throwsNullPointerException() throws Exception {
      // arrange
      String password = "Password1!";
      String hashed = null;
      // assert
      assertThrows(NullPointerException.class, () -> PasswordService.verify(password, hashed));
    }
  }
}
