package edu.rit.cs.data.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import lombok.NonNull;

/**
 * A factory for creating database connections using the DriverManager.
 *
 * @author Gavin Borne
 */
public final class DriverManagerConnectionFactory implements ConnectionFactory {
  @Override
  public Connection createConnection(@NonNull String url, @NonNull Properties props)
      throws SQLException {
    return DriverManager.getConnection(url, props);
  }
}
