package edu.rit.cs.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.rit.cs.data.daos.songcollection.CollectionAddDao;
import edu.rit.cs.data.daos.songcollection.SongCollectionDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.album.Album;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.songcollection.SongCollection;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link SongCollectionService} class.
 *
 * @author Gavin Borne
 */
public class SongCollectionServiceTest {

  private static SongCollection makeCollection(String username, String name) {
    return new SongCollection(username, name);
  }

  private static Song makeSong(int id) {
    return new Song(id, "Title", new Timestamp(1000L), 180);
  }

  private static Album makeAlbum(int id) {
    return new Album(id, "Album", new Timestamp(1000L));
  }

  @Nested
  class Constructor {
    @Test
    public void constructor_nullSongCollectionDao_throwsNullPointerException() {
      CollectionAddDao addDAO = mock(CollectionAddDao.class);
      assertThrows(NullPointerException.class, () -> new SongCollectionService(null, addDAO));
    }

    @Test
    public void constructor_nullCollectionAddDao_throwsNullPointerException() {
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      assertThrows(
          NullPointerException.class, () -> new SongCollectionService(collectionDAO, null));
    }
  }

  @Nested
  class CreateSongCollection {
    @Test
    public void createSongCollection_success_returnsTrue() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "Favorites");
      when(collectionDAO.createSongCollection(collection)).thenReturn(true);

