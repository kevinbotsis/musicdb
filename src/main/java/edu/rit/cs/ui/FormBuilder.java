package edu.rit.cs.ui;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.GridLayout;
import com.googlecode.lanterna.gui2.Interactable;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.NonNull;

/**
 * A class for building forms.
 *
 * @author Gavin Borne
 */
public class FormBuilder {
  private final @NonNull Panel panel = new Panel(new GridLayout(2));

  /**
   * Add a field to the form.
   *
   * @param label The label for the field.
   * @param component The interactable component for the field.
   * @return The updated form builder.
   */
  public @NonNull FormBuilder addField(@NonNull String label, @NonNull Interactable component) {
    return this.addField(label, component, 30);
  }

  /**
   * Add a field to the form.
   *
   * @param label The label for the field.
   * @param component The interactable component for the field.
   * @param width The width of the text box.
   * @return The updated form builder.
   */
  public @NonNull FormBuilder addField(
      @NonNull String label, @NonNull Interactable component, int width) {
    component.setPreferredSize(new TerminalSize(width, 1));
    this.panel.addComponent(new Label(label));
    this.panel.addComponent(component);
    return this;
  }

  /**
   * Add a hidden field to the form. Particularly useful for password fields.
   *
   * @param label The label for the field.
   * @param box The text box for the field.
   * @return The updated form builder.
   */
  public @NonNull FormBuilder addHiddenField(@NonNull String label, @NonNull TextBox box) {
    return this.addHiddenField(label, box, 30);
  }

  /**
   * Add a hidden field to the form. Particularly useful for password fields.
   *
   * @param label The label for the field.
   * @param box The text box for the field.
   * @param width The width of the text box.
   * @return The updated form builder.
   */
  public @NonNull FormBuilder addHiddenField(
      @NonNull String label, @NonNull TextBox box, int width) {
    box.setMask('*');
    return this.addField(label, box, width);
  }

  /**
   * Add a button to the form.
   *
   * @param label The label for the button.
   * @param action The action to perform when the button is clicked.
   * @return The updated form builder.
   */
  public @NonNull FormBuilder addButton(@NonNull String label, @NonNull Runnable action) {
    this.panel.addComponent(new EmptySpace());
    this.panel.addComponent(new Button(label, action::run));
    return this;
  }

  /**
   * Add a label to the form.
   *
   * @param label The label to add.
   * @return The updated form builder.
   */
  public @NonNull FormBuilder addLabel(@NonNull Label label) {
    this.panel.addComponent(new EmptySpace());
    this.panel.addComponent(label);
    return this;
  }

  /**
   * Add a space to the form.
   *
   * @return The updated form builder.
   */
  public @NonNull FormBuilder addSpace() {
    this.panel.addComponent(new EmptySpace());
    this.panel.addComponent(new EmptySpace());
    return this;
  }

  /**
   * Build the form.
   *
   * @return The built form.
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Builder intentionally transfers ownership of the panel to the caller")
  public @NonNull Panel build() {
    return this.panel;
  }
}
