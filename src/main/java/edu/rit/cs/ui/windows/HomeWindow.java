package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.ComboBox;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.SortDirection;
import edu.rit.cs.model.song.SongSearchType;
import edu.rit.cs.model.user.User;
import edu.rit.cs.services.AuthService;
import edu.rit.cs.services.GenreService;
import edu.rit.cs.services.SearchService;
import edu.rit.cs.services.SongCollectionService;
import edu.rit.cs.services.SongService;
import edu.rit.cs.services.UserService;
import edu.rit.cs.ui.BaseWindow;
import edu.rit.cs.ui.FormBuilder;
import edu.rit.cs.ui.ScreenManager;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.NonNull;

/**
 * Home screen.
 *
 * @author Gavin Borne
 */
public class HomeWindow extends BaseWindow {
  private final @NonNull User user;

  private final @NonNull AuthService authService;
  private final @NonNull SearchService searchService;
  private final @NonNull SongService songService;
  private final @NonNull SongCollectionService songCollectionService;
  private final @NonNull UserService userService;
  private final @NonNull GenreService genreService;

  private final @NonNull TextBox songSearchBox = new TextBox();
  private final @NonNull ComboBox<SongSearchType> songSearchTypeComboBox =
      new ComboBox<>(SongSearchType.values());
  private final @NonNull ComboBox<SortDirection> sortDirectionComboBox =
      new ComboBox<>(SortDirection.values());
  private final @NonNull Label songSearchStatusLabel = new Label("");

  private final @NonNull TextBox userSearchBox = new TextBox();

  /**
   * Create a new home window.
   *
   * @param screenManager The screen manager.
   * @param user The logged in user.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public HomeWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User user,
      @NonNull AuthService authService,
      @NonNull SearchService searchService,
      @NonNull SongService songService,
      @NonNull SongCollectionService songCollectionService,
      @NonNull UserService userService,
      @NonNull GenreService genreService) {
    super("Home", screenManager);
    this.user = user;
    this.authService = authService;
    this.searchService = searchService;
    this.songService = songService;
    this.songCollectionService = songCollectionService;
    this.userService = userService;
    this.genreService = genreService;
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(new Label("Welcome, " + this.user.getUsername() + "!"));

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder()
            .addField("Song Search: ", this.songSearchBox)
            .addField("Search By: ", this.songSearchTypeComboBox)
            .addField("Sort By: ", this.sortDirectionComboBox)
            .addButton("Search", this::handleSongSearch)
            .build());
    panel.addComponent(this.songSearchStatusLabel);

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder()
            .addField("User Search: ", this.userSearchBox)
            .addButton("Search", this::handleUserSearch)
            .build());

    panel.addComponent(new EmptySpace());

    panel.addComponent(
        new FormBuilder().addButton("View Song Collections", this::handleSongCollections).build());

    panel.addComponent(new EmptySpace());

    panel.addComponent(new FormBuilder().addButton("Log Out", this::handleLogOut).build());
    return panel;
  }

  /** Handle song search. */
  private void handleSongSearch() {
    if (this.songSearchBox.getText().isEmpty()) {
      this.songSearchStatusLabel.setText("Please enter a search term.");
      return;
    }
    this.songSearchStatusLabel.setText("");

    ScreenManager screenManager = this.getScreenManager();
    try {
      screenManager.push(
          new SongSearchResultsWindow(
              screenManager,
              this.user,
              this.searchService.searchSongs(
                  this.songSearchBox.getText(),
                  this.songSearchTypeComboBox.getSelectedItem(),
                  this.user.getUsername(),
                  this.sortDirectionComboBox.getSelectedItem() == SortDirection.ASCENDING),
              this.songSearchBox.getText(),
              this.songSearchTypeComboBox.getSelectedItem(),
              this.sortDirectionComboBox.getSelectedItem(),
              this.searchService,
              this.songService,
              this.songCollectionService,
              this.genreService));
    } catch (DatabaseErrorException e) {
      this.songSearchStatusLabel.setText(e.getMessage());
    }
  }

  /** Handle user search. */
  private void handleUserSearch() {
    if (this.userSearchBox.getText().isEmpty()) {
      this.songSearchStatusLabel.setText("Please enter an email to search.");
      return;
    }
    ScreenManager screenManager = this.getScreenManager();
    screenManager.push(new UserSearchResultsWindow(screenManager, this.user, this.userService));
  }

  /** Handle viewing song collections. */
  private void handleSongCollections() {
    ScreenManager screenManager = this.getScreenManager();
    screenManager.push(
        new CollectionsWindow(
            screenManager, this.user, this.songCollectionService, this.songService));
  }

  /** Handle logging out. */
  private void handleLogOut() {
    ScreenManager screenManager = this.getScreenManager();
    screenManager.replace(
        new LoginWindow(
            screenManager,
            this.authService,
            this.searchService,
            this.songService,
            this.songCollectionService,
            this.userService,
            this.genreService));
  }
}
