package edu.rit.cs.model.songcollection;

import java.util.Objects;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * Represents a named collection of songs owned by a specific user.
 *
 * <p>A SongCollection is uniquely identified by a username and a collection name.
 *
 * @author Kevin Botsis
 */
@ToString
public class SongCollection {

  /** The username of the collection owner. */
  private final @Getter @NonNull String username;

  /** The name of the song collection. */
  private final @Getter @NonNull String name;

  /**
   * Constructs a SongCollection with the specified owner and name.
   *
   * @param username The username of the collection owner.
   * @param name The name of the song collection.
   */
  public SongCollection(@NonNull String username, @NonNull String name) {
    this.username = username;
    this.name = name;
  }

  /**
   * Compares this SongCollection to another object for equality.
   *
   * <p>Two SongCollection objects are considered equal if they have the same username and
   * collection name.
   *
   * @param o The object to compare with.
   * @return {@code true} if the objects are equal; {@code false} otherwise.
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SongCollection collection = (SongCollection) o;
    return username.equals(collection.username) && name.equals(collection.name);
  }

  /**
   * Computes the hash code for this SongCollection.
   *
   * <p>The hash code is based on the username and collection name.
   *
   * @return The hash code value.
   */
  @Override
  public int hashCode() {
    return Objects.hash(username, name);
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
