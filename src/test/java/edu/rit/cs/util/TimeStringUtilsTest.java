package edu.rit.cs.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link TimeStringUtils}.
 *
 * @author Gavin Borne
 */
public class TimeStringUtilsTest {

  @Nested
  class Constructor {
    @Test
    public void constructor_utilityClass_throwsIllegalStateException() throws Exception {
      java.lang.reflect.Constructor<TimeStringUtils> constructor =
          TimeStringUtils.class.getDeclaredConstructor();
      constructor.setAccessible(true);
      InvocationTargetException ex =
          assertThrows(InvocationTargetException.class, () -> constructor.newInstance());
      assertInstanceOf(IllegalStateException.class, ex.getCause());
    }
  }

  @Nested
  class SecondsToTimeString {
    @Test
    public void secondsToTimeString_zero_returnsZeroString() {
      assertEquals("00:00", TimeStringUtils.secondsToTimeString(0));
    }

    @Test
    public void secondsToTimeString_exactMinute_returnsMinutesAndZeroSeconds() {
      assertEquals("01:00", TimeStringUtils.secondsToTimeString(60));
    }

    @Test
    public void secondsToTimeString_mixedMinutesAndSeconds_returnsFormattedString() {
      assertEquals("01:30", TimeStringUtils.secondsToTimeString(90));
    }

    @Test
    public void secondsToTimeString_singleDigitSeconds_returnsPaddedSeconds() {
      assertEquals("02:05", TimeStringUtils.secondsToTimeString(125));
    }

    @Test
    public void secondsToTimeString_largeValue_returnsCorrectString() {
      // 3661 seconds = 61 minutes, 1 second
      assertEquals("61:01", TimeStringUtils.secondsToTimeString(3661));
    }

    @Test
    public void secondsToTimeString_lessThanMinute_returnsZeroMinutes() {
      assertEquals("00:45", TimeStringUtils.secondsToTimeString(45));
    }
  }
}
