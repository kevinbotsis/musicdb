package edu.rit.cs.model.album;

import java.sql.Timestamp;
import java.util.Objects;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * An album.
 *
 * @author Ben Wingerter
 */
@ToString
public class Album {
  private final @Getter int albumId;
  private final @Getter @NonNull String albumName;
  private final @NonNull Timestamp albumReleaseDate;

  /**
   * Create an album.
   *
   * @param albumId The ID of the album.
   * @param albumName The name of the album.
   * @param albumReleaseDate The release date of the album.
   */
  public Album(int albumId, @NonNull String albumName, @NonNull Timestamp albumReleaseDate) {
    this.albumId = albumId;
    this.albumName = albumName;
    this.albumReleaseDate = new Timestamp(albumReleaseDate.getTime());
  }

  /**
   * Returns a copy of the album's release date.
   *
   * @return The release date of the album.
   */
  public @NonNull Timestamp getAlbumReleaseDate() {
    return new Timestamp(albumReleaseDate.getTime());
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Album album = (Album) o;
    return albumId == album.albumId;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(albumId);
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
