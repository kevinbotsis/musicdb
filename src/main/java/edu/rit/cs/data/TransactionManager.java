package edu.rit.cs.data;

import edu.rit.cs.errors.DatabaseErrorException;
import java.util.concurrent.Callable;
import lombok.NonNull;

/**
 * An interface for running work inside a database transaction.
 *
 * @author Gavin Borne
 */
public interface TransactionManager {
  /**
   * Run the given work inside a single transaction, rolling back on failure.
   *
   * @param work The work to run.
   * @param <T> The return type of the work.
   * @return The result of the work.
   * @throws DatabaseErrorException If the transaction fails.
   */
  <T> T runAsSingleTransaction(@NonNull Callable<T> work) throws DatabaseErrorException;

  /**
   * Run the given work inside a single transaction, rolling back on failure.
   *
   * @param work The work to run.
   * @throws DatabaseErrorException If the transaction fails.
   */
  default void runAsSingleTransaction(@NonNull Runnable work) throws DatabaseErrorException {
    this.runAsSingleTransaction(
        () -> {
          work.run();
          return null;
        });
  }
}
