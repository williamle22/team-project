package view.dgx;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

/** Read-only text that wraps, built from runs that can be bold or coloured. */
final class WrappedText extends JTextPane {
    WrappedText() {
        setEditable(false);
        setFocusable(false);
        setOpaque(false);
        setBorder(null);
        setMinimumSize(new Dimension(0, 0));
        ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                revalidate();
            }
        });
    }

    WrappedText add(String text, boolean bold, Color colour) {
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setBold(style, bold);
        StyleConstants.setForeground(style, colour);
        try {
            getStyledDocument().insertString(getStyledDocument().getLength(), text, style);
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
        return this;
    }
}
