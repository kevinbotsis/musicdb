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
import edu.rit.cs.ui.BaseWindow;
import edu.rit.cs.ui.FormBuilder;
import edu.rit.cs.ui.ScreenManager;
import edu.rit.cs.ui.TableRenderer;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import lombok.NonNull;

/**
 * Collection picker screen. Allows the user to select a collection to add a song to.
 *
 * @author Gavin Borne
 */
public class CollectionPickerWindow extends BaseWindow {
  private final @NonNull User user;
  private final @NonNull Song song;
  private final @NonNull SongCollectionService songCollectionService;
  private final @NonNull Label statusLabel = new Label("");

  private final @NonNull TableRenderer<SongCollection> tableRenderer =
      new TableRenderer<>(col -> List.of(col.getName()), "Collection");

  /**
   * Create a new collection picker window.
   *
   * @param screenManager The screen manager.
   * @param user The logged in user.
   * @param song The song to add to a collection.
   * @param songCollectionService The song collection service.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public CollectionPickerWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User user,
      @NonNull Song song,
      @NonNull SongCollectionService songCollectionService) {
    super("Add to Collection", screenManager);
    this.user = user;
    this.song = song;
    this.songCollectionService = songCollectionService;
    this.tableRenderer.setOnEnter(this::handleAdd);
    this.loadCollections();
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(new Label("Adding: " + this.song.getSongTitle()));

    panel.addComponent(new EmptySpace());

    panel.addComponent(this.tableRenderer.getTable());
    panel.addComponent(this.statusLabel);

    panel.addComponent(new EmptySpace());

    panel.addComponent(new FormBuilder().addButton("Cancel", this::handleCancel).build());

    return panel;
  }

  /** Load the user's collections into the table. */
  private void loadCollections() {
    try {
      List<String> names =
          this.songCollectionService.getSongCollectionNames(this.user.getUsername());
      List<SongCollection> collections =
          names.stream()
              .map(
                  name -> {
                    try {
                      return this.songCollectionService
                          .getSongCollection(this.user.getUsername(), name)
                          .orElseThrow();
                    } catch (DatabaseErrorException e) {
                      return new SongCollection(this.user.getUsername(), name);
                    }
                  })
              .toList();
      this.tableRenderer.setData(collections);
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error loading collections: " + e.getMessage());
    }
  }

  /** Handle adding the song to the selected collection. */
  private void handleAdd() {
    this.tableRenderer
        .getSelectedItem()
        .ifPresentOrElse(
            col -> {
              try {
                boolean added = this.songCollectionService.addSong(col, this.song);
                if (!added) {
                  this.statusLabel.setText("Song is already in that collection.");
                  this.refresh();
                } else {
                  this.getScreenManager().pop();
                }
              } catch (DatabaseErrorException e) {
                this.statusLabel.setText("Error adding song: " + e.getMessage());
                this.refresh();
              }
            },
            () -> {
              this.statusLabel.setText("Please select a collection first.");
              this.refresh();
            });
  }

  /** Handle cancelling. */
  private void handleCancel() {
    this.getScreenManager().pop();
  }
}
