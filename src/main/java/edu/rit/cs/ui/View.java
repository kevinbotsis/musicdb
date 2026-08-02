package edu.rit.cs.ui;

import com.googlecode.lanterna.gui2.WindowBasedTextGUI;

/**
 * A singular view of an application screen.
 *
 * @author Gavin Borne
 */
public interface View {
  /**
   * Render the view.
   *
   * @param gui The GUI to render the view to.
   */
  void render(WindowBasedTextGUI gui);

  /** Called when the view is focused (pushed onto the view stack). */
  default void onFocus() {}

  /** Called when the view is covered by another view. */
  default void onBlur() {}

  /** Called when the view is removed (popped from the view stack). */
  default void onDestroy() {}
}
