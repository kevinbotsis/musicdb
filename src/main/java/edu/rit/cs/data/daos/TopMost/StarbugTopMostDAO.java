package edu.rit.cs.data.daos.TopMost;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.genre.Genre;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.user.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import lombok.NonNull;

public class StarbugTopMostDAO implements TopMostDAO {

  private static final @NonNull Logger LOGGER = Logger.getLogger(StarbugTopMostDAO.class.getName());

  private final @NonNull Connection connection;
  private final @NonNull TopMostDAO topMostDAO;

  public StarbugTopMostDAO(@NonNull Connection connection, @NonNull TopMostDAO topMostDAO) {
    this.connection = connection;
    this.topMostDAO = topMostDAO;
  }

  @Override
  public @NonNull List<Genre> getTopGenres(@NonNull Timestamp month) throws DatabaseErrorException {
    String query =
        """
        select
        G.genrename
        G.genreid
        COUNT(*) AS playCount
        FROM listendate ld
        JOIN SongGenre sg ON ld.songid=sg.songid
        JOIN Genre G ON sg.genreid=G.genreid
        WHERE STRFTIME('%Y-%m', ld.date)=STRFTIME('%Y-%m', ?)
        GROUP BY G.genreid, G.name
        ORDER BY playCount DESC
        Limit 5
        """;
    List<Genre> genres = new ArrayList<>();
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setTimestamp(1, month);
      ResultSet result = stmt.executeQuery();
      if (result.next()) {
        String genreName = result.getString("genrename");
        int genreid = result.getInt("genreid");
        Genre genre = new Genre(genreid, genreName);
        genres.add(genre);
      }
      return genres;

    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error getting genre for month: " + month, e);
    }
  }

  @Override
  public @NonNull List<Song> getTopSongsDays(@NonNull Timestamp latestday)
      throws DatabaseErrorException {
    String query =
        """
        select
        s.songtitle
        s.songid
        s.songreleasedate
        s.length
        COUNT(*) as playCount
        FROM listendate ld
        JOIN Song s ON ld.songid=s.songid
        WHERE STRFTIME('%Y-%m-%d', ld.date) > STRTIME(%Y-%m-%d, ?)
        ORDER BY s.songtitle DESC
        LIMIT 50
        """;
    List<Song> songs = new ArrayList<>();
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setTimestamp(1, latestday);
      ResultSet result = stmt.executeQuery();
      if (result.next()) {
        String songtitle = result.getString("songtitle");
        int songid = result.getInt("songid");
        Timestamp releasedate = result.getTimestamp("songreleasedate");
        int length = result.getInt("length");
        Song song = new Song(songid, songtitle, releasedate, length);
        songs.add(song);
      }
      return songs;
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error getting top 50 based on latest day: " + latestday, e);
    }
  }

  @Override
  public @NonNull List<Song> getTopSongsUsers(
      @NonNull List<User> following, @NonNull String currentusername)
      throws DatabaseErrorException {
    String query =
        """
        select
        s.songid
        s.songtitle
        s.songreleasedate
        s.length
        COUNT(l.songid) AS playcount
        FROM follow f
        JOIN listendate l ON f.userFollowed=l.username
        JOIN song s ON l.songid=s.songid
        WHERE f.userfollowing=?
        GROUP BY s.songtitle, s.songid
        ORDER BY playcount DESC
        LIMIT 50
        """;
    List<Song> songs = new ArrayList<>();
    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      stmt.setString(1, currentusername);
      ResultSet result = stmt.executeQuery();
      if (result.next()) {
        Song song =
            new Song(
                result.getInt("songid"),
                result.getString("songtitle"),
                result.getTimestamp("songreleasedate"),
                result.getInt("length"));
        songs.add(song);
      }
      return songs;

    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException(
          "Error getting top 50 based on users you follow: " + following, e);
    }
  }
}
