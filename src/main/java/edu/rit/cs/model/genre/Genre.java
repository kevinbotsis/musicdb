package edu.rit.cs.model.genre;

import java.util.Objects;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * A genre.
 *
 * @author Ben Wingerter
 */
@ToString
public class Genre {
  private final @Getter int genreId;
  private final @Getter @NonNull String genreName;

  /**
   * Create a new genre.
   *
   * @param genreId The ID of the genre.
   * @param genreName The name of the genre.
   */
  public Genre(int genreId, @NonNull String genreName) {
    this.genreId = genreId;
    this.genreName = genreName;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Genre genre = (Genre) o;
    return genreId == genre.genreId;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(genreId);
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
