package edu.rit.cs.model.listen;

import java.sql.Timestamp;
import java.util.Objects;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * Represents a single listen event, recording when a user played a specific song.
 *
 * <p>A listen is uniquely identified by the combination of username, song ID, and timestamp.
 *
 * @author Selene Shen
 */
@ToString
public class Listen {
  private final @Getter @NonNull String username;
  private final @Getter int songId;
  private final @NonNull Timestamp date;

  /**
   * Create a new listen event.
   *
   * @param username The username of the user who listened.
   * @param songId The ID of the song the user listened to.
   * @param date The date the user listened to the song.
   */
  public Listen(@NonNull String username, int songId, @NonNull Timestamp date) {
    this.username = username;
    this.songId = songId;
    this.date = new Timestamp(date.getTime());
  }

  /**
   * Returns a copy of the listen event's date.
   *
   * @return The date the user listened to the song.
   */
  public @NonNull Timestamp getDate() {
    return new Timestamp(date.getTime());
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Listen listen = (Listen) o;
    return username.equals(listen.username) && songId == listen.songId && date.equals(listen.date);
  }

  @Override
  public int hashCode() {
    return Objects.hash(username, songId, date);
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
