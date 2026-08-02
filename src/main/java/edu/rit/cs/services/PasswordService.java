package edu.rit.cs.services;

import lombok.NonNull;

/**
 * Utility class for hashing passwords.
 *
 * @author Gavin Borne
 */
public final class PasswordService extends AppService {
  /**
   * Constructor to prevent instantiation.
   *
   * @throws IllegalStateException Always.
   */
  private PasswordService() throws IllegalStateException {
    throw new IllegalStateException("Password is a utility class and cannot be instantiated.");
  }

  /**
   * Hashes the given password.
   *
   * @param password The password to hash.
   * @return The hashed password.
   */
  public static @NonNull String hash(@NonNull String password) {
    return com.password4j.Password.hash(password).withBcrypt().getResult();
  }

  /**
   * Checks if the given password matches the given hash.
   *
   * @param password The password to check.
   * @param hash The hash to check.
   * @return True if the password matches the hash, false otherwise.
   */
  public static boolean verify(@NonNull String password, @NonNull String hash) {
    return com.password4j.Password.check(password, hash).withBcrypt();
  }
}
