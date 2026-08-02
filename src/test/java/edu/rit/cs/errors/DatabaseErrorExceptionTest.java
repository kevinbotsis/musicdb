package edu.rit.cs.errors;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link DatabaseErrorException} class.
 *
 * @author Gavin Borne
 */
class DatabaseErrorExceptionTest {

  @Test
  void constructor_messageOnly_storesMessage() {
    DatabaseErrorException ex = new DatabaseErrorException("test error");
    assertEquals("test error", ex.getMessage());
  }

  @Test
  void constructor_messageAndCause_storesMessageAndCause() {
    Throwable cause = new RuntimeException("cause");
    DatabaseErrorException ex = new DatabaseErrorException("test error", cause);
    assertEquals("test error", ex.getMessage());
    assertEquals(cause, ex.getCause());
  }
}
