package edu.rit.cs.model.user;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link UserValidator} class.
 *
 * @author Gavin Borne
 */
public class UserValidatorTest {
  @Nested
  class UsernameValidLength {
    @Test
    public void usernameValidLength_validLength_returnsTrue() {
      assertTrue(UserValidator.usernameValidLength("alice"));
    }

    @Test
    public void usernameValidLength_tooShort_returnsFalse() {
      assertFalse(UserValidator.usernameValidLength("ab"));
    }

    @Test
    public void usernameValidLength_tooLong_returnsFalse() {
      assertFalse(UserValidator.usernameValidLength("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"));
    }

    @Test
    public void usernameValidLength_null_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> UserValidator.usernameValidLength(null));
    }
  }

  @Nested
  class UsernameValidChars {
    @Test
    public void usernameValidChars_alphanumericUnderscore_returnsTrue() {
      assertTrue(UserValidator.usernameValidChars("alice_123"));
    }

    @Test
    public void usernameValidChars_specialChars_returnsFalse() {
      assertFalse(UserValidator.usernameValidChars("alice!@#"));
    }

    @Test
    public void usernameValidChars_null_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> UserValidator.usernameValidChars(null));
    }
  }

  @Nested
  class FirstNameValidLength {
    @Test
    public void firstNameValidLength_validLength_returnsTrue() {
      // arrange
      String firstName = "Ben";
      // assert
      assertTrue(UserValidator.firstNameValidLength(firstName));
    }

    @Test
    public void firstNameValidLength_invalidLength_returnsFalse() {
      // arrange
      String firstName = "";
      String firstName2 = "BenjaminBenjaminBenjaminBenjaminBenjaminBenjaminBenjamin";
      // assert
      assertFalse(UserValidator.firstNameValidLength(firstName));
      assertFalse(UserValidator.firstNameValidLength(firstName2));
    }

    @Test
    public void firstNameValidLength_null_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> UserValidator.firstNameValidLength(null));
    }
  }

  @Nested
  class LastNameValidLength {
    @Test
    public void lastNameValidLength_validLength_returnsTrue() {
      // arrange
      String lastName = "Wingerter";
      // assert
      assertTrue(UserValidator.lastNameValidLength(lastName));
    }

    @Test
    public void lastNameValidLength_invalidLength_returnsFalse() {
      // arrange
      String lastName = "";
      String lastName2 = "WingerterWingerterWingerterWingerterWingerterWingerterWingerter";
      // assert
      assertFalse(UserValidator.lastNameValidLength(lastName));
      assertFalse(UserValidator.lastNameValidLength(lastName2));
    }

    @Test
    public void lastNameValidLength_null_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> UserValidator.lastNameValidLength(null));
    }
  }

  @Nested
  class FirstNameValidChars {
    @Test
    public void firstNameValidChars_lettersOnly_returnsTrue() {
      assertTrue(UserValidator.firstNameValidChars("Alice"));
    }

    @Test
    public void firstNameValidChars_containsDigit_returnsFalse() {
      assertFalse(UserValidator.firstNameValidChars("Alice1"));
    }

    @Test
    public void firstNameValidChars_null_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> UserValidator.firstNameValidChars(null));
    }
  }

  @Nested
  class LastNameValidChars {
    @Test
    public void lastNameValidChars_lettersOnly_returnsTrue() {
      assertTrue(UserValidator.lastNameValidChars("Borne"));
    }

    @Test
    public void lastNameValidChars_containsDigit_returnsFalse() {
      assertFalse(UserValidator.lastNameValidChars("Borne1"));
    }

    @Test
    public void lastNameValidChars_null_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> UserValidator.lastNameValidChars(null));
    }
  }

  @Nested
  class EmailValid {
    @Test
    public void emailValid_validEmail_returnsTrue() {
      assertTrue(UserValidator.emailValid("alice@example.com"));
    }

    @Test
    public void emailValid_missingAtSign_returnsFalse() {
      assertFalse(UserValidator.emailValid("aliceexample.com"));
    }

    @Test
    public void emailValid_null_throwsNullPointerException() {
      assertThrows(NullPointerException.class, () -> UserValidator.emailValid(null));
    }
  }

  @Nested
  class PasswordIsNotEmpty {
    @Test
    public void passwordIsNotEmpty_nonEmptyPassword_returnsTrue() throws Exception {
      // arrange
      String password = "Password1!";
      // assert
      assertTrue(UserValidator.passwordIsNotEmpty(password));
    }

    @Test
    public void passwordIsNotEmpty_blankPassword_returnsFalse() throws Exception {
      // arrange
      String password = "    ";
      // assert
      assertFalse(UserValidator.passwordIsNotEmpty(password));
    }

    @Test
    public void passwordIsNotEmpty_nullPassword_throwsNullPointerException() throws Exception {
      // arrange
      String password = null;
      // assert
      assertThrows(NullPointerException.class, () -> UserValidator.passwordIsNotEmpty(password));
    }
  }

  @Nested
  class PasswordIsAtLeast8Chars {
    @Test
    public void passwordIsAtLeast8Chars_longEnoughPassword_returnsTrue() throws Exception {
      // arrange
      String password = "Password1!";
      // assert
      assertTrue(UserValidator.passwordIsAtLeast8Chars(password));
    }

    @Test
    public void passwordIsAtLeast8Chars_tooShortPassword_returnsFalse() throws Exception {
      // arrange
      String password = "Pass";
      // assert
      assertFalse(UserValidator.passwordIsAtLeast8Chars(password));
    }

    @Test
    public void passwordIsAtLeast8Chars_nullPassword_throwsNullPointerException() throws Exception {
      // arrange
      String password = null;
      // assert
      assertThrows(
          NullPointerException.class, () -> UserValidator.passwordIsAtLeast8Chars(password));
    }
  }

  @Nested
  class PasswordContainsUppercase {
    @Test
    public void passwordContainsUppercase_hasUppercase_returnsTrue() throws Exception {
      // arrange
      String password = "Password1!";
      // assert
      assertTrue(UserValidator.passwordContainsUppercase(password));
    }

    @Test
    public void passwordContainsUppercase_noUppercase_returnsFalse() throws Exception {
      // arrange
      String password = "password1!";
      // assert
      assertFalse(UserValidator.passwordContainsUppercase(password));
    }

    @Test
    public void passwordContainsUppercase_nullPassword_throwsNullPointerException()
        throws Exception {
      // arrange
      String password = null;
      // assert
      assertThrows(
          NullPointerException.class, () -> UserValidator.passwordContainsUppercase(password));
    }
  }

  @Nested
  class PasswordContainsLowercase {
    @Test
    public void passwordContainsLowercase_hasLowercase_returnsTrue() throws Exception {
      // arrange
      String password = "Password1!";
      // assert
      assertTrue(UserValidator.passwordContainsLowercase(password));
    }

    @Test
    public void passwordContainsLowercase_noLowercase_returnsFalse() throws Exception {
      // arrange
      String password = "PASSWORD1!";
      // assert
      assertFalse(UserValidator.passwordContainsLowercase(password));
    }

    @Test
    public void passwordContainsLowercase_nullPassword_throwsNullPointerException()
        throws Exception {
      // arrange
      String password = null;
      // assert
      assertThrows(
          NullPointerException.class, () -> UserValidator.passwordContainsLowercase(password));
    }
  }

  @Nested
  class PasswordContainsDigit {
    @Test
    public void passwordContainsDigit_hasDigit_returnsTrue() throws Exception {
      // arrange
      String password = "Password1!";
      // assert
      assertTrue(UserValidator.passwordContainsDigit(password));
    }

    @Test
    public void passwordContainsDigit_noDigit_returnsFalse() throws Exception {
      // arrange
      String password = "Password!";
      // assert
      assertFalse(UserValidator.passwordContainsDigit(password));
    }

    @Test
    public void passwordContainsDigit_nullPassword_throwsNullPointerException() throws Exception {
      // arrange
      String password = null;
      // assert
      assertThrows(NullPointerException.class, () -> UserValidator.passwordContainsDigit(password));
    }
  }

  @Nested
  class PasswordContainsSpecialChar {
    @Test
    public void passwordContainsSpecialChar_hasSpecialChar_returnsTrue() throws Exception {
      // arrange
      String password = "Password1!";
      // assert
      assertTrue(UserValidator.passwordContainsSpecialChar(password));
    }

    @Test
    public void passwordContainsSpecialChar_noSpecialChar_returnsFalse() throws Exception {
      // arrange
      String password = "Password1";
      // assert
      assertFalse(UserValidator.passwordContainsSpecialChar(password));
    }

    @Test
    public void passwordContainsSpecialChar_nullPassword_throwsNullPointerException()
        throws Exception {
      // arrange
      String password = null;
      // assert
      assertThrows(
          NullPointerException.class, () -> UserValidator.passwordContainsSpecialChar(password));
    }
  }

  @Nested
  class PasswordIsValid {
    @Test
    public void passwordIsValid_validPassword_returnsTrue() throws Exception {
      // arrange
      String password = "Password1!";
      // assert
      assertTrue(UserValidator.passwordIsValid(password));
    }

    @Test
    public void passwordIsValid_invalidPassword_returnsFalse() throws Exception {
      // arrange
      String password = "Password";
      // assert
      assertFalse(UserValidator.passwordIsValid(password));
    }

    @Test
    public void passwordIsValid_noSpecialChar_returnsFalse() throws Exception {
      // arrange — passes all checks except special char
      String password = "Password1";
      // assert
      assertFalse(UserValidator.passwordIsValid(password));
    }

    @Test
    public void passwordIsValid_nullPassword_throwsNullPointerException() throws Exception {
      // arrange
      String password = null;
      // assert
      assertThrows(NullPointerException.class, () -> UserValidator.passwordIsValid(password));
    }
  }

  @Nested
  class PrivateConstructor {
    @Test
    public void constructor_alwaysThrowsIllegalStateException() throws Exception {
      java.lang.reflect.Constructor<UserValidator> ctor =
          UserValidator.class.getDeclaredConstructor();
      ctor.setAccessible(true);
      assertThrows(InvocationTargetException.class, ctor::newInstance);
    }
  }
}
