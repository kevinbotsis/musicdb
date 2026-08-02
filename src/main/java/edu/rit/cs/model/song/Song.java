package edu.rit.cs.model.song;

import java.sql.Timestamp;
import java.util.Objects;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * A song.
 *
 * @author Jack Kraemer
 */
@ToString
public class Song {
  private final @Getter int songId;
  private final @Getter @NonNull String songTitle;
  private final @NonNull Timestamp releaseDate;
  private final @Getter int length;

  /**
   * Create a new song.
   *
   * @param songId The ID of the song.
   * @param songTitle The title of the song.
   * @param releaseDate The release date of the song.
   * @param length The length of the song in seconds.
   */
  public Song(int songId, @NonNull String songTitle, @NonNull Timestamp releaseDate, int length) {
    this.songId = songId;
    this.songTitle = songTitle;
    this.releaseDate = new Timestamp(releaseDate.getTime());
    this.length = length;
  }

  /**
   * Returns a copy of the song's release date.
   *
   * @return The release date of the song.
   */
  public @NonNull Timestamp getReleaseDate() {
    return new Timestamp(releaseDate.getTime());
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Song song = (Song) o;
    return songId == song.songId;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(songId);
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
