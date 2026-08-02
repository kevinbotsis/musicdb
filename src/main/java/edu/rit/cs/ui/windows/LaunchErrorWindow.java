package edu.rit.cs.ui.windows;

import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import edu.rit.cs.ui.BaseWindow;
import edu.rit.cs.ui.ScreenManager;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.NonNull;

/**
 * Launch error screen.
 *
 * @author Gavin Borne
 */
public class LaunchErrorWindow extends BaseWindow {
  private final @NonNull String userErrorMessage;
  private final @NonNull String developerErrorMessage;

  /**
   * Create a new launch error window.
   *
   * @param screenManager The screen manager.
   * @param userErrorMessage The user error message.
   * @param developerErrorMessage The developer error message.
   */
  @SuppressFBWarnings(
      value = "RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE",
      justification = "Lombok @NonNull check after super() call is flagged redundant by SpotBugs")
  public LaunchErrorWindow(
      @NonNull ScreenManager screenManager,
      @NonNull String userErrorMessage,
      @NonNull String developerErrorMessage) {
    super("Launch Error", screenManager);
    this.userErrorMessage = userErrorMessage;
    this.developerErrorMessage = developerErrorMessage;
  }

  @Override
  protected Panel buildLayout() {
    Panel panel = new Panel(new LinearLayout());
    panel.addComponent(new Label("The program ran into an error during launch:"));
    panel.addComponent(new Label(this.userErrorMessage));
    panel.addComponent(new Label(""));
    panel.addComponent(new Label("Nerdy developer info:"));
    panel.addComponent(new Label(this.developerErrorMessage));
    return panel;
  }
}
