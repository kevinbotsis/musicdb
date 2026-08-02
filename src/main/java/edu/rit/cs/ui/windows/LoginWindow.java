package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.errors.InvalidUserException;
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
 * Login screen.
 *
 * @author Gavin Borne
 */
public class LoginWindow extends BaseWindow {
  private final @NonNull AuthService authService;
  private final @NonNull SearchService searchService;
  private final @NonNull SongService songService;
  private final @NonNull SongCollectionService songCollectionService;
  private final @NonNull UserService userService;
  private final @NonNull GenreService genreService;

  private final @NonNull TextBox usernameBox = new TextBox();
  private final @NonNull TextBox passwordBox = new TextBox();
  private final @NonNull Label feedbackLabel = new Label("");

  /**
   * Create a new login window.
   *
   * @param screenManager The screen manager.
   * @param authService The authentication service.
   * @param searchService The search service.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public LoginWindow(
      @NonNull ScreenManager screenManager,
      @NonNull AuthService authService,
      @NonNull SearchService searchService,
      @NonNull SongService songService,
      @NonNull SongCollectionService songCollectionService,
      @NonNull UserService userService,
      @NonNull GenreService genreService) {
    super("Login", screenManager);
    this.authService = authService;
    this.searchService = searchService;
    this.songService = songService;
    this.songCollectionService = songCollectionService;
    this.userService = userService;
    this.genreService = genreService;
  }

  @Override
  protected Panel buildLayout() {
    return new FormBuilder()
        .addField("Username:", this.usernameBox)
        .addHiddenField("Password:", this.passwordBox)
        .addSpace()
        .addButton("Log In", this::handleLogin)
        .addButton("Register", this::handleGoToRegister)
        .addSpace()
        .addLabel(this.feedbackLabel)
        .build();
  }

  /** Handle the login action. */
  private void handleLogin() {
    String username = this.usernameBox.getText().trim();
    String password = this.passwordBox.getText();

    if (username.isBlank() || password.isBlank()) {
      this.feedbackLabel.setText("Please enter a username and password.");
      this.refresh();
      return;
    }

    try {
      User user = authService.login(username, password);
      // clear sensitive input before navigating
      this.passwordBox.setText("");

      ScreenManager screenManager = this.getScreenManager();
      screenManager.replace(
          new HomeWindow(
              screenManager,
              user,
              this.authService,
              this.searchService,
              this.songService,
              this.songCollectionService,
              this.userService,
              this.genreService));
    } catch (InvalidUserException e) {
      this.feedbackLabel.setText(e.getMessage());
      this.refresh();
    } catch (DatabaseErrorException e) {
      this.feedbackLabel.setText("An internal error occurred. Please try again.");
      this.refresh();
    }
  }

  /** Handle the register action. */
  private void handleGoToRegister() {
    ScreenManager screenManager = this.getScreenManager();
    screenManager.push(new RegisterWindow(screenManager, this.authService));
  }
}
