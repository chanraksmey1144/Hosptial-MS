package hospitalms.ui.theme;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

public final class ThemeManager {
    public static final String ROLE_PROPERTY = "hospitalms.theme.role";
    public static final String ROLE_APP = "app";
    public static final String ROLE_SURFACE = "surface";
    public static final String ROLE_PRIMARY = "primary";
    public static final String ROLE_NAV = "nav";
    public static final String ROLE_NAV_ACTIVE = "navActive";
    public static final String ROLE_DANGER = "danger";
    public static final String ROLE_MUTED = "muted";
    public static final String ROLE_INVERSE = "inverse";

    private static final Color DASHBOARD_ROOT = new Color(245, 248, 252);
    private static final Color LIGHT_APP_BACKGROUND = new Color(248, 250, 252);
    private static final Color LIGHT_SURFACE = Color.WHITE;
    private static final Color LIGHT_TEXT = new Color(35, 37, 42);
    private static final Color LIGHT_MUTED_TEXT = new Color(100, 100, 100);
    private static final Color LIGHT_BORDER = new Color(220, 220, 220);
    private static final Color LIGHT_TABLE_ALT = new Color(245, 248, 252);
    private static final Color LIGHT_BUTTON = new Color(240, 240, 240);
    private static final Color LIGHT_SIDEBAR = new Color(19, 46, 96);
    private static final Color LIGHT_SIDEBAR_ACTIVE = new Color(39, 84, 166);
    private static final Color LIGHT_ACCENT = new Color(22, 90, 180);

    private static final Color DARK_APP_BACKGROUND = new Color(24, 31, 42);
    private static final Color DARK_SURFACE = new Color(32, 39, 55);
    private static final Color DARK_TEXT = new Color(238, 242, 247);
    private static final Color DARK_MUTED_TEXT = new Color(177, 186, 199);
    private static final Color DARK_BORDER = new Color(64, 76, 98);
    private static final Color DARK_INPUT = new Color(45, 52, 70);
    private static final Color DARK_TABLE_ALT = new Color(38, 46, 64);
    private static final Color DARK_BUTTON = new Color(54, 73, 103);
    private static final Color DARK_SIDEBAR = new Color(14, 24, 43);
    private static final Color DARK_SIDEBAR_ACTIVE = new Color(38, 89, 170);
    private static final Color DARK_ACCENT = new Color(67, 127, 225);

    private static final Color DANGER = new Color(220, 53, 69);
    private static final Color DANGER_DARK = new Color(190, 55, 72);
    private static final Color SELECTION_LIGHT = new Color(207, 226, 255);
    private static final Color SELECTION_DARK = new Color(62, 93, 142);

    private static final Palette LIGHT = new Palette(
            "light",
            false,
            LIGHT_APP_BACKGROUND,
            LIGHT_SURFACE,
            LIGHT_TABLE_ALT,
            Color.WHITE,
            LIGHT_TEXT,
            LIGHT_MUTED_TEXT,
            LIGHT_BORDER,
            LIGHT_BUTTON,
            LIGHT_TEXT,
            LIGHT_SIDEBAR,
            LIGHT_SIDEBAR_ACTIVE,
            Color.WHITE,
            LIGHT_ACCENT,
            DANGER,
            Color.WHITE,
            SELECTION_LIGHT,
            LIGHT_TEXT);

    private static final Palette DARK = new Palette(
            "dark",
            true,
            DARK_APP_BACKGROUND,
            DARK_SURFACE,
            DARK_TABLE_ALT,
            DARK_INPUT,
            DARK_TEXT,
            DARK_MUTED_TEXT,
            DARK_BORDER,
            DARK_BUTTON,
            DARK_TEXT,
            DARK_SIDEBAR,
            DARK_SIDEBAR_ACTIVE,
            Color.WHITE,
            DARK_ACCENT,
            DANGER_DARK,
            Color.WHITE,
            SELECTION_DARK,
            Color.WHITE);

    private static Palette currentPalette = LIGHT;

    private ThemeManager() {
    }

    public static Palette getPalette() {
        return currentPalette;
    }

