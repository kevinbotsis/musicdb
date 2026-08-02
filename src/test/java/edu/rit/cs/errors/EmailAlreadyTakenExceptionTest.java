package edu.rit.cs.errors;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link EmailAlreadyTakenException} class.
 *
 * @author Gavin Borne
 */
class EmailAlreadyTakenExceptionTest {

  @Test
  void constructor_message_storesMessage() {
    EmailAlreadyTakenException ex = new EmailAlreadyTakenException("email taken");
    assertEquals("email taken", ex.getMessage());
  }
}
