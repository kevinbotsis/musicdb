package edu.rit.cs.services;

/**
 * Base class for all services.
 *
 * @author Gavin Borne
 */
abstract class AppService {
  /** Constructs an AppService. */
  protected AppService() {}

  /** Seals finalization to prevent finalizer attacks on partially-constructed instances. */
  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
