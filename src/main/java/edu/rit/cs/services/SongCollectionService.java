package edu.rit.cs.services;

import edu.rit.cs.data.daos.songcollection.CollectionAddDao;
import edu.rit.cs.data.daos.songcollection.SongCollectionDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.album.Album;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.songcollection.SongCollection;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Optional;
import lombok.NonNull;

/**
 * Service layer for managing song collections and their associated songs.
 *
 * <p>Provides higher-level operations that coordinate between DAOs.
 *
 * @author Kevin Botsis
 */
public class SongCollectionService extends AppService {
  private final @NonNull SongCollectionDao songCollectionDao;
  private final @NonNull CollectionAddDao collectionAddDao;

  /**
   * Creates a new SongCollectionService.
   *
   * @param songCollectionDao DAO for song collection operations.
   * @param collectionAddDao DAO for managing songs within collections.
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "False positive - interfaces cannot be copied")
  public SongCollectionService(
      @NonNull SongCollectionDao songCollectionDao, @NonNull CollectionAddDao collectionAddDao) {

    this.songCollectionDao = songCollectionDao;
    this.collectionAddDao = collectionAddDao;
  }

  /**
   * Create a new song collection for a user.
   *
   * @param username The username of the owner.
   * @param name The name of the song collection.
   * @return True if the collection was created, false if it already exists.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  public boolean createSongCollection(@NonNull String username, @NonNull String name)
      throws DatabaseErrorException {

    SongCollection songCollection = new SongCollection(username, name);
    return songCollectionDao.createSongCollection(songCollection);
  }

  /**
   * Retrieve a song collection by username and name.
   *
   * @param username The username of the owner.
   * @param name The name of the song collection.
   * @return An Optional containing the song collection if found, otherwise empty.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  public @NonNull Optional<SongCollection> getSongCollection(
      @NonNull String username, @NonNull String name) throws DatabaseErrorException {

    return songCollectionDao.getSongCollection(username, name);
  }

  /**
   * Update the name of a song collection across all relevant tables.
   *
   * @param songCollection The song collection to update.
   * @param name The new name for the collection.
   * @return True if the update was successful in all relevant tables, false otherwise.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  public boolean updateSongCollectionName(
      @NonNull SongCollection songCollection, @NonNull String name) throws DatabaseErrorException {
    return songCollectionDao.updateSongCollectionName(songCollection, name);
  }

  /**
   * Delete a song collection and all associated songs.
   *
   * @param songCollection The song collection to delete.
   * @return True if the collection was deleted successfully, false otherwise.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  public boolean deleteSongCollection(@NonNull SongCollection songCollection)
      throws DatabaseErrorException {
    return songCollectionDao.deleteSongCollection(
        songCollection.getUsername(), songCollection.getName());
  }

  /**
   * Retrieve all songs in a song collection.
   *
   * @param songCollection The song collection.
   * @return An array of songs in the collection.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  public @NonNull List<Song> getPlaylist(@NonNull SongCollection songCollection)
      throws DatabaseErrorException {

    return collectionAddDao.getPlaylist(songCollection);
  }

  /**
   * Get the number of songs in a collection.
   *
   * @param songCollection The song collection.
   * @return The number of songs in the collection.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  public int getSongCollectionLength(@NonNull SongCollection songCollection)
      throws DatabaseErrorException {

    return collectionAddDao.getSongCollectionLength(songCollection);
  }

  /**
   * Get the total playtime of all songs in a collection.
   *
   * @param songCollection The song collection.
   * @return The total playtime in minutes.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  public int getTotalPlayTime(@NonNull SongCollection songCollection)
      throws DatabaseErrorException {

    return collectionAddDao.getTotalPlayTime(songCollection);
  }

  /**
   * Add a song to a collection.
   *
   * @param songCollection The song collection.
   * @param song The song to add.
   * @return True if the song was added successfully, false otherwise.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  public boolean addSong(@NonNull SongCollection songCollection, @NonNull Song song)
      throws DatabaseErrorException {

    return collectionAddDao.addSong(songCollection, song);
  }

  /**
   * Remove a song from a collection.
   *
   * @param songCollection The song collection.
   * @param song The song to remove.
   * @return True if the song was removed successfully, false otherwise.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  public boolean deleteSong(@NonNull SongCollection songCollection, @NonNull Song song)
      throws DatabaseErrorException {

    return collectionAddDao.deleteSong(songCollection, song);
  }

  /**
   * Adds an album to a song collection.
   *
   * @param songCollection The song collection that wants to add an album.
   * @param album The album being added.
   * @return True if it was added, false otherwise.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  public boolean addAlbum(@NonNull SongCollection songCollection, @NonNull Album album)
      throws DatabaseErrorException {
    return collectionAddDao.addAlbum(songCollection, album);
  }

  /**
   * Deletes an album from a song collection.
   *
   * @param songCollection The song collection that wants to delete an album.
   * @param album The album being deleted.
   * @return True if it was deleted, false otherwise.
   * @throws DatabaseErrorException If there is an error writing to the database.
   */
  public boolean deleteAlbum(@NonNull SongCollection songCollection, @NonNull Album album)
      throws DatabaseErrorException {
    return collectionAddDao.deleteAlbum(songCollection, album);
  }

  /**
   * Retrieve all song collection names for a user.
   *
   * @param username The username of the user.
   * @return A list of song collection names.
   * @throws DatabaseErrorException If there is an error reading from the database.
   */
  public @NonNull List<String> getSongCollectionNames(@NonNull String username)
      throws DatabaseErrorException {
    return songCollectionDao.getSongCollectionNames(username);
  }

  /**
   * Creates a new song collection if it does not already exist.
   *
   * @param songCollection The SongCollection to create.
   * @return True if the collection was created, false if it already exists.
   * @throws DatabaseErrorException If a database error occurs.
   */
  public @NonNull Integer getNumberSongCollection(@NonNull String username)
      throws DatabaseErrorException {
    return songCollectionDao.getNumberSongCollection(username);
  }
}
