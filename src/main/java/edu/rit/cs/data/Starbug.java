package edu.rit.cs.data;

import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import edu.rit.cs.data.connection.ConnectionFactory;
import edu.rit.cs.data.connection.DriverManagerConnectionFactory;
import edu.rit.cs.data.daos.follow.FollowDao;
import edu.rit.cs.data.daos.follow.StarbugFollowDao;
import edu.rit.cs.data.daos.genre.GenreDao;
import edu.rit.cs.data.daos.genre.StarbugGenreDao;
import edu.rit.cs.data.daos.listen.ListenDao;
import edu.rit.cs.data.daos.listen.StarbugListenDao;
import edu.rit.cs.data.daos.rating.RatingDao;
import edu.rit.cs.data.daos.rating.StarbugRatingDao;
import edu.rit.cs.data.daos.search.SearchDao;
import edu.rit.cs.data.daos.search.StarbugSearchDao;
import edu.rit.cs.data.daos.song.SongDao;
import edu.rit.cs.data.daos.song.StarbugSongDao;
import edu.rit.cs.data.daos.songcollection.CollectionAddDao;
import edu.rit.cs.data.daos.songcollection.SongCollectionDao;
import edu.rit.cs.data.daos.songcollection.StarbugCollectionAddDao;
import edu.rit.cs.data.daos.songcollection.StarbugSongCollectionDao;
import edu.rit.cs.data.daos.user.StarbugUserDao;
import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.data.ssh.JschSessionFactory;
import edu.rit.cs.data.ssh.SessionFactory;
import edu.rit.cs.errors.DatabaseErrorException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.AbstractMap.SimpleEntry;
import java.util.Properties;
import java.util.concurrent.Callable;
import java.util.logging.Logger;
import lombok.NonNull;

/**
 * A connection to RIT's Starbug Postgres database.
 *
 * @author Gavin Borne
 */
public final class Starbug implements TransactionManager {
  private static final int L_PORT = 5432;
  private static final @NonNull String R_HOST = "starbug.cs.rit.edu";
  private static final int R_PORT = 5432;
  private static final @NonNull String DB_NAME = "p32002_25";

  private static final @NonNull String ENV_PATH = "src/main/resources/.env";
  private static final @NonNull Logger LOGGER = Logger.getLogger(Starbug.class.getName());

  private Connection connection;
  private Session session;
  private final SessionFactory sessionFactory;
  private final ConnectionFactory connectionFactory;

  /** Construct a new Starbug representation. */
  public Starbug() {
    this(new JschSessionFactory(), new DriverManagerConnectionFactory());
  }

  /**
   * Connect to the database.
   *
   * @throws DatabaseErrorException If there is an error connecting to the database.
   */
  public @NonNull Connection connect() throws DatabaseErrorException {
    return this.connect(Paths.get(ENV_PATH));
  }

  /**
   * Connect to the database.
   *
   * @param envPath The path to the .env file.
   * @return The connection to the database.
   * @throws DatabaseErrorException If there is an error connecting to the database.
   */
  protected @NonNull Connection connect(@NonNull Path envPath) throws DatabaseErrorException {
    try {
      Properties config = new Properties();
      config.put("StrictHostKeyChecking", "no");

      SimpleEntry<String, String> credentials = getCredentials(envPath);
      String user = credentials.getKey();
      String password = credentials.getValue();
      if (user == null) {
        throw new IOException("Missing USERNAME in .env file");
      }

      if (password == null) {
        throw new IOException("Missing PASSWORD in .env file");
      }

      this.session = this.sessionFactory.createSession(user, R_HOST, 22);
      this.session.setPassword(password);
      this.session.setConfig(config);
      this.session.setConfig("PreferredAuthentications", "publicKey,keyboard-interactive,password");
      this.session.connect();
      LOGGER.info("Connected to database session");

      int assignedPort = this.session.setPortForwardingL(L_PORT, "127.0.0.1", R_PORT);
      LOGGER.info("Port forwarded to " + assignedPort);

      String url = "jdbc:postgresql://127.0.0.1:" + assignedPort + "/" + DB_NAME;
      LOGGER.info("Database URL: " + url);

      Properties props = new Properties();
      props.put("user", user);
      props.put("password", password);

      this.connection = this.connectionFactory.createConnection(url, props);
      try (Statement stmt = this.connection.createStatement()) {
        // note from Gavin:
        // this disables parallel query execution,
        // because RIT's DB permissions are finnicky which caused issues with the SSH tunnel,
        // leading to parallel workers throwing DB errors
        stmt.execute("SET max_parallel_workers_per_gather = 0");
      }
      LOGGER.info("Connected to database");
    } catch (JSchException | IOException | SQLException e) {
      LOGGER.severe(e.getLocalizedMessage());
      this.close(); // clean up
      throw new DatabaseErrorException(
          "Error connecting to database: " + e.getLocalizedMessage(), e);
    }

    return this.connection;
  }

  /** Close the connection to the database. */
  public void close() {
    if (this.connection != null) {
      try {
        // nested if here because isClosed() can throw an SQLException
        if (!this.connection.isClosed()) {
          this.connection.close();
          LOGGER.info("Connection closed");
        }
      } catch (Exception e) {
        LOGGER.severe(e.getLocalizedMessage());
      }
    }
    if (this.session != null && this.session.isConnected()) {
      this.session.disconnect();
      LOGGER.info("Session disconnected");
    }
  }

