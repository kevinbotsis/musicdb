package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.songcollection.SongCollection;
import edu.rit.cs.model.user.User;
import edu.rit.cs.services.SongCollectionService;
import edu.rit.cs.services.SongService;
import edu.rit.cs.ui.BaseWindow;
import edu.rit.cs.ui.FormBuilder;
import edu.rit.cs.ui.ScreenManager;
import edu.rit.cs.ui.TableRenderer;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Optional;
import lombok.NonNull;

/**
 * Collections screen. Shows the user's song collections and allows them to create, rename, delete,
 * and open collections.
 *
 * @author Gavin Borne
 */
public class CollectionsWindow extends BaseWindow {
  private final @NonNull User user;

  private final @NonNull SongCollectionService songCollectionService;
  private final @NonNull SongService songService;

  private final @NonNull TextBox newCollectionBox = new TextBox();
  private final @NonNull Label statusLabel = new Label("");

  private final @NonNull TableRenderer<CollectionRow> tableRenderer =
      new TableRenderer<>(
          row -> List.of(row.name(), String.valueOf(row.songCount()), row.totalMinutes() + " min"),
          "Name",
          "Songs",
          "Duration");

  /**
   * Create a new collections window.
   *
   * @param screenManager The screen manager.
   * @param user The logged in user.
   * @param songCollectionService The song collection service.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes that cannot be copied")
  public CollectionsWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User user,
      @NonNull SongCollectionService songCollectionService,
      @NonNull SongService songService) {
    super("My Collections", screenManager);
    this.user = user;
    this.songCollectionService = songCollectionService;
    this.songService = songService;
    this.tableRenderer.setOnEnter(this::handleOpenActions);
    this.loadCollections();
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(this.tableRenderer.getTable());
    panel.addComponent(this.statusLabel);

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder()
            .addField("New Collection: ", this.newCollectionBox)
            .addButton("Create", this::handleCreate)
            .build());

    panel.addComponent(new EmptySpace());

    panel.addComponent(new FormBuilder().addButton("Back", this::handleBack).build());

    return panel;
  }

  /** Load collections from the service and update the table. */
  private void loadCollections() {
    try {
      List<String> names =
          this.songCollectionService.getSongCollectionNames(this.user.getUsername());
      List<CollectionRow> rows =
          names.stream()
              .map(
                  name -> {
                    try {
                      SongCollection col =
                          this.songCollectionService
                              .getSongCollection(this.user.getUsername(), name)
                              .orElseThrow();
                      int count = this.songCollectionService.getSongCollectionLength(col);
                      int minutes = this.songCollectionService.getTotalPlayTime(col);
                      return new CollectionRow(name, count, minutes);
                    } catch (DatabaseErrorException e) {
                      return new CollectionRow(name, 0, 0);
                    }
                  })
              .toList();
      this.tableRenderer.setData(rows);
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error loading collections: " + e.getMessage());
    }
  }

  /** Handle creating a new collection. */
  private void handleCreate() {
    String name = this.newCollectionBox.getText().trim();
    if (name.isBlank()) {
      this.statusLabel.setText("Please enter a collection name.");
      this.refresh();
      return;
    }
    try {
      boolean created =
          this.songCollectionService.createSongCollection(this.user.getUsername(), name);
      if (!created) {
        this.statusLabel.setText("A collection with that name already exists.");
      } else {
        this.newCollectionBox.setText("");
        this.statusLabel.setText("Collection \"" + name + "\" created.");
        this.loadCollections();
      }
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error creating collection: " + e.getMessage());
    }
    this.refresh();
  }

  /** Handle opening the selected collection. */
  private void handleOpenActions() {
    this.tableRenderer
        .getSelectedItem()
        .ifPresentOrElse(
            row -> {
              try {
                Optional<SongCollection> maybeCol =
                    this.songCollectionService.getSongCollection(
                        this.user.getUsername(), row.name());
                if (maybeCol.isEmpty()) {
                  this.statusLabel.setText("Collection not found — try refreshing.");
                  this.refresh();
                  return;
                }
                ScreenManager sm = this.getScreenManager();
                sm.push(
                    new CollectionActionsWindow(
                        sm,
                        this.user,
                        maybeCol.get(),
                        this.songCollectionService,
                        this.songService,
                        this::loadCollections));
              } catch (DatabaseErrorException e) {
                this.statusLabel.setText("Error: " + e.getMessage());
                this.refresh();
              }
            },
            () -> {
              this.statusLabel.setText("Please select a collection first.");
              this.refresh();
            });
  }

  /** Handle going back. */
  private void handleBack() {
    this.getScreenManager().pop();
  }

  /**
   * A row in the collections table.
   *
   * @param name The name of the collection.
   * @param songCount The number of songs in the collection.
   * @param totalMinutes The total playtime in minutes.
   */
  private record CollectionRow(String name, int songCount, int totalMinutes) {}
}
