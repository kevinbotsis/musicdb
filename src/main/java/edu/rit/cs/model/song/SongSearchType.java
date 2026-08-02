package edu.rit.cs.model.song;

import edu.rit.cs.util.EnumUtils;

/**
 * Enumeration of song search types.
 *
 * @author Gavin Borne
 */
public enum SongSearchType {
  SONG_NAME,
  ALBUM_NAME,
  ARTIST_NAME,
  GENRE_NAME,
  RELEASE_YEAR;

  @Override
  public String toString() {
    return EnumUtils.toTitleCase(this);
  }
}
