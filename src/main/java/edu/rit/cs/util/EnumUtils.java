package edu.rit.cs.util;

import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.NonNull;

/**
 * Utility class for working with enums.
 *
 * @author Gavin Borne
 */
public final class EnumUtils {
  /**
   * Private constructor to prevent instantiation.
   *
   * @throws IllegalStateException Always.
   */
  private EnumUtils() throws IllegalStateException {
    throw new IllegalStateException("EnumUtils is a utility class and cannot be instantiated.");
  }

  /**
   * Convert an enum value to a title case name, replacing underscores with spaces.
   *
   * <p>Example: MyEnum.FOO_BAR -> "Foo Bar"
   *
   * @param enumeration The enum value.
   * @return The title case name of the enum value.
   */
  public static <T extends Enum<T>> String toTitleCase(@NonNull Enum<T> enumeration) {
    return Arrays.stream(enumeration.name().toLowerCase().split("_"))
        .map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1))
        .collect(Collectors.joining(" "));
  }
}
