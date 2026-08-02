package edu.rit.cs.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.rit.cs.data.daos.listen.ListenDao;
import edu.rit.cs.data.daos.rating.RatingDao;
import edu.rit.cs.data.daos.song.SongDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.Song;
import java.sql.Timestamp;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link SongService} class.
 *
 * @author Gavin Borne
 */
public class SongServiceTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_nullSongDao_throwsNullPointerException() {
      ListenDao listenDAO = mock(ListenDao.class);
      RatingDao ratingDAO = mock(RatingDao.class);
      assertThrows(NullPointerException.class, () -> new SongService(null, listenDAO, ratingDAO));
    }

    @Test
    public void constructor_nullListenDao_throwsNullPointerException() {
      SongDao songDAO = mock(SongDao.class);
      RatingDao ratingDAO = mock(RatingDao.class);
      assertThrows(NullPointerException.class, () -> new SongService(songDAO, null, ratingDAO));
    }

    @Test
    public void constructor_nullRatingDao_throwsNullPointerException() {
      SongDao songDAO = mock(SongDao.class);
      ListenDao listenDAO = mock(ListenDao.class);
      assertThrows(NullPointerException.class, () -> new SongService(songDAO, listenDAO, null));
    }
  }

  @Nested
  class GetSong {
    @Test
    public void getSong_songExists_returnsSong() throws Exception {
      // arrange
      SongDao songDAO = mock(SongDao.class);
      SongService service = new SongService(songDAO, mock(ListenDao.class), mock(RatingDao.class));
      Song song = new Song(1, "Bohemian Rhapsody", new Timestamp(1000L), 354);
      when(songDAO.getSong(1)).thenReturn(Optional.of(song));

      // act
      Optional<Song> result = service.getSong(1);

      // assert
      assertTrue(result.isPresent());
      assertEquals(song, result.get());
      verify(songDAO, times(1)).getSong(1);
    }

    @Test
    public void getSong_songNotFound_returnsEmpty() throws Exception {
      // arrange
      SongDao songDAO = mock(SongDao.class);
      SongService service = new SongService(songDAO, mock(ListenDao.class), mock(RatingDao.class));
      when(songDAO.getSong(99)).thenReturn(Optional.empty());

      // act
      Optional<Song> result = service.getSong(99);

      // assert
      assertTrue(result.isEmpty());
    }

    @Test
    public void getSong_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      SongDao songDAO = mock(SongDao.class);
      SongService service = new SongService(songDAO, mock(ListenDao.class), mock(RatingDao.class));
      when(songDAO.getSong(1)).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.getSong(1));
    }
  }

  @Nested
  class RateSong {
    @Test
    public void rateSong_validArgs_delegatesToDAO() throws Exception {
      // arrange
      RatingDao ratingDAO = mock(RatingDao.class);
      SongService service = new SongService(mock(SongDao.class), mock(ListenDao.class), ratingDAO);

      // act
      service.rateSong("UserA", 10, 4);

      // assert
      verify(ratingDAO, times(1)).rateSong("UserA", 10, 4);
    }

    @Test
    public void rateSong_nullUsername_throwsNullPointerException() {
      RatingDao ratingDAO = mock(RatingDao.class);
      SongService service = new SongService(mock(SongDao.class), mock(ListenDao.class), ratingDAO);
      assertThrows(NullPointerException.class, () -> service.rateSong(null, 10, 4));
    }

    @Test
    public void rateSong_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      RatingDao ratingDAO = mock(RatingDao.class);
      SongService service = new SongService(mock(SongDao.class), mock(ListenDao.class), ratingDAO);
      doThrow(DatabaseErrorException.class).when(ratingDAO).rateSong("UserA", 10, 4);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.rateSong("UserA", 10, 4));
    }
  }

  @Nested
  class ListenSong {
    @Test
    public void listenSong_success_returnsTrue() throws Exception {
      // arrange
      ListenDao listenDAO = mock(ListenDao.class);
      SongService service = new SongService(mock(SongDao.class), listenDAO, mock(RatingDao.class));
      when(listenDAO.listenSong("UserA", 1)).thenReturn(true);

      // act & assert
      assertTrue(service.listenSong("UserA", 1));
      verify(listenDAO, times(1)).listenSong("UserA", 1);
    }

    @Test
    public void listenSong_failure_returnsFalse() throws Exception {
      // arrange
      ListenDao listenDAO = mock(ListenDao.class);
      SongService service = new SongService(mock(SongDao.class), listenDAO, mock(RatingDao.class));
      when(listenDAO.listenSong("UserA", 1)).thenReturn(false);

      // act & assert
      assertFalse(service.listenSong("UserA", 1));
    }

    @Test
    public void listenSong_nullUsername_throwsNullPointerException() {
      ListenDao listenDAO = mock(ListenDao.class);
      SongService service = new SongService(mock(SongDao.class), listenDAO, mock(RatingDao.class));
      assertThrows(NullPointerException.class, () -> service.listenSong(null, 1));
    }

    @Test
    public void listenSong_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      ListenDao listenDAO = mock(ListenDao.class);
      SongService service = new SongService(mock(SongDao.class), listenDAO, mock(RatingDao.class));
      when(listenDAO.listenSong("UserA", 1)).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.listenSong("UserA", 1));
    }
  }

  @Nested
  class ListenCollection {
    @Test
    public void listenCollection_success_returnsTrue() throws Exception {
      // arrange
      ListenDao listenDAO = mock(ListenDao.class);
      SongService service = new SongService(mock(SongDao.class), listenDAO, mock(RatingDao.class));
      when(listenDAO.listenCollection("UserA", "MyPlaylist")).thenReturn(true);

      // act & assert
      assertTrue(service.listenCollection("UserA", "MyPlaylist"));
      verify(listenDAO, times(1)).listenCollection("UserA", "MyPlaylist");
    }

    @Test
    public void listenCollection_failure_returnsFalse() throws Exception {
      // arrange
      ListenDao listenDAO = mock(ListenDao.class);
      SongService service = new SongService(mock(SongDao.class), listenDAO, mock(RatingDao.class));
      when(listenDAO.listenCollection("UserA", "MyPlaylist")).thenReturn(false);

      // act & assert
      assertFalse(service.listenCollection("UserA", "MyPlaylist"));
    }

    @Test
    public void listenCollection_nullUsername_throwsNullPointerException() {
      ListenDao listenDAO = mock(ListenDao.class);
      SongService service = new SongService(mock(SongDao.class), listenDAO, mock(RatingDao.class));
      assertThrows(NullPointerException.class, () -> service.listenCollection(null, "MyPlaylist"));
    }

    @Test
    public void listenCollection_nullCollection_throwsNullPointerException() {
      ListenDao listenDAO = mock(ListenDao.class);
      SongService service = new SongService(mock(SongDao.class), listenDAO, mock(RatingDao.class));
      assertThrows(NullPointerException.class, () -> service.listenCollection("UserA", null));
    }

    @Test
    public void listenCollection_daoThrowsException_throwsDatabaseErrorException()
        throws Exception {
      // arrange
      ListenDao listenDAO = mock(ListenDao.class);
      SongService service = new SongService(mock(SongDao.class), listenDAO, mock(RatingDao.class));
      when(listenDAO.listenCollection("UserA", "MyPlaylist"))
          .thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(
          DatabaseErrorException.class, () -> service.listenCollection("UserA", "MyPlaylist"));
    }
  }
}
