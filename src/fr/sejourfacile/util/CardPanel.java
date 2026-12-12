package fr.sejourfacile.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Carte moderne avec coins arrondis, ombre portée douce et effet d'élévation au survol.
 * Inspirée des interfaces modernes de type SaaS / Apple UI.
 */
public class CardPanel extends JPanel {
    private int cornerRadius = 24;
    private Color shadowColor = new Color(15, 23, 42, 16);
    private Color borderColor = new Color(226, 232, 240);
    private boolean hoverEffect = false;
    private boolean isHovered = false;

    public CardPanel() {
        this(24, true);
    }

    public CardPanel(int cornerRadius, boolean hoverEffect) {
        this.cornerRadius = cornerRadius;
        this.hoverEffect = hoverEffect;
        setOpaque(false);
        setBackground(Color.WHITE);

        if (hoverEffect) {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    public void setBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int shadowOffset = isHovered ? 4 : 2;

        // Ombre portée douce diffuse
        for (int i = 0; i < 4; i++) {
            g2.setColor(new Color(shadowColor.getRed(), shadowColor.getGreen(), shadowColor.getBlue(), 6 - i));
            g2.fill(new RoundRectangle2D.Float(
                    4 - i, 4 + shadowOffset - i,
                    width - 8 + (i * 2), height - 8 + (i * 2),
                    cornerRadius + 4, cornerRadius + 4
            ));
        }

        // Fond principal
        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Float(4, 4, width - 8, height - 8, cornerRadius, cornerRadius));

        // Bordure fine
        g2.setColor(isHovered ? new Color(99, 102, 241, 120) : borderColor);
        g2.setStroke(new BasicStroke(isHovered ? 1.5f : 1.0f));
        g2.draw(new RoundRectangle2D.Float(4, 4, width - 8, height - 8, cornerRadius, cornerRadius));

        g2.dispose();
        super.paintComponent(g);
    }
}