      // act & assert
      assertTrue(service.createSongCollection("UserA", "Favorites"));
      verify(collectionDAO, times(1)).createSongCollection(collection);
    }

    @Test
    public void createSongCollection_alreadyExists_returnsFalse() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "Favorites");
      when(collectionDAO.createSongCollection(collection)).thenReturn(false);

      // act & assert
      assertFalse(service.createSongCollection("UserA", "Favorites"));
    }

    @Test
    public void createSongCollection_nullUsername_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(
          NullPointerException.class, () -> service.createSongCollection(null, "Favorites"));
    }

    @Test
    public void createSongCollection_nullName_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.createSongCollection("UserA", null));
    }

    @Test
    public void createSongCollection_daoThrowsException_throwsDatabaseErrorException()
        throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "Favorites");
      when(collectionDAO.createSongCollection(collection)).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(
          DatabaseErrorException.class, () -> service.createSongCollection("UserA", "Favorites"));
    }
  }

  @Nested
  class GetSongCollection {
    @Test
    public void getSongCollection_collectionExists_returnsCollection() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "Favorites");
      when(collectionDAO.getSongCollection("UserA", "Favorites"))
          .thenReturn(Optional.of(collection));

      // act
      Optional<SongCollection> result = service.getSongCollection("UserA", "Favorites");

      // assert
      assertTrue(result.isPresent());
      assertEquals(collection, result.get());
    }

    @Test
    public void getSongCollection_notFound_returnsEmpty() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      when(collectionDAO.getSongCollection("UserA", "Missing")).thenReturn(Optional.empty());

      // act & assert
      assertTrue(service.getSongCollection("UserA", "Missing").isEmpty());
    }

    @Test
    public void getSongCollection_nullUsername_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.getSongCollection(null, "Favorites"));
    }

    @Test
    public void getSongCollection_nullName_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.getSongCollection("UserA", null));
    }

    @Test
    public void getSongCollection_daoThrowsException_throwsDatabaseErrorException()
        throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      when(collectionDAO.getSongCollection("UserA", "Favorites"))
          .thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(
          DatabaseErrorException.class, () -> service.getSongCollection("UserA", "Favorites"));
    }
  }

  @Nested
  class UpdateSongCollectionName {
    @Test
    public void updateSongCollectionName_success_returnsTrue() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "OldName");
      when(collectionDAO.updateSongCollectionName(collection, "NewName")).thenReturn(true);

      // act & assert
      assertTrue(service.updateSongCollectionName(collection, "NewName"));
      verify(collectionDAO, times(1)).updateSongCollectionName(collection, "NewName");
    }

    @Test
    public void updateSongCollectionName_failure_returnsFalse() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "OldName");
      when(collectionDAO.updateSongCollectionName(collection, "NewName")).thenReturn(false);

      // act & assert
      assertFalse(service.updateSongCollectionName(collection, "NewName"));
    }

    @Test
    public void updateSongCollectionName_nullCollection_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(
          NullPointerException.class, () -> service.updateSongCollectionName(null, "NewName"));
    }

    @Test
    public void updateSongCollectionName_nullName_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "OldName");
      assertThrows(
          NullPointerException.class, () -> service.updateSongCollectionName(collection, null));
    }
  }

  @Nested
  class DeleteSongCollection {
    @Test
    public void deleteSongCollection_success_returnsTrue() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "Favorites");
      when(collectionDAO.deleteSongCollection("UserA", "Favorites")).thenReturn(true);

      // act & assert
      assertTrue(service.deleteSongCollection(collection));
      verify(collectionDAO, times(1)).deleteSongCollection("UserA", "Favorites");
    }

    @Test
    public void deleteSongCollection_failure_returnsFalse() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "Favorites");
      when(collectionDAO.deleteSongCollection("UserA", "Favorites")).thenReturn(false);

      // act & assert
      assertFalse(service.deleteSongCollection(collection));
    }

    @Test
    public void deleteSongCollection_nullCollection_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.deleteSongCollection(null));
    }

    @Test
    public void deleteSongCollection_daoThrowsException_throwsDatabaseErrorException()
        throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      SongCollection collection = makeCollection("UserA", "Favorites");
      when(collectionDAO.deleteSongCollection("UserA", "Favorites"))
          .thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.deleteSongCollection(collection));
    }
  }

  @Nested
  class GetPlaylist {
    @Test
    public void getPlaylist_hasSongs_returnsList() throws Exception {
      // arrange
      CollectionAddDao addDAO = mock(CollectionAddDao.class);
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), addDAO);
      SongCollection collection = makeCollection("UserA", "Favorites");
      List<Song> songs = List.of(makeSong(1), makeSong(2));
      when(addDAO.getPlaylist(collection)).thenReturn(songs);

      // act & assert
      assertEquals(songs, service.getPlaylist(collection));
      verify(addDAO, times(1)).getPlaylist(collection);
    }

    @Test
    public void getPlaylist_nullCollection_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.getPlaylist(null));
    }
  }

  @Nested
  class GetSongCollectionLength {
    @Test
    public void getSongCollectionLength_returnsCount() throws Exception {
      // arrange
      CollectionAddDao addDAO = mock(CollectionAddDao.class);
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), addDAO);
      SongCollection collection = makeCollection("UserA", "Favorites");
      when(addDAO.getSongCollectionLength(collection)).thenReturn(5);

      // act & assert
      assertEquals(5, service.getSongCollectionLength(collection));
    }

    @Test
    public void getSongCollectionLength_nullCollection_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.getSongCollectionLength(null));
    }
  }

  @Nested
  class GetTotalPlayTime {
    @Test
    public void getTotalPlayTime_returnsPlayTime() throws Exception {
      // arrange
      CollectionAddDao addDAO = mock(CollectionAddDao.class);
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), addDAO);
      SongCollection collection = makeCollection("UserA", "Favorites");
      when(addDAO.getTotalPlayTime(collection)).thenReturn(1200);

      // act & assert
      assertEquals(1200, service.getTotalPlayTime(collection));
    }

    @Test
    public void getTotalPlayTime_nullCollection_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.getTotalPlayTime(null));
    }
  }

  @Nested
  class AddSong {
    @Test
    public void addSong_success_returnsTrue() throws Exception {
      // arrange
      CollectionAddDao addDAO = mock(CollectionAddDao.class);
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), addDAO);
      SongCollection collection = makeCollection("UserA", "Favorites");
      Song song = makeSong(1);
      when(addDAO.addSong(collection, song)).thenReturn(true);

      // act & assert
      assertTrue(service.addSong(collection, song));
      verify(addDAO, times(1)).addSong(collection, song);
    }

    @Test
    public void addSong_failure_returnsFalse() throws Exception {
      // arrange
      CollectionAddDao addDAO = mock(CollectionAddDao.class);
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), addDAO);
      SongCollection collection = makeCollection("UserA", "Favorites");
      Song song = makeSong(1);
      when(addDAO.addSong(collection, song)).thenReturn(false);

      // act & assert
      assertFalse(service.addSong(collection, song));
    }

    @Test
    public void addSong_nullCollection_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.addSong(null, makeSong(1)));
    }

    @Test
    public void addSong_nullSong_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(
          NullPointerException.class,
          () -> service.addSong(makeCollection("UserA", "Favorites"), null));
    }
  }

  @Nested
  class DeleteSong {
    @Test
    public void deleteSong_success_returnsTrue() throws Exception {
      // arrange
      CollectionAddDao addDAO = mock(CollectionAddDao.class);
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), addDAO);
      SongCollection collection = makeCollection("UserA", "Favorites");
      Song song = makeSong(1);
      when(addDAO.deleteSong(collection, song)).thenReturn(true);

      // act & assert
      assertTrue(service.deleteSong(collection, song));
      verify(addDAO, times(1)).deleteSong(collection, song);
    }

    @Test
    public void deleteSong_nullCollection_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.deleteSong(null, makeSong(1)));
    }

    @Test
    public void deleteSong_nullSong_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(
          NullPointerException.class,
          () -> service.deleteSong(makeCollection("UserA", "Favorites"), null));
    }
  }

  @Nested
  class AddAlbum {
    @Test
    public void addAlbum_success_returnsTrue() throws Exception {
      // arrange
      CollectionAddDao addDAO = mock(CollectionAddDao.class);
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), addDAO);
      SongCollection collection = makeCollection("UserA", "Favorites");
      Album album = makeAlbum(1);
      when(addDAO.addAlbum(collection, album)).thenReturn(true);

      // act & assert
      assertTrue(service.addAlbum(collection, album));
      verify(addDAO, times(1)).addAlbum(collection, album);
    }

    @Test
    public void addAlbum_nullCollection_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.addAlbum(null, makeAlbum(1)));
    }

    @Test
    public void addAlbum_nullAlbum_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(
          NullPointerException.class,
          () -> service.addAlbum(makeCollection("UserA", "Favorites"), null));
    }
  }

  @Nested
  class DeleteAlbum {
    @Test
    public void deleteAlbum_success_returnsTrue() throws Exception {
      // arrange
      CollectionAddDao addDAO = mock(CollectionAddDao.class);
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), addDAO);
      SongCollection collection = makeCollection("UserA", "Favorites");
      Album album = makeAlbum(1);
      when(addDAO.deleteAlbum(collection, album)).thenReturn(true);

      // act & assert
      assertTrue(service.deleteAlbum(collection, album));
      verify(addDAO, times(1)).deleteAlbum(collection, album);
    }

    @Test
    public void deleteAlbum_nullCollection_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.deleteAlbum(null, makeAlbum(1)));
    }

    @Test
    public void deleteAlbum_nullAlbum_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(
          NullPointerException.class,
          () -> service.deleteAlbum(makeCollection("UserA", "Favorites"), null));
    }
  }

  @Nested
  class GetSongCollectionNames {
    @Test
    public void getSongCollectionNames_hasSomeCollections_returnsList() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      List<String> names = List.of("Favorites", "Workout", "Chill");
      when(collectionDAO.getSongCollectionNames("UserA")).thenReturn(names);

      // act & assert
      assertEquals(names, service.getSongCollectionNames("UserA"));
      verify(collectionDAO, times(1)).getSongCollectionNames("UserA");
    }

    @Test
    public void getSongCollectionNames_noCollections_returnsEmptyList() throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      when(collectionDAO.getSongCollectionNames("UserA")).thenReturn(List.of());

      // act & assert
      assertEquals(List.of(), service.getSongCollectionNames("UserA"));
    }

    @Test
    public void getSongCollectionNames_nullUsername_throwsNullPointerException() {
      SongCollectionService service =
          new SongCollectionService(mock(SongCollectionDao.class), mock(CollectionAddDao.class));
      assertThrows(NullPointerException.class, () -> service.getSongCollectionNames(null));
    }

    @Test
    public void getSongCollectionNames_daoThrowsException_throwsDatabaseErrorException()
        throws Exception {
      // arrange
      SongCollectionDao collectionDAO = mock(SongCollectionDao.class);
      SongCollectionService service =
          new SongCollectionService(collectionDAO, mock(CollectionAddDao.class));
      when(collectionDAO.getSongCollectionNames("UserA")).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(DatabaseErrorException.class, () -> service.getSongCollectionNames("UserA"));
    }
  }
}
