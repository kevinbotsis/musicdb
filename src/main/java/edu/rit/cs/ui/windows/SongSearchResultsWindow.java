package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.ComboBox;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.SortDirection;
import edu.rit.cs.model.song.SongSearch;
import edu.rit.cs.model.song.SongSearchType;
import edu.rit.cs.model.user.User;
import edu.rit.cs.services.GenreService;
import edu.rit.cs.services.SearchService;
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
 * Song search results screen.
 *
 * @author Gavin Borne
 */
public class SongSearchResultsWindow extends BaseWindow {
  private static final @NonNull String PADDING = "   ";

  private final @NonNull User user;

  private final @NonNull SearchService searchService;
  private final @NonNull SongService songService;
  private final @NonNull SongCollectionService songCollectionService;

  // add these here too to allow for re-search without going back to home
  private final @NonNull TextBox songSearchBox = new TextBox();
  private final @NonNull ComboBox<SongSearchType> songSearchTypeComboBox =
      new ComboBox<>(SongSearchType.values());
  private final @NonNull ComboBox<SortDirection> sortDirectionComboBox =
      new ComboBox<>(SortDirection.values());
  private final @NonNull Label searchStatusLabel = new Label("");
  private final @NonNull Label albumActionLabel = new Label("");
  private final @NonNull Label resultsLabel = new Label("");

  private final @NonNull TableRenderer<SongSearch> tableRenderer;

  /**
   * Create a new song search results window.
   *
   * @param screenManager The screen manager.
   * @param user The user who performed the search.
   * @param results The results of the search.
   * @param query The search query.
   * @param songSearchType The search type.
   * @param sortDirection The sort direction.
   * @param searchService The search service.
   * @param songService The song service.
   * @param songCollectionService The song collection service.
   * @param genreService The genre service.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public SongSearchResultsWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User user,
      @NonNull List<SongSearch> results,
      @NonNull String query,
      @NonNull SongSearchType songSearchType,
      @NonNull SortDirection sortDirection,
      @NonNull SearchService searchService,
      @NonNull SongService songService,
      @NonNull SongCollectionService songCollectionService,
      @NonNull GenreService genreService) {
    super("Song Search Results", screenManager);
    this.user = user;

    this.searchService = searchService;
    this.songService = songService;
    this.songCollectionService = songCollectionService;

    this.tableRenderer =
        new TableRenderer<>(
            ss ->
                List.of(
                    ss.getSong().getSongTitle() + PADDING,
                    ss.getArtistName() + PADDING,
                    ss.getAlbumName() + PADDING,
                    ss.getGenreName() + PADDING,
                    TimeStringUtils.secondsToTimeString(ss.getSong().getLength()) + PADDING,
                    ss.getSong().getReleaseDate().toString() + PADDING,
                    String.valueOf(ss.getListenCount())),
            "Title",
            "Artist",
            "Album",
            "Genre",
            "Length",
            "Release Date",
            "Plays");
    this.tableRenderer.setData(results);
    this.tableRenderer.setOnEnter(this::handleSelectSong);

    if (results.size() > 0) {
      this.resultsLabel.setText("Results: ");
      this.tableRenderer.getTable().takeFocus();
    } else {
      this.resultsLabel.setText("");
    }

    // start search interactables with existing search values
    this.songSearchBox.setText(query);
    this.songSearchTypeComboBox.setSelectedItem(songSearchType);
    this.sortDirectionComboBox.setSelectedItem(sortDirection);
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(
        new FormBuilder()
            .addField("Song Search: ", this.songSearchBox)
            .addField("Search By: ", this.songSearchTypeComboBox)
            .addField("Sort By: ", this.sortDirectionComboBox)
            .addButton("Search", this::handleSongSearch)
            .build());
    panel.addComponent(this.searchStatusLabel);

    panel.addComponent(new EmptySpace());

    panel.addComponent(this.resultsLabel);
    panel.addComponent(this.tableRenderer.getTable());
    panel.addComponent(new FormBuilder().addButton("Back to Home", this::handleBack).build());
    panel.addComponent(this.albumActionLabel);

    return panel;
  }

  /** Handle song search updates while staying on this window. */
  private void handleSongSearch() {
    if (this.songSearchBox.getText().isEmpty()) {
      this.searchStatusLabel.setText("Please enter a search term.");
      return;
    }
    this.searchStatusLabel.setText("");

    if (this.songSearchTypeComboBox.getSelectedItem() == SongSearchType.RELEASE_YEAR
        && !this.songSearchBox.getText().matches("\\d{4}")) {
      this.searchStatusLabel.setText("Please enter a valid year.");
      return;
    }

    List<SongSearch> results = null;
    try {
      results =
          this.searchService.searchSongs(
              this.songSearchBox.getText(),
              this.songSearchTypeComboBox.getSelectedItem(),
              this.user.getUsername(),
              this.sortDirectionComboBox.getSelectedItem() == SortDirection.ASCENDING);
      this.tableRenderer.setData(results);
      this.tableRenderer.getTable().takeFocus();
    } catch (DatabaseErrorException e) {
      this.searchStatusLabel.setText(e.getMessage());
    }

    if (results != null) {
      this.resultsLabel.setText("Results: ");
    } else {
      this.resultsLabel.setText("");
    }
    this.refresh();
  }

  /** Handle song selection. */
  private void handleSelectSong() {
    this.tableRenderer
        .getSelectedItem()
        .ifPresentOrElse(
            ss -> {
              ScreenManager screenManager = this.getScreenManager();
              screenManager.push(
                  new SongDetailWindow(
                      screenManager,
                      this.user,
                      ss.getSong(),
                      ss.getArtistName(),
                      ss.getAlbumId(),
                      ss.getAlbumName(),
                      this.songService,
                      this.songCollectionService));
            },
            () -> {
              this.searchStatusLabel.setText("Please select a song.");
              this.refresh();
            });
  }

  /** Go back to the home window. */
  private void handleBack() {
    this.getScreenManager().pop();
  }
}
