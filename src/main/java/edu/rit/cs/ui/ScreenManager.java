package edu.rit.cs.ui;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.SimpleTheme;
import com.googlecode.lanterna.graphics.Theme;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayDeque;
import java.util.Deque;
import lombok.NonNull;

/**
 * A class for managing a stack of views that comprises the application's UI.
 *
 * @author Gavin Borne
 */
public class ScreenManager {
  private static ScreenManager instance;

  private static final Theme INACTIVE_THEME =
      SimpleTheme.makeTheme(
          false,
          new TextColor.RGB(80, 80, 80), // foreground = dark gray, text still faintly visible
          new TextColor.RGB(20, 20, 20), // background = very dark but not pure black
          new TextColor.RGB(80, 80, 80),
          new TextColor.RGB(20, 20, 20),
          new TextColor.RGB(80, 80, 80),
          new TextColor.RGB(20, 20, 20),
          new TextColor.RGB(80, 80, 80));

  private final @NonNull MultiWindowTextGUI gui;
  private final @NonNull Deque<View> viewStack = new ArrayDeque<>();

  /** Private constructor to enforce singleton pattern. */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "False positive - MultiWindowTextGUI cannot be defensively copied")
  private ScreenManager(@NonNull MultiWindowTextGUI gui) {
    this.gui = gui;
  }

  /**
   * Returns the singleton instance of the ScreenManager.
   *
   * @param gui The GUI to use.
   * @return The singleton instance of the ScreenManager.
   * @throws IllegalStateException If the ScreenManager has already been created.
   */
  @SuppressFBWarnings(
      value = "MS_EXPOSE_REP",
      justification = "Singleton — intentionally returns the same instance every time")
  public static @NonNull ScreenManager newScreenManager(@NonNull MultiWindowTextGUI gui) {
    if (instance == null) {
      instance = new ScreenManager(gui);
      return instance;
    }

    throw new IllegalStateException(
        "ScreenManager is a singleton and has already been created. Use ScreenManager.getInstance()"
            + " instead.");
  }

  /**
   * Returns the singleton instance of the ScreenManager.
   *
   * @return The singleton instance of the ScreenManager.
   */
  @SuppressFBWarnings(
      value = "MS_EXPOSE_REP",
      justification = "Singleton — intentionally returns the same instance every time")
  public static @NonNull ScreenManager getInstance() {
    if (instance == null) {
      throw new IllegalStateException("ScreenManager has not been created yet.");
    }
    return instance;
  }

  /**
   * Push a view onto the view stack. This should be done when navigating forward through the
   * application.
   *
   * @param view The view to push.
   */
  public void push(@NonNull View view) {
    // dim current window
    if (!this.viewStack.isEmpty()) {
      ScreenManager.applyTheme(this.viewStack.peek(), INACTIVE_THEME);
      this.viewStack.peek().onBlur();
    }

    this.viewStack.push(view);
    // apply theme
    ScreenManager.applyTheme(view, null);
    view.onFocus();
    view.render(gui);
  }

  /**
   * Pop a view off the view stack. This should be done when navigating backward through the
   * application.
   *
   * @return True if a view was popped off the stack, false otherwise.
   */
  public boolean pop() {
    if (!this.viewStack.isEmpty()) {
      View top = this.viewStack.peek();
      top.onDestroy();
      this.viewStack.pop();

      // restore new top theme
      if (!this.viewStack.isEmpty()) {
        ScreenManager.applyTheme(this.viewStack.peek(), null);
      }
      // closing the window unblocks the render() call below it
      if (top instanceof BaseWindow base) {
        base.close();
      }
      return true;
    }
    return false;
  }

  /**
   * Replace the current view with a new one.
   *
   * @param view The view to replace the current view with.
   */
  public void replace(@NonNull View view) {
    if (!this.viewStack.isEmpty()) {
      View current = this.viewStack.pop();
      current.onDestroy();
      // close the actual window
      if (current instanceof BaseWindow base) {
        base.close();
      }
    }
    // push without calling render
    this.push(view);
  }

  /** Remove all views from the view stack. */
  public void clear() {
    while (!this.viewStack.isEmpty()) {
      View view = this.viewStack.pop();
      view.onDestroy();
      // close the actual window
      if (view instanceof BaseWindow base) {
        base.close();
      }
    }
  }

  /** Remove all views from the view stack except the root view. */
  public void popToRoot() {
    while (this.viewStack.size() > 1) {
      View view = this.viewStack.pop();
      view.onDestroy();
      // close the actual window
      if (view instanceof BaseWindow base) {
        base.close();
      }
    }
  }

  /**
   * Apply the theme to the view.
   *
   * @param view The view to apply the theme to.
   * @param theme The theme to apply. Leave as null to apply the default theme.
   */
  private static void applyTheme(@NonNull View view, Theme theme) {
    if (view instanceof BaseWindow base) {
      base.getWindow().setTheme(theme);
    }
  }

  @SuppressWarnings("checkstyle:NoFinalizer")
  @Override
  protected final void finalize() {}
}
