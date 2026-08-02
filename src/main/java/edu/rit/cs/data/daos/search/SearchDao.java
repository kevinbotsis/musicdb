package edu.rit.cs.data.daos.search;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.SongSearch;
import edu.rit.cs.model.song.SongSearchType;
import java.util.List;
import lombok.NonNull;

/**
 * DAO for searching songs.
 *
 * @author Ben Wingerter
 */
public interface SearchDao {
  /**
   * Search for a song based on song title, artist name, album name, song length, or listencount.
   *
   * @param term The term that the user enters for searching
   * @param searchType The type of search that the user wants
   * @param ascending boolean value for whether wants the list in ascending or descending order
   * @return A list of songs that matches with the search term the user entered
   * @throws DatabaseErrorException If there is an error writing to the database
   */
  @NonNull
  List<SongSearch> searchSongs(
      @NonNull String term,
      @NonNull SongSearchType searchType,
      @NonNull String username,
      boolean ascending)
      throws DatabaseErrorException;
}
