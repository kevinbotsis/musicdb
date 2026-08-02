package edu.rit.cs.model;

import edu.rit.cs.util.EnumUtils;

/**
 * Enumeration of sort directions.
 *
 * @author Gavin Borne
 */
public enum SortDirection {
  ASCENDING,
  DESCENDING;

  @Override
  public String toString() {
    return EnumUtils.toTitleCase(this);
  }
}
