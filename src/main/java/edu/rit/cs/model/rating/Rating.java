package edu.rit.cs.model.rating;

import java.util.Objects;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * Represents a user's rating of a specific song.
 *
 * <p>A rating is uniquely identified by the combination of username and song ID.
 *
 * @author Jack Kraemer
 */
@ToString
public class Rating {
  private final @Getter @NonNull String username;
  private final @Getter int songId;
  private final @Getter int rating;

  /**
   * Create a new rating instance.
   *
   * @param username The name of the user making the rating.
   * @param songId The ID of the song the user rated.
   * @param rating What the user rated the song (1-5 stars).
   */
  public Rating(@NonNull String username, int songId, int rating) {
    this.username = username;
    this.songId = songId;
    this.rating = rating;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Rating rating = (Rating) o;
    return username.equals(rating.username) && songId == rating.songId;
  }

  @Override
  public int hashCode() {
    return Objects.hash(username, songId);
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
