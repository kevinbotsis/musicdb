package edu.rit.cs.services;

import edu.rit.cs.data.daos.listen.ListenDao;
import edu.rit.cs.data.daos.rating.RatingDao;
import edu.rit.cs.data.daos.song.SongDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.Song;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Optional;
import lombok.NonNull;

/**
 * Service layer for song-related operations including listening and rating.
 *
 * @author Jack Kraemer
 * @author Kevin Botsis
 */
public class SongService extends AppService {
  private final @NonNull SongDao songDao;
  private final @NonNull ListenDao listenDao;
  private final @NonNull RatingDao ratingDao;

  /**
   * Creates a new SongService.
   *
   * @param songDao The DAO for song operations.
   * @param listenDao The DAO for listen operations.
   * @param ratingDao The DAO for rating operations.
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "False positive - interfaces cannot be copied")
  public SongService(
      @NonNull SongDao songDao, @NonNull ListenDao listenDao, @NonNull RatingDao ratingDao) {
    this.songDao = songDao;
    this.listenDao = listenDao;
    this.ratingDao = ratingDao;
  }

  /**
   * Get a song by its ID.
   *
   * @param songId The ID of the song.
   * @return The song if found, otherwise empty.
   * @throws DatabaseErrorException If there is a database error.
   */
  public @NonNull Optional<Song> getSong(int songId) throws DatabaseErrorException {
    return songDao.getSong(songId);
  }

  /**
   * Rate a song.
   *
   * @param username The username of the user rating the song.
   * @param songId The ID of the song.
   * @param starRating The star rating (1-5).
   * @throws DatabaseErrorException If there is a database error.
   */
  public void rateSong(@NonNull String username, int songId, int starRating)
      throws DatabaseErrorException {
    ratingDao.rateSong(username, songId, starRating);
  }

  /**
   * Listen to a song.
   *
   * @param username The username of the user listening.
   * @param songId The ID of the song.
   * @return True if the listen was recorded successfully, false otherwise.
   * @throws DatabaseErrorException If there is a database error.
   */
  public boolean listenSong(@NonNull String username, int songId) throws DatabaseErrorException {
    return listenDao.listenSong(username, songId);
  }

  /**
   * Listen to an entire collection of songs.
   *
   * @param username The username of the user listening.
   * @param collection The name of the song collection.
   * @return True if the listen was recorded successfully, false otherwise
   * @throws DatabaseErrorException If there is a database error.
   */
  public boolean listenCollection(@NonNull String username, @NonNull String collection)
      throws DatabaseErrorException {
    return listenDao.listenCollection(username, collection);
  }

  /**
   * Listen to an entire collection of songs.
   *
   * @param username The username of the user whose top ten this is.
   * @param sort An enum to decide which way the user would like to sort their top ten
   * @return A list of the users top ten based on how they want it sorted.
   * @throws DatabaseErrorException If there is a database error.
   */
  public @NonNull List<String> userTopTenArtists(@NonNull String username, @NonNull TopTen sort)
      throws DatabaseErrorException {
    switch (sort) {
      case PLAYS:
        return listenDao.getTopTenUserArtistPlays(username);
      case COLLECTION:
        return listenDao.getTopTenUserArtistCollection(username);
      case COMBO:
        return listenDao.getTopTenUserArtistCombined(username);
      default:
        throw new DatabaseErrorException("Error getting top ten artists for username: " + username);
    }
  }

  /**
   * Returns a recommended song for a user.
   *
   * @param username The user who is getting a recommended song.
   * @return An integer of the songID.
   * @throws DatabaseErrorException If there is a database error.
   */
  public Optional<Song> recommendSong(@NonNull String username) throws DatabaseErrorException {
    Integer newSongID = listenDao.getRecommendation(username);
    if (newSongID != null) {
      return songDao.getSong(newSongID);
    } else {
      newSongID = listenDao.getNoArtistRecommendation(username);
      if (newSongID != null) {
        return songDao.getSong(newSongID);
      }
      return Optional.empty();
    }
  }
}
