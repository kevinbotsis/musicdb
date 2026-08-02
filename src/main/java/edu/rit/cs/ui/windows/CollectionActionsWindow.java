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
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.NonNull;

/**
 * Actions screen for a selected song collection. Allows opening, renaming, or deleting the
 * collection.
 *
 * @author Gavin Borne
 */
public class CollectionActionsWindow extends BaseWindow {
  private final @NonNull User user;
  private final @NonNull SongCollection collection;
  private final @NonNull SongCollectionService songCollectionService;
  private final @NonNull SongService songService;
  private final @NonNull Runnable onReturn;

  private final @NonNull TextBox renameBox = new TextBox();
  private final @NonNull Label statusLabel = new Label("");

  /**
   * Create a new collection actions window.
   *
   * @param screenManager The screen manager.
   * @param user The logged in user.
   * @param collection The selected collection.
   * @param songCollectionService The song collection service.
   * @param songService The song service.
   * @param onReturn Callback to run when returning to the collections list.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public CollectionActionsWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User user,
      @NonNull SongCollection collection,
      @NonNull SongCollectionService songCollectionService,
      @NonNull SongService songService,
      @NonNull Runnable onReturn) {
    super("\"" + collection.getName() + "\" Actions", screenManager);
    this.user = user;
    this.collection = collection;
    this.songCollectionService = songCollectionService;
    this.songService = songService;
    this.onReturn = onReturn;
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(new Label("Collection: " + this.collection.getName()));

    panel.addComponent(new EmptySpace());

    panel.addComponent(new FormBuilder().addButton("Open", this::handleOpen).build());

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder()
            .addField("Rename To: ", this.renameBox)
            .addButton("Rename", this::handleRename)
            .build());

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder()
            .addButton("Delete", this::handleDelete)
            .addButton("Back", this::handleBack)
            .build());

    panel.addComponent(this.statusLabel);

    return panel;
  }

  /** Open the collection detail screen. */
  private void handleOpen() {
    ScreenManager sm = this.getScreenManager();
    sm.push(
        new CollectionDetailWindow(
            sm, this.user, this.collection, this.songCollectionService, this.songService));
  }

  /** Rename the collection. */
  private void handleRename() {
    String newName = this.renameBox.getText().trim();
    if (newName.isBlank()) {
      this.statusLabel.setText("Please enter a new name.");
      this.refresh();
      return;
    }
    try {
      boolean renamed =
          this.songCollectionService.updateSongCollectionName(this.collection, newName);
      if (!renamed) {
        this.statusLabel.setText("Could not rename — name may already be taken.");
        this.refresh();
      } else {
        this.onReturn.run();
        this.getScreenManager().pop();
      }
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error renaming: " + e.getMessage());
      this.refresh();
    }
  }

  /** Delete the collection. */
  private void handleDelete() {
    try {
      this.songCollectionService.deleteSongCollection(this.collection);
      this.onReturn.run();
      this.getScreenManager().pop();
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error deleting: " + e.getMessage());
      this.refresh();
    }
  }

  /** Go back without doing anything. */
  private void handleBack() {
    this.getScreenManager().pop();
  }
}
