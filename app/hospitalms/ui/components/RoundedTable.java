package hospitalms.ui.components;

import hospitalms.ui.theme.ThemeManager;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class RoundedTable extends JTable {
    public RoundedTable() {
        setRowHeight(28);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                ThemeManager.Palette palette = ThemeManager.getPalette();
                if (isSelected) {
                    c.setBackground(palette.selectionBackground);
                    c.setForeground(palette.selectionText);
                } else {
                    c.setBackground(row % 2 == 0 ? palette.surface : palette.surfaceAlt);
                    c.setForeground(palette.text);
                }
                return c;
            }
        });
        ThemeManager.applyToComponent(this);
    }
}
