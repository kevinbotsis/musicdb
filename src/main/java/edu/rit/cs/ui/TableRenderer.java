package edu.rit.cs.ui;

import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.gui2.table.TableModel;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

/**
 * A class for rendering tables.
 *
 * @author Gavin Borne
 */
public final class TableRenderer<T> {
  private final @Getter(onMethod_ = {@SuppressFBWarnings("EI_EXPOSE_REP")}) @NonNull Table<String>
      table;
  private @NonNull List<T> data;
  private final @NonNull Function<T, List<String>> rowMapper;

  /** The function to run when the user presses enter, or null for no function. */
  private @Setter Runnable onEnter = null;

  /**
   * Create a new TableRenderer.
   *
   * @param rowMapper A function that maps a row to a list of strings.
   * @param columns The column names.
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "False positive - Function is an interface and cannot be defensively copied")
  public TableRenderer(@NonNull Function<T, List<String>> rowMapper, @NonNull String... columns) {
    this.data = new ArrayList<>();
    this.rowMapper = rowMapper;
    this.table =
        new Table<String>(columns) {
          @Override
          public Result handleKeyStroke(KeyStroke keyStroke) {
            if (keyStroke.getKeyType() == KeyType.Enter) {
              Runnable onEnter = TableRenderer.this.onEnter;
              if (onEnter != null) {
                onEnter.run();
              }
              return Result.HANDLED;
            }
            return super.handleKeyStroke(keyStroke);
          }
        };
  }

  /**
   * Set the data to render.
   *
   * @param items The data to render.
   */
  public void setData(@NonNull List<T> items) {
    this.data = new ArrayList<>(items);
    TableModel<String> tableModel = this.table.getTableModel();
    tableModel.clear();
    for (T item : items) {
      tableModel.addRow(rowMapper.apply(item));
    }
    if (!items.isEmpty()) {
      this.table.setSelectedRow(0);
    }
  }

  /**
   * Get the selected item.
   *
   * @return The selected item, or null if no item is selected.
   */
  public @NonNull Optional<T> getSelectedItem() {
    int index = this.table.getSelectedRow();
    return (index >= 0 && index < data.size()) ? Optional.of(data.get(index)) : Optional.empty();
  }
}
