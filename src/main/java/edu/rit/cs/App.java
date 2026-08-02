package edu.rit.cs;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import edu.rit.cs.data.Starbug;
import edu.rit.cs.data.daos.follow.FollowDao;
import edu.rit.cs.data.daos.genre.GenreDao;
import edu.rit.cs.data.daos.listen.ListenDao;
import edu.rit.cs.data.daos.rating.RatingDao;
import edu.rit.cs.data.daos.search.SearchDao;
import edu.rit.cs.data.daos.song.SongDao;
import edu.rit.cs.data.daos.songcollection.CollectionAddDao;
import edu.rit.cs.data.daos.songcollection.SongCollectionDao;
import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.services.AuthService;
import edu.rit.cs.services.GenreService;
import edu.rit.cs.services.SearchService;
import edu.rit.cs.services.SongCollectionService;
import edu.rit.cs.services.SongService;
import edu.rit.cs.services.UserService;
import edu.rit.cs.ui.ScreenManager;
import edu.rit.cs.ui.windows.LaunchErrorWindow;
import edu.rit.cs.ui.windows.LoginWindow;
import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import lombok.NonNull;

/**
 * Entrypoint class for the musicdb application.
 *
 * <p>Run the program using {@code mvn compile exec:exec}.
 *
 * @author Gavin Borne
 */
public class App {
  /** The path to the log file. */
  private static final @NonNull String LOG_PATH = "logs.log";

  private static Logger appLogger;

  /**
   * Setup the logging for the application.
   *
   * <p>Logging handlers are inherited by children loggers, and since this class is the highest in
   * the project hierarchy, that means any handlers specified here will be applied to all loggers.
   * For example, the output file for logs is only specified here, and all loggers in the program
   * will use it.
   *
   * @throws IOException If the log file could not be created/accessed.
   */
  private static void setUpLogging() throws IOException {
    FileHandler fileHandler =
        new FileHandler(LOG_PATH, false); // keep append=false for fresh logs every session
    fileHandler.setFormatter(new SimpleFormatter());

    App.appLogger = Logger.getLogger("edu.rit.cs");
    App.appLogger.addHandler(fileHandler);
    App.appLogger.setUseParentHandlers(false); // don't send logs to console

    // suppress root logger console output
    Logger rootLogger = Logger.getLogger("");
    for (Handler handler : rootLogger.getHandlers()) {
      rootLogger.removeHandler(handler);
    }
    rootLogger.addHandler(fileHandler);
  }

  /**
   * Sets up the connection to the Starbug database.
   *
   * @return The new starbug object to obtain the connection from.
   * @throws DatabaseErrorException If there is an error connecting to the database.
   */
  private static @NonNull Starbug setUpStarbug() throws DatabaseErrorException {
    Starbug starbug = new Starbug();
    starbug.connect();
    return starbug;
  }

  /**
   * Sets up the GUI for the application.
   *
   * @return The new screen object.
   * @throws IOException If there is an error creating the GUI.
   */
  private static @NonNull Screen initializeScreen() throws IOException {
    DefaultTerminalFactory factory =
        new DefaultTerminalFactory()
            .setForceTextTerminal(false) // allow GUI terminal
            .setInitialTerminalSize(new TerminalSize(180, 60))
            .setTerminalEmulatorTitle("MusicDB");
    Screen screen = factory.createScreen();
    screen.startScreen();
    return screen;
  }

  /**
   * Displays the error GUI.
   *
   * @param userErrorMessage A user-friendly error message.
   * @param developerErrorMessage A developer-friendly error message.
   * @throws IOException If there is an error creating the GUI.
   */
  private static void displayErrorGui(
      @NonNull String userErrorMessage, @NonNull String developerErrorMessage) throws IOException {
    Screen screen = App.initializeScreen();
    MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);
    ScreenManager screenManager = ScreenManager.newScreenManager(gui);
    try {
      screenManager.push(
          new LaunchErrorWindow(screenManager, userErrorMessage, developerErrorMessage));
    } finally {
      screen.stopScreen();
    }
  }

  /**
   * Runs the mainloop for the application.
   *
   * @param starbug The database object.
   * @param authService The authentication service.
   * @param searchService The search service.
   * @param songService The song service.
   * @param songCollectionService The song collection service.
   * @param userService The user service.
   * @param genreService The genre service.
   * @throws IOException If there is an error creating the GUI.
   */
  private static void mainloop(
      @NonNull Starbug starbug,
      @NonNull AuthService authService,
      @NonNull SearchService searchService,
      @NonNull SongService songService,
      @NonNull SongCollectionService songCollectionService,
      @NonNull UserService userService,
      @NonNull GenreService genreService)
      throws IOException {
    Screen screen = App.initializeScreen();
    MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);
    ScreenManager screenManager = ScreenManager.newScreenManager(gui);
    try {
      screenManager.push(
          new LoginWindow(
              screenManager,
              authService,
              searchService,
              songService,
              songCollectionService,
              userService,
              genreService));
    } finally {
      screen.stopScreen();
      starbug.close();
    }
  }

  /**
   * The main entrypoint for the musicdb application.
   *
   * @param args The command line arguments.
   * @throws IOException If there is an error creating the GUI.
   */
  public static void main(String[] args) throws IOException {

    try {
      App.setUpLogging();
    } catch (IOException e) {
      displayErrorGui(
          "There was an error launching the application. Please try again.",
          e.getLocalizedMessage());
      return;
    }

    // starbug my beloved
    Starbug starbug;
    try {
      starbug = App.setUpStarbug();
    } catch (DatabaseErrorException e) {
      displayErrorGui(
          "There was an error connecting to the database. Please try again.", e.getMessage());
      return;
    }

    // DAOs
    UserDao userDao;
    SearchDao searchDao;
    SongDao songDao;
    ListenDao listenDao;
    RatingDao ratingDao;
    SongCollectionDao songCollectionDao;
    CollectionAddDao collectionAddDao;
    FollowDao followDao;
    GenreDao genreDao;
    try {
      userDao = starbug.getUserDao();
      searchDao = starbug.getSearchDao();
      songDao = starbug.getSongDao();
      listenDao = starbug.getListenDao(userDao);
      ratingDao = starbug.getRatingDao();
      songCollectionDao = starbug.getSongCollectionDao();
      collectionAddDao = starbug.getCollectionAddDao(songCollectionDao);
      followDao = starbug.getFollowDao(userDao);
      genreDao = starbug.getGenreDao();
    } catch (DatabaseErrorException e) {
      displayErrorGui(
          "There was an error connecting to the database. Please try again.", e.getMessage());
      return;
    }

    // services
    AuthService authService = new AuthService(userDao);
    SearchService searchService = new SearchService(searchDao);
    SongService songService = new SongService(songDao, listenDao, ratingDao);
    SongCollectionService songCollectionService =
        new SongCollectionService(songCollectionDao, collectionAddDao);
    UserService userService = new UserService(followDao);
    GenreService genreService = new GenreService(genreDao);

    mainloop(
        starbug,
        authService,
        searchService,
        songService,
        songCollectionService,
        userService,
        genreService);
  }
}
