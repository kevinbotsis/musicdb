package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.Song;
import edu.rit.cs.model.songcollection.SongCollection;
import edu.rit.cs.model.user.User;
import edu.rit.cs.services.SongCollectionService;
import edu.rit.cs.services.SongService;
import edu.rit.cs.ui.BaseWindow;
import edu.rit.cs.ui.FormBuilder;
import edu.rit.cs.ui.ScreenManager;
import edu.rit.cs.ui.TableRenderer;
import edu.rit.cs.util.TimeStringUtils;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import lombok.NonNull;

/**
 * Collection detail screen. Shows all songs in a collection and allows the user to remove songs or
 * play the entire collection.
 *
 * @author Gavin Borne
 */
public class CollectionDetailWindow extends BaseWindow {
  private final @NonNull User user;
  private final @NonNull SongCollection collection;
  private final @NonNull SongCollectionService songCollectionService;
  private final @NonNull SongService songService;
  private final @NonNull Label statusLabel = new Label("");

  private final @NonNull TableRenderer<Song> tableRenderer =
      new TableRenderer<>(
          s -> List.of(s.getSongTitle(), TimeStringUtils.secondsToTimeString(s.getLength())),
          "Title",
          "Length");

  /**
   * Create a new collection detail window.
   *
   * @param screenManager The screen manager.
   * @param user The logged in user.
   * @param collection The collection to display.
   * @param songCollectionService The song collection service.
   * @param songService The song service.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public CollectionDetailWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User user,
      @NonNull SongCollection collection,
      @NonNull SongCollectionService songCollectionService,
      @NonNull SongService songService) {
    super(collection.getName(), screenManager);
    this.user = user;
    this.collection = collection;
    this.songCollectionService = songCollectionService;
    this.songService = songService;
    this.tableRenderer.setOnEnter(this::handleSongActions);
    this.loadSongs();
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(this.tableRenderer.getTable());
    panel.addComponent(this.statusLabel);

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder()
            .addButton("Play All", this::handlePlayAll)
            .addButton("Back", this::handleBack)
            .build());

    return panel;
  }

  /** Load songs from the collection and update the table. */
  private void loadSongs() {
    try {
      List<Song> songs = this.songCollectionService.getPlaylist(this.collection);
      this.tableRenderer.setData(songs);
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error loading songs: " + e.getMessage());
    }
  }

  private void handleSongActions() {
    this.tableRenderer
        .getSelectedItem()
        .ifPresentOrElse(
            song -> {
              ScreenManager sm = this.getScreenManager();
              sm.push(
                  new SongActionsWindow(
                      sm,
                      this.user,
                      song,
                      this.collection,
                      this.songCollectionService,
                      this.songService,
                      this::loadSongs));
            },
            () -> {
              this.statusLabel.setText("Please select a song first.");
              this.refresh();
            });
  }

  /** Handle playing all songs in the collection. */
  private void handlePlayAll() {
    try {
      this.songService.listenCollection(this.user.getUsername(), this.collection.getName());
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error playing collection: " + e.getMessage());
      return;
    }
    this.statusLabel.setText("Played all songs in \"" + this.collection.getName() + "\"!");
    this.refresh();
  }

  /** Handle going back. */
  private void handleBack() {
    this.getScreenManager().pop();
  }
}