    public static boolean isDark() {
        return currentPalette.dark;
    }

    public static void setTheme(String theme) {
        currentPalette = "dark".equalsIgnoreCase(theme) ? DARK : LIGHT;
        applyLookAndFeelDefaults();
    }

    public static void setRole(JComponent component, String role) {
        component.putClientProperty(ROLE_PROPERTY, role);
    }

    public static void applyToOpenWindows() {
        for (Window window : Window.getWindows()) {
            applyToWindow(window);
        }
    }

    public static void applyToWindow(Window window) {
        if (window == null) {
            return;
        }
        SwingUtilities.updateComponentTreeUI(window);
        applyToComponent(window);
        window.validate();
        window.repaint();
    }

    public static void applyToComponent(Component component) {
        if (component == null) {
            return;
        }

        styleComponent(component);
        if (component instanceof Container) {
            Component[] children = ((Container) component).getComponents();
            for (Component child : children) {
                applyToComponent(child);
            }
        }
        if (component instanceof ThemeAware) {
            ((ThemeAware) component).applyTheme();
        }
        component.repaint();
    }

    private static void applyLookAndFeelDefaults() {
        Palette palette = currentPalette;
        UIManager.put("control", palette.surface);
        UIManager.put("info", palette.surface);
        UIManager.put("nimbusBase", palette.accent);
        UIManager.put("nimbusBlueGrey", palette.border);
        UIManager.put("nimbusLightBackground", palette.inputBackground);
        UIManager.put("Panel.background", palette.appBackground);
        UIManager.put("Label.foreground", palette.text);
        UIManager.put("Button.background", palette.buttonBackground);
        UIManager.put("Button.foreground", palette.buttonText);
        UIManager.put("Button.select", palette.selectionBackground);
        UIManager.put("CheckBox.background", palette.appBackground);
        UIManager.put("CheckBox.foreground", palette.text);
        UIManager.put("RadioButton.background", palette.appBackground);
        UIManager.put("RadioButton.foreground", palette.text);
        UIManager.put("TextField.background", palette.inputBackground);
        UIManager.put("TextField.foreground", palette.text);
        UIManager.put("TextField.caretForeground", palette.text);
        UIManager.put("PasswordField.background", palette.inputBackground);
        UIManager.put("PasswordField.foreground", palette.text);
        UIManager.put("PasswordField.caretForeground", palette.text);
        UIManager.put("TextArea.background", palette.inputBackground);
        UIManager.put("TextArea.foreground", palette.text);
        UIManager.put("TextArea.caretForeground", palette.text);
        UIManager.put("ComboBox.background", palette.inputBackground);
        UIManager.put("ComboBox.foreground", palette.text);
        UIManager.put("Table.background", palette.surface);
        UIManager.put("Table.foreground", palette.text);
        UIManager.put("Table.gridColor", palette.border);
        UIManager.put("Table.selectionBackground", palette.selectionBackground);
        UIManager.put("Table.selectionForeground", palette.selectionText);
        UIManager.put("TableHeader.background", palette.buttonBackground);
        UIManager.put("TableHeader.foreground", palette.text);
        UIManager.put("ScrollPane.background", palette.appBackground);
        UIManager.put("Viewport.background", palette.surface);
        UIManager.put("OptionPane.background", palette.surface);
        UIManager.put("OptionPane.messageForeground", palette.text);
        UIManager.put("TitledBorder.titleColor", palette.text);
    }

    private static void styleComponent(Component component) {
        if (component instanceof JTable) {
            styleTable((JTable) component);
        } else if (component instanceof JTableHeader) {
            styleTableHeader((JTableHeader) component);
        } else if (component instanceof JTextComponent) {
            styleTextComponent((JTextComponent) component);
        } else if (component instanceof JComboBox) {
            styleComboBox((JComboBox<?>) component);
        } else if (component instanceof AbstractButton) {
            styleButton((AbstractButton) component);
        } else if (component instanceof JLabel) {
            styleLabel((JLabel) component);
        } else if (component instanceof JScrollPane) {
            styleScrollPane((JScrollPane) component);
        } else if (component instanceof JViewport) {
            component.setBackground(currentPalette.surface);
        } else if (component instanceof JPanel) {
            stylePanel((JPanel) component);
        }

        if (component instanceof JComponent) {
            JComponent jComponent = (JComponent) component;
            jComponent.setBorder(styleBorder(jComponent.getBorder()));
        }
    }

