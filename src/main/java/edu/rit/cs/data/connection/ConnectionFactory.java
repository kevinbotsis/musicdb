package edu.rit.cs.data.connection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import lombok.NonNull;

/**
 * A factory for creating database connections.
 *
 * @author Gavin Borne
 */
public interface ConnectionFactory {
  /**
   * Creates a new database connection.
   *
   * @param url The URL of the database.
   * @param props The connection properties.
   * @return The created connection.
   * @throws SQLException If there is an error creating the connection.
   */
  Connection createConnection(@NonNull String url, @NonNull Properties props) throws SQLException;
}
