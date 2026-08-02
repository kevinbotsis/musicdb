package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.album.Album;
import edu.rit.cs.model.songcollection.SongCollection;
import edu.rit.cs.model.user.User;
import edu.rit.cs.services.SongCollectionService;
import edu.rit.cs.ui.BaseWindow;
import edu.rit.cs.ui.FormBuilder;
import edu.rit.cs.ui.ScreenManager;
import edu.rit.cs.ui.TableRenderer;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Timestamp;
import java.util.List;
import lombok.NonNull;

/**
 * Collection picker screen for adding an entire album to a collection.
 *
 * @author Gavin Borne
 */
public class AlbumCollectionPickerWindow extends BaseWindow {
  private final @NonNull User user;
  private final @NonNull Album album;
  private final @NonNull SongCollectionService songCollectionService;
  private final @NonNull Label statusLabel = new Label("");

  private final @NonNull TableRenderer<SongCollection> tableRenderer =
      new TableRenderer<>(col -> List.of(col.getName()), "Collection");

  /**
   * Create a new album collection picker window.
   *
   * @param screenManager The screen manager.
   * @param user The logged in user.
   * @param albumId The ID of the album to add.
   * @param albumName The name of the album to add.
   * @param songCollectionService The song collection service.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public AlbumCollectionPickerWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User user,
      int albumId,
      @NonNull String albumName,
      @NonNull SongCollectionService songCollectionService) {
    super("Add Album to Collection", screenManager);
    this.user = user;
    // build a minimal Album — releaseDate not needed here so use epoch
    this.album = new Album(albumId, albumName, new Timestamp(0));
    this.songCollectionService = songCollectionService;
    this.tableRenderer.setOnEnter(this::handleAdd);
    this.loadCollections();
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(new Label("Adding album: " + this.album.getAlbumName()));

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

  /** Handle adding the album to the selected collection. */
  private void handleAdd() {
    this.tableRenderer
        .getSelectedItem()
        .ifPresentOrElse(
            col -> {
              try {
                boolean added = this.songCollectionService.addAlbum(col, this.album);
                if (!added) {
                  this.statusLabel.setText("No new songs to add from this album.");
                  this.refresh();
                } else {
                  this.getScreenManager().pop();
                }
              } catch (DatabaseErrorException e) {
                this.statusLabel.setText("Error adding album: " + e.getMessage());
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
