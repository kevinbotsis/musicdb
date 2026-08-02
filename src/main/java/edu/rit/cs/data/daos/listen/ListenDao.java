package edu.rit.cs.data.daos.listen;

import edu.rit.cs.errors.DatabaseErrorException;
import java.util.List;
import lombok.NonNull;

/**
 * DAO for Listen(ing to songs).
 *
 * @author Selene Shen
 * @author Kevin Botsis
 */
public interface ListenDao {
  /**
   * Creates a new listendate entry.
   *
   * @param username The user that listened to the song
   * @param songId The id of the song listened to
   * @return true if successful, false otherwise
   */
  boolean listenSong(@NonNull String username, int songId) throws DatabaseErrorException;

  /**
   * Creates new listendate entries based off all songs in a collection.
   *
   * @param username The user that listened to the song
   * @param collection The name of the song collection associated with username
   * @return true if successful, false otherwise
   */
  boolean listenCollection(@NonNull String username, @NonNull String collection)
      throws DatabaseErrorException;

  /**
   * Returns a list of the users top ten artist sorted by number of listens.
   *
   * @param username The user whose top ten this is.
   * @return A list of the top ten artist names.
   * @throws DatabaseErrorException If there is a database error.
   */
  public @NonNull List<String> getTopTenUserArtistPlays(@NonNull String username)
      throws DatabaseErrorException;

  /**
   * Returns a list of the users top ten artist sorted by number of collection adds.
   *
   * @param username The user whose top ten this is.
   * @return A list of the top ten artist names.
   * @throws DatabaseErrorException If there is a database error.
   */
  public @NonNull List<String> getTopTenUserArtistCollection(@NonNull String username)
      throws DatabaseErrorException;

  /**
   * Returns a list of the users top ten artist sorted by number of listens and collection adds.
   *
   * @param username The user whose top ten this is.
   * @return A list of the top ten artist names.
   * @throws DatabaseErrorException If there is a database error.
   */
  public @NonNull List<String> getTopTenUserArtistCombined(@NonNull String username)
      throws DatabaseErrorException;

  /**
   * Returns an integer representing a recommended song.
   *
   * @param username The user who is getting a recommended song.
   * @return An integer of the songID.
   * @throws DatabaseErrorException If there is a database error.
   */
  public Integer getRecommendation(@NonNull String username) throws DatabaseErrorException;

  /**
   * Returns an integer representing a recommended song if there is no more artists returned.
   *
   * @param username The user who is getting a recommended song.
   * @return An integer of the songID.
   * @throws DatabaseErrorException If there is a database error.
   */
  public Integer getNoArtistRecommendation(@NonNull String username) throws DatabaseErrorException;
}
