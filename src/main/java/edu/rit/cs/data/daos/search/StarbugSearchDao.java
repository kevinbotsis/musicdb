package edu.rit.cs.data.daos.search;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.song.SongSearch;
import edu.rit.cs.model.song.SongSearchType;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * A Search DAO using Starbug to access the database.
 *
 * @author Ben Wingerter
 * @author Gavin Borne
 */
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification =
        "Connection is an interface and cannot be defensively copied; "
            + "sharing the connection with the DAOs is intentional design.")
public final class StarbugSearchDao implements SearchDao {
  private static final @NonNull Logger LOGGER = Logger.getLogger(StarbugSearchDao.class.getName());

  private final @NonNull Connection connection;

  /**
   * Creates a new StarbugSearchDao.
   *
   * @param connection The Starbug connection to use
   */
  public StarbugSearchDao(@NonNull Connection connection) {
    this.connection = connection;
  }

  @Override
  public @NonNull List<SongSearch> searchSongs(
      @NonNull String term,
      @NonNull SongSearchType searchType,
      @NonNull String username,
      boolean ascending)
      throws DatabaseErrorException {
    List<SongSearch> songs = new ArrayList<>();

    String direction = ascending ? "ASC" : "DESC";
    String search = "%" + term + "%";

    String query;

    switch (searchType) {
      case SONG_NAME ->
          query =
              """
              SELECT
                s.songid,
                s.songtitle,
                s.songreleasedate,
                s.length,
                COALESCE(artist_info.artistname, 'Unknown Artist') AS artistname,
                album_info.albumid AS albumid,
                COALESCE(album_info.albumname, 'Unknown Album') AS albumname,
                COALESCE(genre_info.genrename, 'Unknown Genre') AS genrename,
                COALESCE(listen_info.listencount, 0) AS listencount
              FROM song s
              LEFT JOIN (
                SELECT ms.songid, MIN(ar.artistname) AS artistname
                FROM makesong ms
                JOIN artist ar ON ms.artistid = ar.artistid
                GROUP BY ms.songid
              ) artist_info ON artist_info.songid = s.songid
              LEFT JOIN (
                SELECT DISTINCT ON (als.songid)
                  als.songid,
                  al.albumid,
                  al.albumname
                FROM albumsong als
                JOIN album al ON als.albumid = al.albumid
                ORDER BY als.songid, al.albumname, al.albumid
              ) album_info ON album_info.songid = s.songid
              LEFT JOIN (
                SELECT sg.songid, MIN(g.genrename) AS genrename
                FROM songgenre sg
                JOIN genre g ON sg.genreid = g.genreid
                GROUP BY sg.songid
              ) genre_info ON genre_info.songid = s.songid
              LEFT JOIN (
                SELECT ld.songid, COUNT(*) AS listencount
                FROM listendate ld
                WHERE ld.username = ?
                GROUP BY ld.songid
              ) listen_info ON listen_info.songid = s.songid
              WHERE s.songtitle ILIKE ?
              ORDER BY s.songtitle %s, artistname %s
              LIMIT 25
              """
                  .formatted(direction, direction);

      case ARTIST_NAME ->
          query =
              """
SELECT
  s.songid,
  s.songtitle,
  s.songreleasedate,
  s.length,
  COALESCE(matched_artist_info.artistname, artist_info.artistname, 'Unknown Artist') AS artistname,
  album_info.albumid AS albumid,
  COALESCE(album_info.albumname, 'Unknown Album') AS albumname,
  COALESCE(genre_info.genrename, 'Unknown Genre') AS genrename,
  COALESCE(listen_info.listencount, 0) AS listencount
FROM song s
JOIN (
  SELECT ms.songid, MIN(ar.artistname) AS artistname
  FROM makesong ms
  JOIN artist ar ON ms.artistid = ar.artistid
  WHERE ar.artistname ILIKE ?
  GROUP BY ms.songid
) matched_artist_info ON matched_artist_info.songid = s.songid
LEFT JOIN (
  SELECT ms.songid, MIN(ar.artistname) AS artistname
  FROM makesong ms
  JOIN artist ar ON ms.artistid = ar.artistid
  GROUP BY ms.songid
) artist_info ON artist_info.songid = s.songid
LEFT JOIN (
  SELECT DISTINCT ON (als.songid)
    als.songid,
    al.albumid,
    al.albumname
  FROM albumsong als
  JOIN album al ON als.albumid = al.albumid
  ORDER BY als.songid, al.albumname, al.albumid
) album_info ON album_info.songid = s.songid
LEFT JOIN (
  SELECT sg.songid, MIN(g.genrename) AS genrename
  FROM songgenre sg
  JOIN genre g ON sg.genreid = g.genreid
  GROUP BY sg.songid
) genre_info ON genre_info.songid = s.songid
LEFT JOIN (
  SELECT ld.songid, COUNT(*) AS listencount
  FROM listendate ld
  WHERE ld.username = ?
  GROUP BY ld.songid
) listen_info ON listen_info.songid = s.songid
ORDER BY artistname %s, s.songtitle %s
LIMIT 25
"""
                  .formatted(direction, direction);

      case ALBUM_NAME ->
          query =
              """
SELECT
  s.songid,
  s.songtitle,
  s.songreleasedate,
  s.length,
  COALESCE(artist_info.artistname, 'Unknown Artist') AS artistname,
  COALESCE(matched_album_info.albumid, album_info.albumid) AS albumid,
  COALESCE(matched_album_info.albumname, album_info.albumname, 'Unknown Album') AS albumname,
  COALESCE(genre_info.genrename, 'Unknown Genre') AS genrename,
  COALESCE(listen_info.listencount, 0) AS listencount
FROM song s
JOIN (
  SELECT DISTINCT ON (als.songid)
    als.songid,
    al.albumid,
    al.albumname
  FROM albumsong als
  JOIN album al ON als.albumid = al.albumid
  WHERE al.albumname ILIKE ?
  ORDER BY als.songid, al.albumname, al.albumid
) matched_album_info ON matched_album_info.songid = s.songid
LEFT JOIN (
  SELECT ms.songid, MIN(ar.artistname) AS artistname
  FROM makesong ms
  JOIN artist ar ON ms.artistid = ar.artistid
  GROUP BY ms.songid
) artist_info ON artist_info.songid = s.songid
LEFT JOIN (
  SELECT DISTINCT ON (als.songid)
    als.songid,
    al.albumid,
    al.albumname
  FROM albumsong als
  JOIN album al ON als.albumid = al.albumid
  ORDER BY als.songid, al.albumname, al.albumid
) album_info ON album_info.songid = s.songid
LEFT JOIN (
  SELECT sg.songid, MIN(g.genrename) AS genrename
  FROM songgenre sg
  JOIN genre g ON sg.genreid = g.genreid
  GROUP BY sg.songid
) genre_info ON genre_info.songid = s.songid
LEFT JOIN (
  SELECT ld.songid, COUNT(*) AS listencount
  FROM listendate ld
  WHERE ld.username = ?
  GROUP BY ld.songid
) listen_info ON listen_info.songid = s.songid
ORDER BY albumname %s, s.songtitle %s
LIMIT 25
"""
                  .formatted(direction, direction);

      case GENRE_NAME ->
          query =
              """
              SELECT
                s.songid,
                s.songtitle,
                s.songreleasedate,
                s.length,
                COALESCE(artist_info.artistname, 'Unknown Artist') AS artistname,
                album_info.albumid AS albumid,
                COALESCE(album_info.albumname, 'Unknown Album') AS albumname,
                matched_genre_info.genrename AS genrename,
                COALESCE(listen_info.listencount, 0) AS listencount
              FROM song s
              JOIN (
                SELECT sg.songid, MIN(g.genrename) AS genrename
                FROM songgenre sg
                JOIN genre g ON sg.genreid = g.genreid
                WHERE g.genrename ILIKE ?
                GROUP BY sg.songid
              ) matched_genre_info ON matched_genre_info.songid = s.songid
              LEFT JOIN (
                SELECT ms.songid, MIN(ar.artistname) AS artistname
                FROM makesong ms
                JOIN artist ar ON ms.artistid = ar.artistid
                GROUP BY ms.songid
              ) artist_info ON artist_info.songid = s.songid
              LEFT JOIN (
                SELECT DISTINCT ON (als.songid)
                  als.songid,
                  al.albumid,
                  al.albumname
                FROM albumsong als
                JOIN album al ON als.albumid = al.albumid
                ORDER BY als.songid, al.albumname, al.albumid
              ) album_info ON album_info.songid = s.songid
              LEFT JOIN (
                SELECT ld.songid, COUNT(*) AS listencount
                FROM listendate ld
                WHERE ld.username = ?
                GROUP BY ld.songid
              ) listen_info ON listen_info.songid = s.songid
              ORDER BY matched_genre_info.genrename %s, s.songtitle %s
              LIMIT 25
              """
                  .formatted(direction, direction);

      case RELEASE_YEAR ->
          query =
              """
              SELECT
                s.songid,
                s.songtitle,
                s.songreleasedate,
                s.length,
                COALESCE(artist_info.artistname, 'Unknown Artist') AS artistname,
                album_info.albumid AS albumid,
                COALESCE(album_info.albumname, 'Unknown Album') AS albumname,
                COALESCE(genre_info.genrename, 'Unknown Genre') AS genrename,
                COALESCE(listen_info.listencount, 0) AS listencount
              FROM song s
              LEFT JOIN (
                SELECT ms.songid, MIN(ar.artistname) AS artistname
                FROM makesong ms
                JOIN artist ar ON ms.artistid = ar.artistid
                GROUP BY ms.songid
              ) artist_info ON artist_info.songid = s.songid
              LEFT JOIN (
                SELECT DISTINCT ON (als.songid)
                  als.songid,
                  al.albumid,
                  al.albumname
                FROM albumsong als
                JOIN album al ON als.albumid = al.albumid
                ORDER BY als.songid, al.albumname, al.albumid
              ) album_info ON album_info.songid = s.songid
              LEFT JOIN (
                SELECT sg.songid, MIN(g.genrename) AS genrename
                FROM songgenre sg
                JOIN genre g ON sg.genreid = g.genreid
                GROUP BY sg.songid
              ) genre_info ON genre_info.songid = s.songid
              LEFT JOIN (
                SELECT ld.songid, COUNT(*) AS listencount
                FROM listendate ld
                WHERE ld.username = ?
                GROUP BY ld.songid
              ) listen_info ON listen_info.songid = s.songid
              WHERE CAST(EXTRACT(YEAR FROM s.songreleasedate) AS TEXT) LIKE ?
              ORDER BY EXTRACT(YEAR FROM s.songreleasedate) %s, s.songtitle ASC
              LIMIT 25
              """
                  .formatted(direction);

      default -> throw new IllegalArgumentException("Invalid search type: " + searchType);
    }

    try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
      int parameterIndex = 1;

      if (searchType == SongSearchType.SONG_NAME || searchType == SongSearchType.RELEASE_YEAR) {
        stmt.setString(parameterIndex++, username);
        stmt.setString(parameterIndex, search);
      } else {
        stmt.setString(parameterIndex++, search);
        stmt.setString(parameterIndex, username);
      }

      try (ResultSet result = stmt.executeQuery()) {
        while (result.next()) {
          Song song =
              new Song(
                  result.getInt("songid"),
                  result.getString("songtitle"),
                  result.getTimestamp("songreleasedate"),
                  result.getInt("length"));

          songs.add(
              new SongSearch(
                  song,
                  result.getString("artistname"),
                  result.getString("albumname"),
                  result.getInt("albumid"),
                  result.getString("genrename"),
                  result.getInt("listencount")));
        }
      }
    } catch (SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      throw new DatabaseErrorException("Error searching song: " + term, e);
    }

    return songs;
  }
}
