package edu.rit.cs.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.rit.cs.data.daos.search.SearchDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.song.SongSearch;
import edu.rit.cs.model.song.SongSearchType;
import java.sql.Timestamp;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link SearchService} class.
 *
 * @author Gavin Borne
 */
public class SearchServiceTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_nullDAO_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new SearchService(null));
    }
  }

  @Nested
  class SearchSongs {
    @Test
    public void searchSongs_matchingResults_returnsList() throws Exception {
      // arrange
      SearchDao dao = mock(SearchDao.class);
      SearchService service = new SearchService(dao);
      Song song = new Song(1, "Stairway to Heaven", new Timestamp(1000L), 480);
      SongSearch result = new SongSearch(song, "Led Zeppelin", "Led Zeppelin IV", 10, "Rock", 5);
      List<SongSearch> expected = List.of(result);
      when(dao.searchSongs("Stairway", SongSearchType.SONG_NAME, "UserA", true))
          .thenReturn(expected);

      // act
      List<SongSearch> actual =
          service.searchSongs("Stairway", SongSearchType.SONG_NAME, "UserA", true);

      // assert
      assertEquals(expected, actual);
      verify(dao, times(1)).searchSongs("Stairway", SongSearchType.SONG_NAME, "UserA", true);
    }

    @Test
    public void searchSongs_noResults_returnsEmptyList() throws Exception {
      // arrange
      SearchDao dao = mock(SearchDao.class);
      SearchService service = new SearchService(dao);
      when(dao.searchSongs("xyz", SongSearchType.ARTIST_NAME, "UserA", false))
          .thenReturn(List.of());

      // act
      List<SongSearch> actual =
          service.searchSongs("xyz", SongSearchType.ARTIST_NAME, "UserA", false);

      // assert
      assertEquals(List.of(), actual);
    }

    @Test
    public void searchSongs_nullTerm_throwsNullPointerException() {
      SearchDao dao = mock(SearchDao.class);
      SearchService service = new SearchService(dao);
      assertThrows(
          NullPointerException.class,
          () -> service.searchSongs(null, SongSearchType.SONG_NAME, "UserA", true));
    }

    @Test
    public void searchSongs_nullSearchType_throwsNullPointerException() {
      SearchDao dao = mock(SearchDao.class);
      SearchService service = new SearchService(dao);
      assertThrows(
          NullPointerException.class, () -> service.searchSongs("term", null, "UserA", true));
    }

    @Test
    public void searchSongs_nullUsername_throwsNullPointerException() {
      SearchDao dao = mock(SearchDao.class);
      SearchService service = new SearchService(dao);
      assertThrows(
          NullPointerException.class,
          () -> service.searchSongs("term", SongSearchType.SONG_NAME, null, true));
    }

    @Test
    public void searchSongs_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      SearchDao dao = mock(SearchDao.class);
      SearchService service = new SearchService(dao);
      when(dao.searchSongs("term", SongSearchType.SONG_NAME, "UserA", true))
          .thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(
          DatabaseErrorException.class,
          () -> service.searchSongs("term", SongSearchType.SONG_NAME, "UserA", true));
    }
  }
}
