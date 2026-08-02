package edu.rit.cs.data.ssh;

import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import lombok.NonNull;

/**
 * A factory for creating SSH sessions with JSch.
 *
 * @author Gavin Borne
 */
public final class JschSessionFactory implements SessionFactory {
  private final @NonNull JSch jsch = new JSch();

  @Override
  public Session createSession(@NonNull String user, @NonNull String host, int port)
      throws JSchException {
    return jsch.getSession(user, host, port);
  }
}
