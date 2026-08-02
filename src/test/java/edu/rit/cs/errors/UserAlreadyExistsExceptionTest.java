package edu.rit.cs.errors;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link UserAlreadyExistsException} class.
 *
 * @author Gavin Borne
 */
class UserAlreadyExistsExceptionTest {

  @Test
  void constructor_message_storesMessage() {
    UserAlreadyExistsException ex = new UserAlreadyExistsException("user exists");
    assertEquals("user exists", ex.getMessage());
  }
}