    private static void stylePanel(JPanel panel) {
        String role = roleOf(panel);
        if (ROLE_PRIMARY.equals(role)) {
            panel.setBackground(currentPalette.accent);
        } else if (ROLE_NAV.equals(role) || ROLE_NAV_ACTIVE.equals(role)) {
            panel.setBackground(currentPalette.sidebar);
        } else if (ROLE_SURFACE.equals(role)) {
            panel.setBackground(currentPalette.surface);
        } else if (ROLE_APP.equals(role)) {
            panel.setBackground(currentPalette.appBackground);
        } else {
            panel.setBackground(mapPanelBackground(panel.getBackground()));
        }
    }

    private static void styleLabel(JLabel label) {
        String role = roleOf(label);
        if (ROLE_MUTED.equals(role)) {
            label.setForeground(currentPalette.mutedText);
        } else if (ROLE_INVERSE.equals(role)) {
            label.setForeground(currentPalette.inverseText);
        } else {
            label.setForeground(mapTextColor(label.getForeground()));
        }
    }

    private static void styleButton(AbstractButton button) {
        String role = roleOf(button);
        if (button instanceof javax.swing.JCheckBox || button instanceof javax.swing.JRadioButton) {
            button.setBackground(currentPalette.appBackground);
            button.setForeground(currentPalette.text);
        } else if (ROLE_NAV_ACTIVE.equals(role)) {
            button.setBackground(currentPalette.sidebarActive);
            button.setForeground(currentPalette.inverseText);
        } else if (ROLE_NAV.equals(role)) {
            button.setBackground(currentPalette.sidebar);
            button.setForeground(currentPalette.inverseText);
        } else if (ROLE_DANGER.equals(role) || isDanger(button.getBackground())) {
            button.setBackground(currentPalette.danger);
            button.setForeground(currentPalette.dangerText);
        } else if (ROLE_PRIMARY.equals(role) || isAccent(button.getBackground())) {
            button.setBackground(currentPalette.accent);
            button.setForeground(currentPalette.inverseText);
        } else {
            button.setBackground(currentPalette.buttonBackground);
            button.setForeground(currentPalette.buttonText);
        }
    }

    private static void styleTextComponent(JTextComponent textComponent) {
        textComponent.setBackground(currentPalette.inputBackground);
        textComponent.setForeground(currentPalette.text);
        textComponent.setCaretColor(currentPalette.text);
        textComponent.setSelectedTextColor(currentPalette.selectionText);
        textComponent.setSelectionColor(currentPalette.selectionBackground);
    }

