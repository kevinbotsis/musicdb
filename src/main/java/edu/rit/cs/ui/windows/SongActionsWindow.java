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
import edu.rit.cs.util.TimeStringUtils;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.NonNull;

/**
 * Actions screen for a selected song within a collection.
 *
 * @author Gavin Borne
 */
public class SongActionsWindow extends BaseWindow {
  private final @NonNull User user;
  private final @NonNull Song song;
  private final @NonNull SongCollection collection;
  private final @NonNull SongCollectionService songCollectionService;
  private final @NonNull SongService songService;
  private final @NonNull Runnable onReturn;
  private final @NonNull Label statusLabel = new Label("");

  /**
   * Create a new song actions window.
   *
   * @param screenManager The screen manager.
   * @param user The logged in user.
   * @param song The selected song.
   * @param collection The collection the song belongs to.
   * @param songCollectionService The song collection service.
   * @param songService The song service.
   * @param onReturn Callback to run when returning to the collection detail.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public SongActionsWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User user,
      @NonNull Song song,
      @NonNull SongCollection collection,
      @NonNull SongCollectionService songCollectionService,
      @NonNull SongService songService,
      @NonNull Runnable onReturn) {
    super(song.getSongTitle(), screenManager);
    this.user = user;
    this.song = song;
    this.collection = collection;
    this.songCollectionService = songCollectionService;
    this.songService = songService;
    this.onReturn = onReturn;
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(new Label(this.song.getSongTitle()));
    panel.addComponent(new Label(TimeStringUtils.secondsToTimeString(this.song.getLength())));

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder()
            .addButton("Listen", this::handleListen)
            .addButton("Remove from Collection", this::handleRemove)
            .addButton("Back", this::handleBack)
            .build());

    panel.addComponent(this.statusLabel);

    return panel;
  }

  /** Mark the song as listened to. */
  private void handleListen() {
    try {
      this.songService.listenSong(this.user.getUsername(), this.song.getSongId());
      this.statusLabel.setText("Listened to " + this.song.getSongTitle() + "!");
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error: " + e.getMessage());
    }
    this.refresh();
  }

  /** Remove the song from the collection. */
  private void handleRemove() {
    try {
      this.songCollectionService.deleteSong(this.collection, this.song);
      this.onReturn.run();
      this.getScreenManager().pop();
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error removing: " + e.getMessage());
      this.refresh();
    }
  }

  /** Go back without doing anything. */
  private void handleBack() {
    this.getScreenManager().pop();
  }
}
