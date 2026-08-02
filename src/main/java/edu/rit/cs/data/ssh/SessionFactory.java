package edu.rit.cs.data.ssh;

import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import lombok.NonNull;

/**
 * A factory for creating SSH sessions.
 *
 * @author Gavin Borne
 */
public interface SessionFactory {
  /**
   * Creates a new SSH session.
   *
   * @param user The user to log in as.
   * @param host The host to connect to.
   * @param port The port to connect to.
   * @return The created session.
   * @throws JSchException If there is an error creating the session.
   */
  Session createSession(@NonNull String user, @NonNull String host, int port) throws JSchException;
}
