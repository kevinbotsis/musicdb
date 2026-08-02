package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.ComboBox;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.song.Song;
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
 * Song detail screen.
 *
 * @author Gavin Borne
 */
public class SongDetailWindow extends BaseWindow {
  private final @NonNull User user;
  private final @NonNull Song song;
  private final @NonNull String artistName;
  private final int albumId;
  private final @NonNull String albumName;

  private final @NonNull SongService songService;
  private final @NonNull SongCollectionService songCollectionService;

  private final @NonNull ComboBox<String> ratingComboBox = new ComboBox<>("1", "2", "3", "4", "5");
  private final @NonNull Label listenFeedbackLabel = new Label("");
  private final @NonNull Label rateFeedbackLabel = new Label("");

  /**
   * Create a new song detail window.
   *
   * @param screenManager The screen manager.
   * @param user The user.
   * @param song The song.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public SongDetailWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User user,
      @NonNull Song song,
      @NonNull String artistName,
      int albumId,
      @NonNull String albumName,
      @NonNull SongService songService,
      @NonNull SongCollectionService songCollectionService) {
    super(song.getSongTitle() + " Details", screenManager);
    this.user = user;
    this.song = song;
    this.artistName = artistName;
    this.albumId = albumId;
    this.albumName = albumName;
    this.songService = songService;
    this.songCollectionService = songCollectionService;
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(new Label(this.song.getSongTitle()));
    panel.addComponent(new Label("by " + this.artistName));
    panel.addComponent(new Label("on " + this.albumName));
    panel.addComponent(new Label(TimeStringUtils.secondsToTimeString(this.song.getLength())));
    panel.addComponent(new Label("Released on " + this.song.getReleaseDate().toString()));

    panel.addComponent(new EmptySpace());

    panel.addComponent(new FormBuilder().addButton("Listen", this::handleListen).build());
    panel.addComponent(this.listenFeedbackLabel);

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder()
            .addField("Rating (1-5 stars): ", this.ratingComboBox)
            .addButton("Submit", this::handleRate)
            .build());
    panel.addComponent(this.rateFeedbackLabel);

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder().addButton("Add to Collection", this::handleAddToCollection).build());

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder()
            .addButton("Add Album to Collection", this::handleAddAlbum)
            .addButton("Remove Album from Collection", this::handleRemoveAlbum)
            .build());

    panel.addComponent(new EmptySpace());

    panel.addComponent(new FormBuilder().addButton("Back", this::handleBack).build());

    return panel;
  }

  /** Handle listening to the song. */
  private void handleListen() {
    try {
      this.songService.listenSong(this.user.getUsername(), this.song.getSongId());
    } catch (DatabaseErrorException e) {
      this.listenFeedbackLabel.setText(e.getMessage());
      this.refresh();
      return;
    }

    this.listenFeedbackLabel.setText("Listened to " + this.song.getSongTitle() + "!");
    this.refresh();
  }

  /** Handle rating the song. */
  private void handleRate() {
    try {
      this.songService.rateSong(
          this.user.getUsername(),
          this.song.getSongId(),
          Integer.parseInt(this.ratingComboBox.getSelectedItem()));
    } catch (DatabaseErrorException e) {
      this.rateFeedbackLabel.setText(e.getMessage());
      this.refresh();
      return;
    }

    this.rateFeedbackLabel.setText(
        "Rated "
            + this.song.getSongTitle()
            + " "
            + this.ratingComboBox.getSelectedItem()
            + " stars!");
    this.refresh();
  }

  /** Handle adding the song to a collection. */
  private void handleAddToCollection() {
    ScreenManager screenManager = this.getScreenManager();
    screenManager.push(
        new CollectionPickerWindow(
            screenManager, this.user, this.song, this.songCollectionService));
  }

  /** Handle adding the album to a collection. */
  private void handleAddAlbum() {
    ScreenManager sm = this.getScreenManager();
    sm.push(
        new AlbumCollectionPickerWindow(
            sm, this.user, this.albumId, this.albumName, this.songCollectionService));
  }

  /** Handle removing the album from a collection. */
  private void handleRemoveAlbum() {
    ScreenManager sm = this.getScreenManager();
    sm.push(
        new AlbumCollectionRemoverWindow(
            sm, this.user, this.albumId, this.albumName, this.songCollectionService));
  }

  /** Go back to the previous window. */
  private void handleBack() {
    this.getScreenManager().pop();
  }
}
