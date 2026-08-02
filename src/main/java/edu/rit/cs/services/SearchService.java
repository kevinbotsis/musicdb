package edu.rit.cs.services;

import edu.rit.cs.data.daos.search.SearchDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.SongSearch;
import edu.rit.cs.model.song.SongSearchType;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import lombok.NonNull;

/**
 * Service layer for searching songs.
 *
 * @author Ben Wingerter
 */
public class SearchService extends AppService {
  private final @NonNull SearchDao searchDao;

  /**
   * Construct a SearchService with a SearchDao.
   *
   * @param searchDao The SearchDao to use.
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "False positive - interfaces cannot be copied")
  public SearchService(@NonNull SearchDao searchDao) {
    this.searchDao = searchDao;
  }

  /**
   * Search for a song based on song title, artist name, album name, song length, or listen count.
   *
   * @param term The term that the user enters for searching.
   * @param searchType The type of search that the user wants.
   * @param ascending Boolean value for whether wants the list in ascending or descending order.
   * @return A list of songs that matches with the search term the user entered.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  public @NonNull List<SongSearch> searchSongs(
      @NonNull String term,
      @NonNull SongSearchType searchType,
      @NonNull String username,
      boolean ascending)
      throws DatabaseErrorException {
    return searchDao.searchSongs(term, searchType, username, ascending);
  }
}
