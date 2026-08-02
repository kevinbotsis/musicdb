package edu.rit.cs.data.daos.listen;

import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * DAO for Listen(ing to songs).
 *
 * @author Selene Shen
 * @author Kevin Botsis
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugListenDao implements ListenDao {
  private static final @NonNull Logger LOGGER = Logger.getLogger(StarbugListenDao.class.getName());

  private final @NonNull Connection connection;
  private final @NonNull UserDao userDao;

  /**
   * Creates a new StarbugListenDao.
   *
   * @param connection The Starbug connection to use.
   * @param userDao The UserDao to use.
   */
  public StarbugListenDao(@NonNull Connection connection, @NonNull UserDao userDao) {
    this.connection = connection;
    this.userDao = userDao;
  }

  /**
   * Creates a new listendate entry.
   *
   * @param username The user that listened to the song.
   * @param songId The id of the song listened to.
   * @return true if successful, false otherwise.
   */
  public boolean listenSong(@NonNull String username, int songId) throws DatabaseErrorException {

    boolean exist = checkSong(songId);
    boolean ex = checkUser(username);

    if (!exist || !ex) {
      return false;
    }

    String query =
        """
        INSERT INTO "listendate" (username, songid, date)
        VALUES (?, ?, ?);
        """;

    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      stmt.setInt(2, songId);
      stmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
      stmt.executeUpdate();
      return true;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error creating listen: " + username + ", " + songId, e);
    }
  }

  /**
   * Creates new listendate entries based off all songs in a collection.
   *
   * @param username The user that listened to the song.
   * @param collection The name of the song collection associated with username.
   * @return true if successful, false otherwise.
   */
  public boolean listenCollection(@NonNull String username, @NonNull String collection)
      throws DatabaseErrorException {
    boolean exist = checkCollection(username, collection);
    boolean ex = checkUser(username);

    if (!exist || !ex) {
      return false;
    }

    Timestamp date = new Timestamp(System.currentTimeMillis());

    String query =
        """
        select songid
        from collectionadd
        where username = ? and collectionname = ?
        """;
    String inQuery =
        """
        INSERT INTO listendate (username, songid, date)
        VALUES (?, ?, ?);
        """;

    try (PreparedStatement stmt = this.connection.prepareStatement(query);
        PreparedStatement inStmt = this.connection.prepareStatement(inQuery)) {
      stmt.setString(1, username);
      stmt.setString(2, collection);
      ResultSet result = stmt.executeQuery();

      while (result.next()) {
        inStmt.setString(1, username);
        inStmt.setInt(2, result.getInt("songid"));
        inStmt.setTimestamp(3, date);
        inStmt.addBatch();
      }

      inStmt.executeBatch();
      return true;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error when creating Listen from collection:" + username + ", " + collection, e);
    }
  }

  /**
   * Returns a list of the users top ten artist sorted by number of listens.
   *
   * @param username The user whose top ten this is.
   * @return A list of the top ten artist names.
   * @throws DatabaseErrorException If there is a database error.
   */
  @Override
  public @NonNull List<String> getTopTenUserArtistPlays(@NonNull String username)
      throws DatabaseErrorException {
    String query =
        """
        select a.artistname, count(*) as playcount
        from listendate l
        join song s on l.songid = s.songid
        join artist a on s.artistid = a.artistid
        where l.username = ?
        group by a.artistid, a.artistname
        order by playcount desc, a.artistname asc
        limit 10;
        """;

    List<String> topArtists = new ArrayList<>();

    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      ResultSet rs = stmt.executeQuery();
      while (rs.next()) {
        String artistName = rs.getString("artistname");
        topArtists.add(artistName);
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error getting top ten most listened to artists for username: " + username, e);
    }
    return topArtists;
  }

  /**
   * Returns a list of the users top ten artist sorted by number of collection adds.
   *
   * @param username The user whose top ten this is.
   * @return A list of the top ten artist names.
   * @throws DatabaseErrorException If there is a database error.
   */
  @Override
  public @NonNull List<String> getTopTenUserArtistCollection(@NonNull String username)
      throws DatabaseErrorException {
    String query =
        """
        select a.artistname, count(*) as collectioncount
        from collectionadd c
        join song s on c.songid = s.songid
        join artist a on s.artistid = a.artistid
        where c.username = ?
        group by a.artistid, a.artistname
        order by collectioncount desc, a.artistname asc
        limit 10;
        """;

    List<String> topArtists = new ArrayList<>();

    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      ResultSet rs = stmt.executeQuery();
      while (rs.next()) {
        String artistName = rs.getString("artistname");
        topArtists.add(artistName);
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error getting top ten artists added to collections for username: " + username, e);
    }
    return topArtists;
  }

  /**
   * Returns a list of the users top ten artist sorted by number of listens and collection adds.
   *
   * @param username The user whose top ten this is.
   * @return A list of the top ten artist names.
   * @throws DatabaseErrorException If there is a database error.
   */
  @Override
  public @NonNull List<String> getTopTenUserArtistCombined(@NonNull String username)
      throws DatabaseErrorException {
    String query =
        """
        select artistname, sum(total) as totalcount
        from (
            select a.artistname, count(*) as total
            from listendate l
            join song s on l.songid = s.songid
            join artist a on s.artistid = a.artistid
            where l.username = ?
            group by a.artistid, a.artistname

            union all

            select a.artistname, count(*) as total
            from collectionadd c
            join song s on c.songid = s.songid
            join artist a on s.artistid = a.artistid
            where c.username = ?
            group by a.artistid, a.artistname
        ) combined
        group by artistname
        order by totalcount desc, artistname asc
        limit 10;
        """;

    List<String> topArtists = new ArrayList<>();

    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, username);
      stmt.setString(2, username);
      ResultSet rs = stmt.executeQuery();
      while (rs.next()) {
        String artistName = rs.getString("artistname");
        topArtists.add(artistName);
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error getting top ten combined artists for username: " + username, e);
    }

    return topArtists;
  }

  /**
   * Returns an integer representing a recommended song.
   *
   * @param username The user who is getting a recommended song.
   * @return An integer of the songID.
   * @throws DatabaseErrorException If there is a database error.
   */
  @Override
  public Integer getRecommendation(@NonNull String username) throws DatabaseErrorException {
    try {
      String artistQuery =
          """
              select s.artistid
              from listendate l
              join song s on l.songid = s.songid
              where l.username = ?
              group by s.artistid
              order by count(*) desc
              limit 1
          """;

      int artistId;
      try (PreparedStatement stmt = connection.prepareStatement(artistQuery)) {
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        artistId = rs.getInt("artistid");
      }
      String genreQuery =
          """
              select sg.genreid
              from listendate l
              join songgenre sg on l.songid = sg.songid
              where l.username = ?
              group by sg.genreid
              order by count(*) desc
              limit 1
          """;

      int genreId;
      try (PreparedStatement stmt = connection.prepareStatement(genreQuery)) {
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        genreId = rs.getInt("genreid");
      }

      String recQuery =
          """
              select s.songid
              from song s
              join songgenre sg on s.songid = sg.songid
              where s.artistid = ?
                and sg.genreid = ?
                and s.songid not in (
                    select songid from listendate where username = ?
                )
              order by random()
              limit 1
          """;

      try (PreparedStatement stmt = connection.prepareStatement(recQuery)) {
        stmt.setInt(1, artistId);
        stmt.setInt(2, genreId);
        stmt.setString(3, username);

        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;

        return rs.getInt("songid");
      }

    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error getting song recommendation for user: " + username, e);
    }
  }

  /**
   * Returns an integer representing a recommended song if there is no more artists returned.
   *
   * @param username The user who is getting a recommended song.
   * @return An integer of the songID.
   * @throws DatabaseErrorException If there is a database error.
   */
  @Override
  public Integer getNoArtistRecommendation(@NonNull String username) throws DatabaseErrorException {
    try {
      String genreQuery =
          """
              select sg.genreid
              from listendate l
              join songgenre sg on l.songid = sg.songid
              where l.username = ?
              group by sg.genreid
              order by count(*) desc
              limit 1
          """;
      int genreId;
      try (PreparedStatement stmt = connection.prepareStatement(genreQuery)) {
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        genreId = rs.getInt("genreid");
      }

      String recQuery =
          """
              select s.songid
              from song s
              join songgenre sg on s.songid = sg.songid
              where sg.genreid = ?
                and s.songid not in (
                    select songid from listendate where username = ?
                )
              order by random()
              limit 1
          """;

      try (PreparedStatement stmt = connection.prepareStatement(recQuery)) {
        stmt.setInt(1, genreId);
        stmt.setString(2, username);

        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;

        return rs.getInt("songid");
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error getting song recommendation for user: " + username, e);
    }
  }

  /**
   * Checks if a user exists based off username. Could have been replaced with User's getUser. It
   * was originally part of another function but I split it, thats why its a function.
   *
   * @param username The user that listened to the song.
   * @return true if exists, false otherwise.
   */
  private boolean checkUser(@NonNull String username) throws DatabaseErrorException {
    Optional<User> user = this.userDao.getUser(username);
    return user.isPresent();
  }

  /**
   * Checks if a song exists based off id.
   *
   * @param songId The id of the song.
   * @return true if exists, false otherwise.
   */
  private boolean checkSong(int songId) throws DatabaseErrorException {
    String query =
        """
        select songtitle
        from "song"
        where songid = ?;
        """;

    try (PreparedStatement stmt = this.connection.prepareStatement(query); ) {
      stmt.setInt(1, songId);
      ResultSet result = stmt.executeQuery();
      return result.next();
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error while checking if songid exists: " + songId, e);
    }
  }

  /**
   * Checks if a song collection exists.
   *
   * @param username The user that listened to the song.
   * @param collection the name of the song collection.
   * @return true if exists, false otherwise.
   */
  private boolean checkCollection(@NonNull String username, @NonNull String collection)
      throws DatabaseErrorException {
    String query =
        """
        select collectionname
        from "songcollection"
        where username = ? and collectionname = ?;
        """;

    try (PreparedStatement stmt = this.connection.prepareStatement(query); ) {
      stmt.setString(1, username);
      stmt.setString(2, collection);
      ResultSet result = stmt.executeQuery();
      return result.next();
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error while checking if user and songid exists: " + username + ", " + collection, e);
    }
  }
}
