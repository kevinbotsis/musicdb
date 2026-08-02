package edu.rit.cs.util;

/**
 * Utility class for working with time strings.
 *
 * @author Gavin Borne
 */
public final class TimeStringUtils {
  /**
   * Private constructor to prevent instantiation.
   *
   * @throws IllegalStateException Always.
   */
  private TimeStringUtils() throws IllegalStateException {
    throw new IllegalStateException(
        "TimeStringUtils is a utility class and cannot be instantiated.");
  }

  /**
   * Convert seconds to a string in the format "mm:ss".
   *
   * @param seconds The number of seconds.
   * @return The string representation of the time.
   */
  public static String secondsToTimeString(int seconds) {
    int minutes = seconds / 60;
    int remainingSeconds = seconds % 60;
    return String.format("%02d:%02d", minutes, remainingSeconds);
  }
}
