package edu.rit.cs.data.daos.TopMost;

import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.genre.Genre;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.user.User;
import java.sql.Timestamp;
import java.util.List;
import lombok.NonNull;

public interface TopMostDAO {

  /**
   * Get the Top 5 Genres within the selected month
   *
   * @param month The month selected
   * @return A list of the top 5 genres, null otherwise
   * @throws DatabaseErrorException If there is a database error
   */
  @NonNull
  List<Genre> getTopGenres(@NonNull Timestamp month) throws DatabaseErrorException;

  /**
   * Get the Top 50 Songs within the last 30 days
   *
   * @param latestDay The latest day that will be accepted in the seach
   * @return A list of the top 50 songs, null otherwise
   * @throws DatabaseErrorException If there is a database error
   */
  @NonNull
  List<Song> getTopSongsDays(@NonNull Timestamp latestDay) throws DatabaseErrorException;

  /**
   * Get the Top 50 songs amongst the users that the user is following
   *
   * @param following The List of users that the current user is following
   * @return A list of the top 50 songs amongst those users, null otherwise
   * @throws DatabaseErrorException If there is a database error
   */
  @NonNull
  List<Song> getTopSongsUsers(@NonNull List<User> following, @NonNull String currentusername)
      throws DatabaseErrorException;
}
