package edu.rit.cs.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import edu.rit.cs.data.daos.user.UserDao;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.errors.EmailAlreadyTakenException;
import edu.rit.cs.errors.InvalidUserException;
import edu.rit.cs.errors.UserAlreadyExistsException;
import edu.rit.cs.model.user.User;
import java.sql.Timestamp;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Tests for the {@link AuthService} class.
 *
 * @author Gavin Borne
 */
public class AuthServiceTest {
  @Nested
  class Constructor {
    @Test
    public void constructor_nullDAO_throwsNullPointerException() throws Exception {
      // arrange
      UserDao dao = null;
      // assert
      assertThrows(NullPointerException.class, () -> new AuthService(dao));
    }
  }

  @Nested
  class Register {
    @Test
    public void register_validUser_storesHashedPasswordAndReturnsUser() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "GavinB";
      String password = "Password1!";
      String firstName = "Gavin";
      String lastName = "Borne";
      String email = "grb9856@rit.edu";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // mock that DAO returns success
      when(dao.registerUser(any(User.class), anyString())).thenReturn(true);

      // act
      User created = auth.register(username, password, firstName, lastName, email);

      // assert
      assertEquals(username, created.getUsername());
      assertEquals(firstName, created.getFirstName());
      assertEquals(lastName, created.getLastName());
      assertEquals(email, created.getEmail());
      assertNotNull(created.getCreationDate());
      assertNotNull(created.getLastAccess());

      // verify DAO interactions
      verify(dao, times(1)).getUser(username);

      // capture hash that was passed to DAO
      ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
      verify(dao, times(1)).registerUser(any(User.class), hashCaptor.capture());

      String storedHash = hashCaptor.getValue();
      assertNotNull(storedHash);
      assertFalse(storedHash.isBlank());
      assertNotEquals("Hash should not equal plaintext password", password, storedHash);

      assertTrue(PasswordService.verify(password, storedHash));
    }

    @Test
    public void register_existingUsername_throwsUserAlreadyExistsException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "KevinB";
      String password = "KevinIsAwesome8%";
      String firstName = "Kevin";
      String lastName = "Botsis";
      String email = "kb6825@rit.edu";
      Timestamp now = new Timestamp(System.currentTimeMillis());

      // mock that user already exists
      when(dao.getUser(username))
          .thenReturn(Optional.of(new User(username, firstName, lastName, email, now, now)));

      // assert
      assertThrows(
          UserAlreadyExistsException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(1)).getUser(username);
      verifyNoMoreInteractions(dao);

