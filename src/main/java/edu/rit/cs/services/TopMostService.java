package edu.rit.cs.services;

import edu.rit.cs.data.daos.TopMost.TopMostDAO;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.genre.Genre;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.user.User;
import java.sql.Timestamp;
import java.util.List;
import lombok.NonNull;

public class TopMostService {
  private final @NonNull TopMostDAO topMostDAO;

  public TopMostService(@NonNull TopMostDAO topMostDAO) {
    this.topMostDAO = topMostDAO;
  }

  public @NonNull List<Genre> getTopGenres(@NonNull Timestamp month) throws DatabaseErrorException {
    return topMostDAO.getTopGenres(month);
  }

  public @NonNull List<Song> getTopSongs(@NonNull Timestamp lastestday)
      throws DatabaseErrorException {
    return topMostDAO.getTopSongsDays(lastestday);
  }

  public @NonNull List<Song> getTopSongsUsers(
      @NonNull List<User> follows, @NonNull String currentusername) throws DatabaseErrorException {
    return topMostDAO.getTopSongsUsers(follows, currentusername);
  }
}
