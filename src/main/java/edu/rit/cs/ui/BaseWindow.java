package edu.rit.cs.ui;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.BasicWindow;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;

/**
 * Base class for all application windows.
 *
 * @author Gavin Borne
 */
public abstract class BaseWindow implements View {
  private final @Getter(onMethod_ = {@SuppressFBWarnings("EI_EXPOSE_REP")}) @NonNull BasicWindow
      window;
  private final @Getter(AccessLevel.PROTECTED) @NonNull ScreenManager screenManager;

  /**
   * Create a new window.
   *
   * @param title The title of the window.
   * @param screenManager The screen manager.
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "False positive - ScreenManager is an interface and cannot be copied")
  public BaseWindow(@NonNull String title, @NonNull ScreenManager screenManager) {
    this.window = new BasicWindow(title);
    this.window.setHints(List.of(Window.Hint.CENTERED));
    this.screenManager = screenManager;
  }

  /**
   * Build the window's layout.
   *
   * @return The window's layout, contained in a Panel.
   */
  protected abstract Panel buildLayout();

  @Override
  public void render(@NonNull WindowBasedTextGUI gui) {
    this.window.setComponent(this.buildLayout());
    gui.addWindowAndWait(this.window);
  }

  /** Refresh the window's layout. */
  protected void refresh() {
    this.window.setComponent(this.buildLayout());
  }

  /** Close the window. */
  protected void close() {
    this.window.close();
  }

  /**
   * Set the size of the window. By default, the window is sized to fit its contents.
   *
   * @param width The width of the window.
   * @param height The height of the window.
   */
  public void setFixedSize(int width, int height) {
    this.window.setFixedSize(new TerminalSize(width, height));
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
