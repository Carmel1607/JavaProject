package fr.sejourfacile.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Composant de recherche moderne inspiré de JXSearchField (SwingX).
 * Inclut une icône de loupe, un placeholder textuel, un bouton d'effacement rapide et une bordure réactive au focus.
 */
public class SearchFieldModern extends JTextField {
    private String placeholder = "Rechercher un dossier, demandeur...";
    private boolean isFocused = false;
    private JButton btnClear;

    public SearchFieldModern() {
        this("Rechercher...");
    }

    public SearchFieldModern(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setBorder(new EmptyBorder(8, 36, 8, 32));
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setForeground(new Color(30, 41, 59));
        setCaretColor(new Color(37, 99, 235));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                repaint();
            }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Fond doux arrondi
        g2.setColor(new Color(248, 250, 252));
        g2.fill(new RoundRectangle2D.Float(1, 1, width - 2, height - 2, 20, 20));

        // Bordure (Bleue au focus, grise sinon)
        if (isFocused) {
            g2.setColor(new Color(37, 99, 235));
            g2.setStroke(new BasicStroke(2.0f));
        } else {
            g2.setColor(new Color(226, 232, 240));
            g2.setStroke(new BasicStroke(1.0f));
        }
        g2.draw(new RoundRectangle2D.Float(1, 1, width - 2, height - 2, 20, 20));

        // Icône de loupe vectorielle
        g2.setColor(new Color(148, 163, 184));
        g2.setStroke(new BasicStroke(1.8f));
        int cy = height / 2;
        g2.drawOval(14, cy - 6, 9, 9);
        g2.drawLine(21, cy + 2, 26, cy + 7);

        // Texte placeholder si vide
        if (getText().isEmpty() && !isFocused) {
            g2.setColor(new Color(148, 163, 184));
            g2.setFont(getFont().deriveFont(Font.ITALIC));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, 36, (height + fm.getAscent() - fm.getDescent()) / 2);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
