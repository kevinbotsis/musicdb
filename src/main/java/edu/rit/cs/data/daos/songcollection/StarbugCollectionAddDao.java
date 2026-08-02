package edu.rit.cs.data.daos.songcollection;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.album.Album;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.songcollection.SongCollection;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * DAO implementation for adding, retrieving, and deleting songs and song collections from the
 * Starbug music collection database.
 *
 * @author Kevin Botsis
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugCollectionAddDao implements CollectionAddDao {
  private static final @NonNull Logger LOGGER =
      Logger.getLogger(StarbugCollectionAddDao.class.getName());

  private final @NonNull Connection connection;
  private final @NonNull SongCollectionDao songCollectionDao;

  /**
   * Creates a new StarbugCollectionAddDao with the provided database connection.
   *
   * @param connection The database connection to use.
   * @param songCollectionDao The SongCollectionDao to use.
   */
  public StarbugCollectionAddDao(
      @NonNull Connection connection, @NonNull SongCollectionDao songCollectionDao) {
    this.connection = connection;
    this.songCollectionDao = songCollectionDao;
  }

  @Override
  public @NonNull List<Song> getPlaylist(@NonNull SongCollection songCollection)
      throws DatabaseErrorException {
    String query =
        """
        select s.songid, s.songtitle, s.songreleasedate, s.length
        from collectionadd ca
        join song s on ca.songid = s.songid
        where ca.username = ? AND ca.collectionname = ?;
        """;
    List<Song> playlist = new ArrayList<>();
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, songCollection.getUsername());
      stmt.setString(2, songCollection.getName());
      ResultSet result = stmt.executeQuery();
      while (result.next()) {
        playlist.add(
            new Song(
                result.getInt("songid"),
                result.getString("songtitle"),
                result.getTimestamp("songreleasedate"),
                result.getInt("length")));
      }
      return playlist;

    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error getting playtime for songcollection: " + songCollection.getName(), e);
    }
  }

  @Override
  public int getSongCollectionLength(@NonNull SongCollection songCollection)
      throws DatabaseErrorException {
    String query =
        """
        select count(*) as songcount
        from collectionadd
        where username = ? AND collectionname = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, songCollection.getUsername());
      stmt.setString(2, songCollection.getName());
      ResultSet result = stmt.executeQuery();

      int length = -1;
      if (result.next()) {
        length = result.getInt("songcount");
      }

      return length;

    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error getting playtime for songcollection: " + songCollection.getName(), e);
    }
  }

  @Override
  public int getTotalPlayTime(@NonNull SongCollection songCollection)
      throws DatabaseErrorException {
    String query =
        """
        select coalesce(sum(s.length), 0) as total
        from collectionadd ca
        join song s on ca.songid = s.songid
        where ca.username = ? AND ca.collectionname = ?;
        """;
    int totalTimeSeconds = 0;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, songCollection.getUsername());
      stmt.setString(2, songCollection.getName());
      ResultSet result = stmt.executeQuery();

      if (result.next()) {
        totalTimeSeconds += result.getInt("total");
      }

      int totalTimeMinutes = totalTimeSeconds / 60;
      return totalTimeMinutes;

    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error getting playtime for songcollection: " + songCollection.getName(), e);
    }
  }

  @Override
  public boolean addSong(@NonNull SongCollection songCollection, @NonNull Song song)
      throws DatabaseErrorException {
    if (!(this.songCollectionDao
        .getSongCollection(songCollection.getUsername(), songCollection.getName())
        .isPresent())) {
      return false;
    } else if (getPlaylistSong(songCollection, song.getSongId()).isPresent()) {
      return false;
    } else {
      String query = "insert into collectionadd values (?, ?, ?)";
      try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
        stmt.setString(1, songCollection.getUsername());
        stmt.setString(2, songCollection.getName());
        stmt.setInt(3, song.getSongId());
        stmt.executeUpdate();
      } catch (SQLException e) {
        LOGGER.severe(e.getLocalizedMessage());
        throw new DatabaseErrorException(
            "Error creating Song Collection: " + songCollection.getName(), e);
      }
      return true;
    }
  }

  @Override
  public boolean deleteSong(@NonNull SongCollection songCollection, @NonNull Song song)
      throws DatabaseErrorException {
    if (!(this.songCollectionDao
        .getSongCollection(songCollection.getUsername(), songCollection.getName())
        .isPresent())) {
      return false;
    } else if (!(getPlaylistSong(songCollection, song.getSongId()).isPresent())) {
      return false;
    } else {
      String query =
          """
          delete from collectionadd
          where username = ? AND collectionname = ? AND songid = ?;
          """;
      try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
        stmt.setString(1, songCollection.getUsername());
        stmt.setString(2, songCollection.getName());
        stmt.setInt(3, song.getSongId());

        return stmt.executeUpdate() > 0;

      } catch (SQLException e) {
        LOGGER.severe(e.getLocalizedMessage());
        throw new DatabaseErrorException(
            "Error deleting Song Collection: " + songCollection.getName(), e);
      }
    }
  }

  @Override
  public boolean addAlbum(@NonNull SongCollection songCollection, @NonNull Album album)
      throws DatabaseErrorException {
    if (!(this.songCollectionDao
        .getSongCollection(songCollection.getUsername(), songCollection.getName())
        .isPresent())) {
      return false;
    } else {
      String selectQuery = "select songid from albumsong where albumid=?";
      String insertQuery = "insert into collectionadd values (?, ?, ?)";
      boolean addedOne = false;

      try (PreparedStatement stmt = this.connection.prepareStatement(selectQuery);
          PreparedStatement insert = this.connection.prepareStatement(insertQuery)) {
        stmt.setInt(1, album.getAlbumId());
        ResultSet result = stmt.executeQuery();

        while (result.next()) {
          int songId = result.getInt("songid");
          if (getPlaylistSong(songCollection, songId).isPresent()) {
            continue;
          }
          insert.setString(1, songCollection.getUsername());
          insert.setString(2, songCollection.getName());
          insert.setInt(3, songId);

          insert.addBatch();
          addedOne = true;
        }

        insert.executeBatch();
      } catch (SQLException e) {
        LOGGER.severe(e.getLocalizedMessage());
        throw new DatabaseErrorException(
            "Error adding Album to Collection " + songCollection.getName(), e);
      }
      return addedOne;
    }
  }

  @Override
  public boolean deleteAlbum(@NonNull SongCollection songCollection, @NonNull Album album)
      throws DatabaseErrorException {
    if (!(this.songCollectionDao
        .getSongCollection(songCollection.getUsername(), songCollection.getName())
        .isPresent())) {
      return false;
    } else {
      String deleteQuery =
          """
          delete from collectionadd
          where username = ? AND collectionname = ?
          AND songid in (select songid from albumsong where albumid = ?)
          """;
      try (PreparedStatement stmt = this.connection.prepareStatement(deleteQuery)) {
        stmt.setString(1, songCollection.getUsername());
        stmt.setString(2, songCollection.getName());
        stmt.setInt(3, album.getAlbumId());
        stmt.executeUpdate();
      } catch (SQLException e) {
        LOGGER.severe(e.getLocalizedMessage());
        throw new DatabaseErrorException(
            "Error deleting Album from Collection " + songCollection.getName(), e);
      }
      return true;
    }
  }

  @Override
  public boolean deleteSongCollection(@NonNull SongCollection songCollection)
      throws DatabaseErrorException {
    if (this.songCollectionDao
        .getSongCollection(songCollection.getUsername(), songCollection.getName())
        .isEmpty()) {
      return false;
    }

    String query =
        """
        delete from collectionadd
        where username = ? AND collectionname = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, songCollection.getUsername());
      stmt.setString(2, songCollection.getName());
      return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error deleting song collection: " + songCollection.getName(), e);
    }
  }

  /**
   * Retrieves a song from a song collection.
   *
   * <p>This method is protected for testing purposes, but should be treated as private.
   *
   * @param songCollection The song collection.
   * @param songId The ID of the song.
   * @return The song if found, otherwise empty.
   * @throws DatabaseErrorException If there is a database error.
   */
  protected @NonNull Optional<Song> getPlaylistSong(
      @NonNull SongCollection songCollection, int songId) throws DatabaseErrorException {
    String query =
        """
        select s.songid, s.songtitle, s.songreleasedate, s.length
        from collectionadd ca
        join song s on ca.songid = s.songid
        where ca.username = ? AND ca.collectionname = ? AND s.songid = ?;
        """;
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, songCollection.getUsername());
      stmt.setString(2, songCollection.getName());
      stmt.setInt(3, songId);
      ResultSet result = stmt.executeQuery();

      if (result.next()) {
        return Optional.of(
            new Song(
                result.getInt("songid"),
                result.getString("songtitle"),
                result.getTimestamp("songreleasedate"),
                result.getInt("length")));
      } else {
        return Optional.empty();
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error checking songcollection for: " + songId, e);
    }
  }
}
