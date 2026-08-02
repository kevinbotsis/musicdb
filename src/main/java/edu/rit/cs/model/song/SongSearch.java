package edu.rit.cs.model.song;

import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * A song search result.
 *
 * @author Ben Wingerter
 */
@ToString
public class SongSearch {
  private final @Getter @NonNull Song song;
  private final @Getter @NonNull String artistName;
  private final @Getter @NonNull String albumName;
  private final @Getter int albumId;
  private final @Getter @NonNull String genreName;
  private final @Getter int listenCount;

  /**
   * Create a song search result.
   *
   * @param song The song that was found.
   * @param artistName The name of the artist that the song is by.
   * @param albumName The name of the album that the song is on.
   * @param albumId The ID of the album that the song is on.
   * @param genreName The name of the genre of the song.
   * @param listenCount The number of times the song has been listened to by the user.
   */
  public SongSearch(
      @NonNull Song song,
      @NonNull String artistName,
      @NonNull String albumName,
      int albumId,
      @NonNull String genreName,
      int listenCount) {
    this.song = song;
    this.artistName = artistName;
    this.albumName = albumName;
    this.albumId = albumId;
    this.genreName = genreName;
    this.listenCount = listenCount;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SongSearch that = (SongSearch) o;
    return song.equals(that.song);
  }

  @Override
  public int hashCode() {
    return song.hashCode();
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
