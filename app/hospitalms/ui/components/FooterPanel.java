package hospitalms.ui.components;

import hospitalms.ui.theme.ThemeManager;
import javax.swing.*;
import java.awt.*;

public class FooterPanel extends JPanel {
    public FooterPanel() {
        setLayout(new FlowLayout(FlowLayout.RIGHT));
        ThemeManager.setRole(this, ThemeManager.ROLE_SURFACE);
        ThemeManager.applyToComponent(this);
    }
}
