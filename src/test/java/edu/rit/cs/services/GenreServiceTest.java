package edu.rit.cs.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.rit.cs.data.daos.genre.GenreDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.genre.Genre;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link GenreService} class.
 *
 * @author Gavin Borne
 */
public class GenreServiceTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_nullDAO_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> new GenreService(null));
    }
  }

  @Nested
  class GetGenre {
    @Test
    public void getGenre_genreExists_returnsGenre() throws Exception {
      // arrange
      GenreDao dao = mock(GenreDao.class);
      GenreService service = new GenreService(dao);
      Genre genre = new Genre(1, "Rock");
      when(dao.getGenre(1)).thenReturn(Optional.of(genre));

      // act
      Optional<Genre> result = service.getGenre(1);

      // assert
      assertTrue(result.isPresent());
      assertEquals(genre, result.get());
      verify(dao, times(1)).getGenre(1);
    }

    @Test
    public void getGenre_genreNotFound_returnsEmpty() throws Exception {
      // arrange
      GenreDao dao = mock(GenreDao.class);
      GenreService service = new GenreService(dao);
      when(dao.getGenre(99)).thenReturn(Optional.empty());

      // act
      Optional<Genre> result = service.getGenre(99);

      // assert
      assertTrue(result.isEmpty());
      verify(dao, times(1)).getGenre(99);
    }

    @Test
    public void getGenre_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      GenreDao dao = mock(GenreDao.class);
      GenreService service = new GenreService(dao);
      when(dao.getGenre(1)).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.getGenre(1));
    }
  }

  @Nested
  class GetGenreSong {
    @Test
    public void getGenreSong_songHasGenre_returnsGenre() throws Exception {
      // arrange
      GenreDao dao = mock(GenreDao.class);
      GenreService service = new GenreService(dao);
      Genre genre = new Genre(2, "Jazz");
      when(dao.getGenreSong(10)).thenReturn(Optional.of(genre));

      // act
      Optional<Genre> result = service.getGenreSong(10);

      // assert
      assertTrue(result.isPresent());
      assertEquals(genre, result.get());
      verify(dao, times(1)).getGenreSong(10);
    }

    @Test
    public void getGenreSong_songHasNoGenre_returnsEmpty() throws Exception {
      // arrange
      GenreDao dao = mock(GenreDao.class);
      GenreService service = new GenreService(dao);
      when(dao.getGenreSong(10)).thenReturn(Optional.empty());

      // act
      Optional<Genre> result = service.getGenreSong(10);

      // assert
      assertTrue(result.isEmpty());
    }

    @Test
    public void getGenreSong_daoThrowsException_throwsDatabaseErrorException() throws Exception {
      // arrange
      GenreDao dao = mock(GenreDao.class);
      GenreService service = new GenreService(dao);
      when(dao.getGenreSong(10)).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.getGenreSong(10));
    }
  }
}
