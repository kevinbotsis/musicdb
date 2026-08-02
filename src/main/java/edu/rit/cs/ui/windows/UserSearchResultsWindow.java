package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import edu.rit.cs.errors.DatabaseErrorException;
import edu.rit.cs.model.user.User;
import edu.rit.cs.services.UserService;
import edu.rit.cs.ui.BaseWindow;
import edu.rit.cs.ui.FormBuilder;
import edu.rit.cs.ui.ScreenManager;
import edu.rit.cs.ui.TableRenderer;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Optional;
import lombok.NonNull;

/**
 * User search results screen. Allows searching for users by email and following/unfollowing them.
 *
 * @author Gavin Borne
 */
public class UserSearchResultsWindow extends BaseWindow {
  private final @NonNull User currentUser;
  private final @NonNull UserService userService;

  private final @NonNull TextBox searchBox = new TextBox();
  private final @NonNull Label statusLabel = new Label("");

  private final @NonNull TableRenderer<User> tableRenderer =
      new TableRenderer<>(u -> List.of(u.getUsername(), u.getEmail()), "Username", "Email");

  /**
   * Create a new user search results window.
   *
   * @param screenManager The screen manager.
   * @param currentUser The currently logged in user.
   * @param userService The user service.
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE"},
      justification =
          "False positive - service objects are interfaces/classes" + " that cannot be copied")
  public UserSearchResultsWindow(
      @NonNull ScreenManager screenManager,
      @NonNull User currentUser,
      @NonNull UserService userService) {
    super("User Search", screenManager);
    this.currentUser = currentUser;
    this.userService = userService;

    this.tableRenderer.setOnEnter(this::handleFollowToggle);
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());

    panel.addComponent(
        new FormBuilder()
            .addField("Search by email: ", this.searchBox)
            .addButton("Search", this::handleSearch)
            .build());
    panel.addComponent(this.statusLabel);

    panel.addComponent(new EmptySpace());

    panel.addComponent(this.tableRenderer.getTable());
    panel.addComponent(
        new FormBuilder()
            .addButton("View Followed Users", this::handleViewFollowed)
            .addButton("Back", this::handleBack)
            .build());

    return panel;
  }

  private void handleViewFollowed() {
    try {
      List<String> following = this.userService.listFollowing(this.currentUser.getUsername());
      // convert usernames to display - FollowDAO returns strings not Users
      // so just show them in the status label for now, or build a simple list
      if (following.isEmpty()) {
        this.statusLabel.setText("You are not following anyone.");
      } else {
        this.statusLabel.setText("Following: " + String.join(", ", following));
      }
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error: " + e.getMessage());
    }
    this.refresh();
  }

  /** Handle searching for users by email. */
  private void handleSearch() {
    String email = this.searchBox.getText().trim();
    if (email.isBlank()) {
      this.statusLabel.setText("Please enter an email to search.");
      this.refresh();
      return;
    }
    try {
      Optional<User> result = this.userService.searchByEmail(email);
      if (result.isPresent()) {
        this.tableRenderer.setData(List.of(result.get()));
        this.statusLabel.setText("");
      } else {
        this.tableRenderer.setData(List.of());
        this.statusLabel.setText("No user found with that email.");
      }
    } catch (DatabaseErrorException e) {
      this.statusLabel.setText("Error searching: " + e.getMessage());
    }
    this.refresh();
  }

  /** Handle following or unfollowing the selected user. */
  private void handleFollowToggle() {
    this.tableRenderer
        .getSelectedItem()
        .ifPresentOrElse(
            selectedUser -> {
              if (selectedUser.getUsername().equals(this.currentUser.getUsername())) {
                this.statusLabel.setText("You cannot follow yourself.");
                this.refresh();
                return;
              }
              try {
                boolean following =
                    this.userService.isFollowing(
                        this.currentUser.getUsername(), selectedUser.getUsername());
                if (following) {
                  this.userService.unfollowUser(
                      this.currentUser.getUsername(), selectedUser.getUsername());
                  this.statusLabel.setText("Unfollowed " + selectedUser.getUsername() + ".");
                } else {
                  this.userService.followUser(
                      this.currentUser.getUsername(), selectedUser.getUsername());
                  this.statusLabel.setText("Followed " + selectedUser.getUsername() + ".");
                }
              } catch (DatabaseErrorException e) {
                this.statusLabel.setText("Error: " + e.getMessage());
              }
              this.refresh();
            },
            () -> {
              this.statusLabel.setText("Please select a user first.");
              this.refresh();
            });
  }

  /** Handle going back. */
  private void handleBack() {
    this.getScreenManager().pop();
  }
}
