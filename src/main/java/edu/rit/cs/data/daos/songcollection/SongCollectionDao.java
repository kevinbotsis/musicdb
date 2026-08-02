package edu.rit.cs.data.daos.songcollection;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.songcollection.SongCollection;
import java.util.List;
import java.util.Optional;
import lombok.NonNull;

/**
 * DAO for song collections.
 *
 * @author Kevin Botsis
 */
public interface SongCollectionDao {

  /**
   * Retrieve the names of all song collections owned by a user.
   *
   * @param username The username of the owner.
   * @return An array of song collection names, or an empty array if none exist.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  @NonNull
  List<String> getSongCollectionNames(@NonNull String username) throws DatabaseErrorException;

  /**
   * Get the song collection with the given username and name.
   *
   * @param username The username of the user connected to the song collection.
   * @param name The name of the song collection.
   * @return The song collection with the given username and name, or empty if it does not exist.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  @NonNull
  Optional<SongCollection> getSongCollection(@NonNull String username, @NonNull String name)
      throws DatabaseErrorException;

  /**
   * Get the song collection with the given username and name.
   *
   * @param username The username of the user connected to the song collection.
   * @return The number of song collections the given username has, or 0 if there are no song
   *     collections by the user.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  @NonNull
  Integer getNumberSongCollection(@NonNull String username) throws DatabaseErrorException;

  /**
   * Create a new song collection.
   *
   * @param songCollection The song collection to create.
   * @return True if the song collection was created, false if it already exists.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  boolean createSongCollection(@NonNull SongCollection songCollection)
      throws DatabaseErrorException;

  /**
   * Update an existing song collection.
   *
   * @param songCollection The song collection containing updated information.
   * @param name The current name of the song collection.
   * @return True if the song collection was updated, false if it does not exist or the update could
   *     not be performed.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  boolean updateSongCollectionName(@NonNull SongCollection songCollection, @NonNull String name)
      throws DatabaseErrorException;

  /**
   * Delete a song collection.
   *
   * @param username The username of the owner.
   * @param name The name of the song collection.
   * @return True if the song collection was deleted, false if it does not exist.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  boolean deleteSongCollection(@NonNull String username, @NonNull String name)
      throws DatabaseErrorException;
}
