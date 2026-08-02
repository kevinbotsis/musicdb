package edu.rit.cs.errors;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link InvalidUserException} class.
 *
 * @author Gavin Borne
 */
class InvalidUserExceptionTest {

  @Test
  void constructor_message_storesMessage() {
    InvalidUserException ex = new InvalidUserException("invalid user");
    assertEquals("invalid user", ex.getMessage());
  }
}
