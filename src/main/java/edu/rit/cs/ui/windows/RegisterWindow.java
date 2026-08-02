package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.errors.EmailAlreadyTakenException;
import edu.rit.cs.errors.InvalidUserException;
import edu.rit.cs.errors.UserAlreadyExistsException;
import edu.rit.cs.services.AuthService;
import edu.rit.cs.ui.BaseWindow;
import edu.rit.cs.ui.FormBuilder;
import edu.rit.cs.ui.ScreenManager;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.NonNull;

/**
 * Register screen.
 *
 * @author Gavin Borne
 */
public class RegisterWindow extends BaseWindow {
  private final @NonNull AuthService authService;

  private final @NonNull TextBox usernameBox = new TextBox();
  private final @NonNull TextBox passwordBox = new TextBox();
  private final @NonNull TextBox confirmPasswordBox = new TextBox();
  private final @NonNull TextBox firstNameBox = new TextBox();
  private final @NonNull TextBox lastNameBox = new TextBox();
  private final @NonNull TextBox emailBox = new TextBox();
  private final @NonNull Label feedbackLabel = new Label("");

  /**
   * Create a new register window.
   *
   * @param screenManager The screen manager.
   * @param authService The authentication service.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public RegisterWindow(@NonNull ScreenManager screenManager, @NonNull AuthService authService) {
    super("Register", screenManager);
    this.authService = authService;
  }

  @Override
  protected Panel buildLayout() {
    return new FormBuilder()
        .addField("Username:", this.usernameBox)
        .addHiddenField("Password:", this.passwordBox)
        .addHiddenField("Confirm Password:", this.confirmPasswordBox)
        .addField("First Name:", this.firstNameBox)
        .addField("Last Name:", this.lastNameBox)
        .addField("Email:", this.emailBox)
        .addSpace()
        .addButton("Register", this::handleRegister)
        .addButton("Back to Login", this::handleBack)
        .addSpace()
        .addLabel(this.feedbackLabel)
        .build();
  }

  /** Handle the register action. */
  private void handleRegister() {
    String username = this.usernameBox.getText().trim();
    String password = this.passwordBox.getText();
    String confirmPassword = this.confirmPasswordBox.getText();
    String firstName = this.firstNameBox.getText().trim();
    String lastName = this.lastNameBox.getText().trim();
    String email = this.emailBox.getText().trim();

    // client-side checks before hitting the service
    if (!password.equals(confirmPassword)) {
      this.feedbackLabel.setText("Passwords do not match.");
      this.refresh();
      return;
    }

    try {
      this.authService.register(username, password, firstName, lastName, email);
      this.passwordBox.setText(""); // clear sensitive input
      this.confirmPasswordBox.setText("");
      // go back to login
      this.getScreenManager().pop();
    } catch (InvalidUserException e) {
      this.feedbackLabel.setText(e.getMessage());
      this.refresh();
    } catch (UserAlreadyExistsException e) {
      this.feedbackLabel.setText(e.getMessage());
      this.refresh();
    } catch (EmailAlreadyTakenException e) {
      this.feedbackLabel.setText(e.getMessage());
      this.refresh();
    } catch (DatabaseErrorException e) {
      this.feedbackLabel.setText("An internal error occurred. Please try again.");
      this.refresh();
    }
  }

  /** Handle the back action. */
  private void handleBack() {
    this.getScreenManager().pop();
  }
}
