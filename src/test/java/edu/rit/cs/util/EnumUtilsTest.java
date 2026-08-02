package edu.rit.cs.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link EnumUtils}.
 *
 * @author Gavin Borne
 */
public class EnumUtilsTest {
  enum TestEnum {
    VALUE,
    ANOTHER_VALUE,
    __;
  }

  @Nested
  class Constructor {
    @Test
    public void constructor_utilityClass_throwsIllegalStateException() throws Exception {
      java.lang.reflect.Constructor<EnumUtils> constructor =
          EnumUtils.class.getDeclaredConstructor();
      constructor.setAccessible(true);
      InvocationTargetException ex =
          assertThrows(InvocationTargetException.class, () -> constructor.newInstance());
      assertInstanceOf(IllegalStateException.class, ex.getCause());
    }
  }

  @Nested
  class ToTitleCase {
    @Test
    public void toTitleCase_singleWordName_returnsTitleCaseName() {
      assertEquals(EnumUtils.toTitleCase(TestEnum.VALUE), "Value");
    }

    @Test
    public void toTitleCase_multipleWordName_returnsTitleCaseName() {
      assertEquals(EnumUtils.toTitleCase(TestEnum.ANOTHER_VALUE), "Another Value");
    }

    @Test
    public void toTitleCase_underscoreName_returnsTitleCaseName() {
      assertEquals(EnumUtils.toTitleCase(TestEnum.__), "");
    }

    @Test
    public void toTitleCase_null_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> EnumUtils.toTitleCase(null));
    }
  }
}