    private static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setBackground(currentPalette.inputBackground);
        comboBox.setForeground(currentPalette.text);
    }

    private static void styleTable(JTable table) {
        table.setBackground(currentPalette.surface);
        table.setForeground(currentPalette.text);
        table.setGridColor(currentPalette.border);
        table.setSelectionBackground(currentPalette.selectionBackground);
        table.setSelectionForeground(currentPalette.selectionText);
        if (table.getTableHeader() != null) {
            styleTableHeader(table.getTableHeader());
        }
    }

    private static void styleTableHeader(JTableHeader header) {
        header.setBackground(currentPalette.buttonBackground);
        header.setForeground(currentPalette.text);
    }

    private static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBackground(currentPalette.appBackground);
        if (scrollPane.getViewport() != null) {
            scrollPane.getViewport().setBackground(currentPalette.surface);
        }
    }

    private static Border styleBorder(Border border) {
        if (border instanceof TitledBorder) {
            TitledBorder titledBorder = (TitledBorder) border;
            titledBorder.setTitleColor(currentPalette.text);
            if (titledBorder.getBorder() instanceof LineBorder) {
                titledBorder.setBorder(BorderFactory.createLineBorder(currentPalette.border));
            }
            return titledBorder;
        }
        if (border instanceof CompoundBorder) {
            CompoundBorder compound = (CompoundBorder) border;
            return BorderFactory.createCompoundBorder(
                    styleBorder(compound.getOutsideBorder()),
                    styleBorder(compound.getInsideBorder()));
        }
        if (border instanceof LineBorder) {
            return BorderFactory.createLineBorder(currentPalette.border);
        }
        return border;
    }

    private static String roleOf(Component component) {
        if (component instanceof JComponent) {
            Object role = ((JComponent) component).getClientProperty(ROLE_PROPERTY);
            return role instanceof String ? (String) role : "";
        }
        return "";
    }

    private static Color mapPanelBackground(Color color) {
        if (matches(color, LIGHT_SURFACE, DARK_SURFACE, Color.WHITE)) {
            return currentPalette.surface;
        }
        if (matches(color, LIGHT_APP_BACKGROUND, DASHBOARD_ROOT, DARK_APP_BACKGROUND)) {
            return currentPalette.appBackground;
        }
        if (matches(color, LIGHT_SIDEBAR, DARK_SIDEBAR)) {
            return currentPalette.sidebar;
        }
        if (matches(color, LIGHT_SIDEBAR_ACTIVE, DARK_SIDEBAR_ACTIVE)) {
            return currentPalette.sidebarActive;
        }
        return currentPalette.appBackground;
    }

    private static Color mapTextColor(Color color) {
        if (matches(color, LIGHT_MUTED_TEXT, DARK_MUTED_TEXT, new Color(120, 120, 120))) {
            return currentPalette.mutedText;
        }
        if (matches(color, Color.BLACK, Color.WHITE) && currentPalette.dark) {
            return currentPalette.text;
        }
        if (matches(color, LIGHT_TEXT, DARK_TEXT, new Color(30, 30, 30), new Color(51, 51, 51))) {
            return currentPalette.text;
        }
        return color == null ? currentPalette.text : color;
    }

    private static boolean isDanger(Color color) {
        return matches(color, DANGER, DANGER_DARK);
    }

    private static boolean isAccent(Color color) {
        return matches(color, LIGHT_ACCENT, DARK_ACCENT);
    }

    private static boolean matches(Color color, Color... colors) {
        if (color == null) {
            return false;
        }
        for (Color candidate : colors) {
            if (candidate != null && color.getRGB() == candidate.getRGB()) {
                return true;
            }
        }
        return false;
    }

    public static final class Palette {
        public final String name;
        public final boolean dark;
        public final Color appBackground;
        public final Color surface;
        public final Color surfaceAlt;
        public final Color inputBackground;
        public final Color text;
        public final Color mutedText;
        public final Color border;
        public final Color buttonBackground;
        public final Color buttonText;
        public final Color sidebar;
        public final Color sidebarActive;
        public final Color inverseText;
        public final Color accent;
        public final Color danger;
        public final Color dangerText;
        public final Color selectionBackground;
        public final Color selectionText;

        private Palette(
                String name,
                boolean dark,
                Color appBackground,
                Color surface,
                Color surfaceAlt,
                Color inputBackground,
                Color text,
                Color mutedText,
                Color border,
                Color buttonBackground,
                Color buttonText,
                Color sidebar,
                Color sidebarActive,
                Color inverseText,
                Color accent,
                Color danger,
                Color dangerText,
                Color selectionBackground,
                Color selectionText) {
            this.name = name;
            this.dark = dark;
            this.appBackground = appBackground;
            this.surface = surface;
            this.surfaceAlt = surfaceAlt;
            this.inputBackground = inputBackground;
            this.text = text;
            this.mutedText = mutedText;
            this.border = border;
            this.buttonBackground = buttonBackground;
            this.buttonText = buttonText;
            this.sidebar = sidebar;
            this.sidebarActive = sidebarActive;
            this.inverseText = inverseText;
            this.accent = accent;
            this.danger = danger;
            this.dangerText = dangerText;
            this.selectionBackground = selectionBackground;
            this.selectionText = selectionText;
        }
    }
}