  /**
   * {@inheritDoc}
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   */
  @Override
  public <T> T runAsSingleTransaction(@NonNull Callable<T> work) throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    try {
      this.connection.setAutoCommit(false);
      T result = work.call();
      this.connection.commit();
      return result;
    } catch (Exception e) {
      try {
        this.connection.rollback();
      } catch (SQLException ex) {
        LOGGER.severe(ex.getLocalizedMessage());
      }
      throw new DatabaseErrorException("Error running transaction: " + e.getLocalizedMessage(), e);
    } finally {
      try {
        this.connection.setAutoCommit(true);
      } catch (SQLException e) {
        LOGGER.severe(e.getLocalizedMessage());
      }
    }
  }

  /**
   * Create a new StarbugUserDao with this connection.
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   *
   * @return A new StarbugUserDao.
   * @throws DatabaseErrorException If the database is not connected.
   */
  public @NonNull UserDao getUserDao() throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    return new StarbugUserDao(this.connection);
  }

  /**
   * Create a new StarbugSearchDao with this connection.
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   *
   * @return A new StarbugSearchDao.
   * @throws DatabaseErrorException If the database is not connected.
   */
  public @NonNull SearchDao getSearchDao() throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    return new StarbugSearchDao(this.connection);
  }

  /**
   * Create a new StarbugSongDao with this connection.
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   *
   * @return A new StarbugSongDao.
   * @throws DatabaseErrorException If the database is not connected.
   */
  public @NonNull SongDao getSongDao() throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    return new StarbugSongDao(this.connection);
  }

  /**
   * Create a new StarbugListenDao with this connection.
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   *
   * @param userDao The UserDao to use.
   * @return A new StarbugListenDao.
   * @throws DatabaseErrorException If the database is not connected.
   */
  public @NonNull ListenDao getListenDao(@NonNull UserDao userDao) throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    return new StarbugListenDao(this.connection, userDao);
  }

  /**
   * Create a new StarbugRatingDao with this connection.
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   *
   * @return A new StarbugRatingDao.
   * @throws DatabaseErrorException If the database is not connected.
   */
  public @NonNull RatingDao getRatingDao() throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    return new StarbugRatingDao(this.connection);
  }

  /**
   * Create a new StarbugSongCollectionDao with this connection.
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   *
   * @return A new StarbugSongCollectionDao.
   * @throws DatabaseErrorException If the database is not connected.
   */
  public @NonNull SongCollectionDao getSongCollectionDao() throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    return new StarbugSongCollectionDao(this.connection);
  }

  /**
   * Create a new StarbugCollectionAddDao with this connection.
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   *
   * @param songCollectionDao The SongCollectionDao to use.
   * @return A new StarbugCollectionAddDao.
   * @throws DatabaseErrorException If the database is not connected.
   */
  public @NonNull CollectionAddDao getCollectionAddDao(@NonNull SongCollectionDao songCollectionDao)
      throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    return new StarbugCollectionAddDao(this.connection, songCollectionDao);
  }

  /**
   * Create a new StarbugFollowDao with this connection.
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   *
   * @param userDao The UserDao to use.
   * @return A new StarbugFollowDao.
   * @throws DatabaseErrorException If the database is not connected.
   */
  public @NonNull FollowDao getFollowDao(@NonNull UserDao userDao) throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    return new StarbugFollowDao(this.connection, userDao);
  }

  /**
   * Create a new StarbugGenreDao with this connection.
   *
   * <p>{@link Starbug#connect()} must be called before using this method.
   *
   * @return A new StarbugGenreDao.
   * @throws DatabaseErrorException If the database is not connected.
   */
  public @NonNull GenreDao getGenreDao() throws DatabaseErrorException {
    if (this.connection == null) {
      throw new DatabaseErrorException("Not connected to database");
    }

    return new StarbugGenreDao(this.connection);
  }

  /**
   * Get the username and password from the .env file. This method is protected to allow for
   * testing, but generally should be treated as private.
   *
   * @param envPath The path to the .env file.
   * @return The username and password from the .env file.
   * @throws IOException If there is an error reading from the .env file.
   */
  protected static SimpleEntry<String, String> getCredentials(@NonNull Path envPath)
      throws IOException {
    if (!Files.exists(envPath)) {
      throw new IOException(".env file not found at " + envPath);
    }

    String user = null;
    String password = null;
    try (BufferedReader reader =
        new BufferedReader(new FileReader(envPath.toFile(), StandardCharsets.UTF_8))) {
      String line;
      while ((line = reader.readLine()) != null) {
        String[] parts = line.split("=", 2);
        if (parts[0].equals("USERNAME")) {
          user = parts[1];
        } else if (parts[0].equals("PASSWORD")) {
          password = parts[1];
        }
      }
    } catch (IOException e) {
      throw new IOException("Error reading from .env file at " + envPath, e);
    }

    return new SimpleEntry<>(user, password);
  }

  /**
   * Package-private constructor to initialize factories and for testing.
   *
   * @param sessionFactory The factory for creating SSH sessions.
   * @param connectionFactory The factory for creating database connections.
   */
  Starbug(@NonNull SessionFactory sessionFactory, @NonNull ConnectionFactory connectionFactory) {
    this.sessionFactory = sessionFactory;
    this.connectionFactory = connectionFactory;
  }

  /**
   * Package-private constructor that directly takes a (mock) connection for testing.
   *
   * @param conn The (mock) connection to the database.
   */
  Starbug(@NonNull Connection conn) {
    this.connection = conn;
    this.sessionFactory = null;
    this.connectionFactory = null;
  }
}
