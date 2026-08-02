package edu.rit.cs.model.artist;

import java.util.Objects;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * An artist.
 *
 * @author Ben Wingerter
 */
@ToString
public class Artist {
  private final @Getter int artistId;
  private final @Getter @NonNull String artistName;

  /**
   * Make a new artist.
   *
   * @param artistId The ID of the artist.
   * @param artistName The name of the artist.
   */
  public Artist(int artistId, @NonNull String artistName) {
    this.artistId = artistId;
    this.artistName = artistName;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Artist artist = (Artist) o;
    return artistId == artist.artistId;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(artistId);
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
