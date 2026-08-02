package edu.rit.cs.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link SortDirection} enum.
 *
 * @author Gavin Borne
 */
class SortDirectionTest {

  @Test
  void ascending_toString_returnsTitleCase() {
    assertEquals("Ascending", SortDirection.ASCENDING.toString());
  }

  @Test
  void descending_toString_returnsTitleCase() {
    assertEquals("Descending", SortDirection.DESCENDING.toString());
  }
}
