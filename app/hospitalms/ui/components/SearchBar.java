package hospitalms.ui.components;

import hospitalms.ui.theme.ThemeManager;
import javax.swing.*;
import java.awt.*;

public class SearchBar extends JPanel {
    public SearchBar() {
        setLayout(new BorderLayout(8, 0));
        ThemeManager.setRole(this, ThemeManager.ROLE_SURFACE);
        add(new JTextField(), BorderLayout.CENTER);
        add(new JButton("Search"), BorderLayout.EAST);
        ThemeManager.applyToComponent(this);
    }
}