      // assert that no password was stored
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_takenEmail_throwsEmailAlreadyTakenException() throws Exception {
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      when(dao.getUser(username)).thenReturn(Optional.empty());
      when(dao.emailTaken(email)).thenReturn(true);

      assertThrows(
          EmailAlreadyTakenException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_invalidUsernameLength_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "JK";
      String username2 =
          "Jack_Kraemer_with_a_really_long_username_this_username_is_really_long_wow";
      String password = "Password1!";
      String firstName = "Jack";
      String lastName = "Kraemer";
      String email = "jkk8798@rit.edu";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username2, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_invalidUsernameChars_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "SeleneS!";
      String password = "Password1!";
      String firstName = "Selene";
      String lastName = "Shen";
      String email = "sys1646@rit.edu";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_invalidFirstNameLength_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ThisIsAReallyLongNameThisIsAReallyLongNameThisIsAReallyLongName";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_invalidFirstNameChars_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "1nv4l1dN4m3";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_invalidLastNameLength_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ThisIsAReallyLongNameThisIsAReallyLongNameThisIsAReallyLongName";
      String email = "tooLazy@gmail.com";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_invalidLastNameChars_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "1nv4l1dN4m3";
      String email = "tooLazy@gmail.com";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_invalidEmail_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazygmail.com";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_emptyPassword_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_passwordTooShort_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "1234567";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_passwordNoLowercase_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "PASSWORD1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_passwordNoUppercase_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_passwordNoSpecialChar_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_invalidPassword_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "BenW";
      String password = "Password";
      String firstName = "Ben";
      String lastName = "Wingerter";
      String email = "bmw3158@rit.edu";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // assert
      assertThrows(
          InvalidUserException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_daoReturnsFalse_throwsUserAlreadyExistsException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";
      Timestamp now = new Timestamp(System.currentTimeMillis());

      when(dao.registerUser(
              new User(username, firstName, lastName, email, now, now),
              PasswordService.hash(password)))
          .thenReturn(false);

      // assert
      assertThrows(
          UserAlreadyExistsException.class,
          () -> auth.register(username, password, firstName, lastName, email));
    }

    @Test
    public void register_daoRegisterThrowsSQLException_throwsDatabaseErrorException()
        throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // mock DatabaseErrorException
      when(dao.registerUser(any(User.class), anyString())).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(
          DatabaseErrorException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(1)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_daoGetUserThrowsSQLException_throwsDatabaseErrorException()
        throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // mock that user does not exist
      when(dao.getUser(username)).thenReturn(Optional.empty());

      // mock DatabaseErrorException
      when(dao.getUser(anyString())).thenThrow(DatabaseErrorException.class);

      // assert
      assertThrows(
          DatabaseErrorException.class,
          () -> auth.register(username, password, firstName, lastName, email));
      verify(dao, times(1)).getUser(anyString());
    }

    @Test
    public void register_nullUsername_throwsNullPointerException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // assert
      assertThrows(
          NullPointerException.class,
          () -> auth.register(null, password, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_nullPassword_throwsNullPointerException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // assert
      assertThrows(
          NullPointerException.class,
          () -> auth.register(username, null, firstName, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_nullFirstName_throwsNullPointerException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String lastName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // assert
      assertThrows(
          NullPointerException.class,
          () -> auth.register(username, password, null, lastName, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_nullLastName_throwsNullPointerException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String email = "tooLazy@gmail.com";

      // assert
      assertThrows(
          NullPointerException.class,
          () -> auth.register(username, password, firstName, null, email));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }

    @Test
    public void register_nullEmail_throwsNullPointerException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String firstName = "ToMakeMoreNames";
      String lastName = "ToMakeMoreNames";

      // assert
      assertThrows(
          NullPointerException.class,
          () -> auth.register(username, password, firstName, lastName, null));
      verify(dao, times(0)).registerUser(any(User.class), anyString());
    }
  }

  @Nested
  class Login {

    @Test
    public void login_nonExistentUser_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";

      // assert
      assertThrows(InvalidUserException.class, () -> auth.login(username, password));
    }

    @Test
    public void login_missingPasswordHash_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      Timestamp now = new Timestamp(System.currentTimeMillis());
      when(dao.getUser(username))
          .thenReturn(Optional.of(new User(username, "First", "Last", "email@test.com", now, now)));
      when(dao.getPasswordHash(username)).thenReturn(Optional.empty());

      // assert
      assertThrows(InvalidUserException.class, () -> auth.login(username, "Password1!"));
    }

    @Test
    public void login_incorrectPassword_throwsInvalidUserException() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String hashed = PasswordService.hash("Password2!");
      Timestamp now = new Timestamp(System.currentTimeMillis());
      when(dao.getUser(username))
          .thenReturn(Optional.of(new User(username, "First", "Last", "email@test.com", now, now)));
      when(dao.getPasswordHash(username)).thenReturn(Optional.of(hashed));

      // assert
      assertThrows(InvalidUserException.class, () -> auth.login(username, password));
    }

    @Test
    public void login_correctPassword_returnsUser() throws Exception {
      // arrange
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String hashed = PasswordService.hash(password);
      Timestamp now = new Timestamp(System.currentTimeMillis());
      when(dao.getUser(username))
          .thenReturn(Optional.of(new User(username, "First", "Last", "email@test.com", now, now)));

      when(dao.getPasswordHash(username)).thenReturn(Optional.of(hashed));

      // assert
      assertEquals(auth.login(username, password), dao.getUser(username).get());
    }

    @Test
    public void login_nullUsername_throwsNullPointerException() throws Exception {
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);
      assertThrows(NullPointerException.class, () -> auth.login(null, "Password1!"));
    }

    @Test
    public void login_nullPassword_throwsNullPointerException() throws Exception {
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);
      assertThrows(NullPointerException.class, () -> auth.login("username", null));
    }

    @Test
    public void login_userVanishesAfterAuth_throwsDatabaseErrorException() throws Exception {
      UserDao dao = mock(UserDao.class);
      AuthService auth = new AuthService(dao);

      String username = "TooLazyToMakeMoreNames";
      String password = "Password1!";
      String hashed = PasswordService.hash(password);

      when(dao.getPasswordHash(username)).thenReturn(Optional.of(hashed));
      when(dao.getUser(username)).thenReturn(Optional.empty());

      assertThrows(DatabaseErrorException.class, () -> auth.login(username, password));
    }
  }
}
