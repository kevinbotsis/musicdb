package edu.rit.cs.model.songcollection;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SongCollectionTest {

  @Test
  void testConstructorAndGetters() {
    SongCollection collection = new SongCollection("user1", "favorites");

    assertEquals("user1", collection.getUsername(), "Username should match constructor value");
    assertEquals(
        "favorites", collection.getName(), "Collection name should match constructor value");
  }

  @Test
  void testEqualsSameObject() {
    SongCollection collection = new SongCollection("user1", "favorites");

    assertEquals(collection, collection, "An object should equal itself");
  }

  @Test
  void testEqualsEqualObjects() {
    SongCollection collection1 = new SongCollection("user1", "favorites");
    SongCollection collection2 = new SongCollection("user1", "favorites");

    assertEquals(collection1, collection2, "Objects with same username and name should be equal");
  }

  @Test
  void testEqualsDifferentUsername() {
    SongCollection collection1 = new SongCollection("user1", "favorites");
    SongCollection collection2 = new SongCollection("user2", "favorites");

    assertNotEquals(
        collection1, collection2, "Objects with different usernames should not be equal");
  }

  @Test
  void testEqualsDifferentName() {
    SongCollection collection1 = new SongCollection("user1", "favorites");
    SongCollection collection2 = new SongCollection("user1", "chill");

    assertNotEquals(
        collection1, collection2, "Objects with different collection names should not be equal");
  }

  @Test
  void testEqualsNullAndDifferentClass() {
    SongCollection collection = new SongCollection("user1", "favorites");

    assertNotEquals(collection, null, "Object should not equal null");
    assertNotEquals(collection, "string", "Object should not equal different class");
  }

  @Test
  void testHashCodeConsistency() {
    SongCollection collection1 = new SongCollection("user1", "favorites");
    SongCollection collection2 = new SongCollection("user1", "favorites");

    assertEquals(
        collection1.hashCode(),
        collection2.hashCode(),
        "Equal objects must have the same hash code");
  }

  @Test
  void testHashCodeDifferentObjects() {
    SongCollection collection1 = new SongCollection("user1", "favorites");
    SongCollection collection2 = new SongCollection("user2", "chill");

    assertNotEquals(
        collection1.hashCode(),
        collection2.hashCode(),
        "Different objects should ideally have different hash codes");
  }

  @Test
  void constructor_nullUsername_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new SongCollection(null, "favorites"));
  }

  @Test
  void constructor_nullName_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new SongCollection("user1", null));
  }
}
