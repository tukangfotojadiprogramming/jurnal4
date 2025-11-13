import java.awt.*;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

public class Theme {
    public static final Color BACKGROUND = new Color(30, 30, 35);
    public static final Color FOREGROUND = new Color(230, 230, 230);
    public static final Color PRIMARY = new Color(255, 193, 7);

    public static final Color COLOR_CORRECT = new Color(76, 175, 80);
    public static final Color COLOR_WRONG = new Color(244, 67, 54);

    public static final Font FONT_TITLE = new Font("Roboto", Font.BOLD, 38);
    public static final Font FONT_MEDIUM = new Font("Roboto", Font.BOLD, 18);
    public static final Font FONT_BUTTON = new Font("Roboto", Font.BOLD, 17);
    public static final Font FONT_GAME = new Font("Roboto", Font.PLAIN, 20);

    public static final SimpleAttributeSet STYLE_NORMAL = new SimpleAttributeSet();
    public static final SimpleAttributeSet STYLE_CORRECT = new SimpleAttributeSet();
    public static final SimpleAttributeSet STYLE_WRONG = new SimpleAttributeSet();

    static {
        StyleConstants.setForeground(STYLE_NORMAL, FOREGROUND);
        StyleConstants.setFontFamily(STYLE_NORMAL, "Roboto");
        StyleConstants.setFontSize(STYLE_NORMAL, 20);

        StyleConstants.setForeground(STYLE_CORRECT, COLOR_CORRECT);
        StyleConstants.setFontFamily(STYLE_CORRECT, "Roboto");
        StyleConstants.setFontSize(STYLE_CORRECT, 20);

        StyleConstants.setForeground(STYLE_WRONG, COLOR_WRONG);
        StyleConstants.setFontFamily(STYLE_WRONG, "Roboto");
        StyleConstants.setFontSize(STYLE_WRONG, 20);
    }
}
