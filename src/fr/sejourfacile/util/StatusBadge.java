package fr.sejourfacile.util;

import fr.sejourfacile.model.StatutDossier;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Badge pilule moderne avec point indicateur circulaire coloré et fond pastel.
 */
public class StatusBadge extends JPanel {
    private String text;
    private Color dotColor;
    private Color bgColor;
    private Color textColor;

    public StatusBadge(StatutDossier statut) {
        setOpaque(false);
        setBorder(new EmptyBorder(4, 10, 4, 10));
        setStatut(statut);
    }

    public void setStatut(StatutDossier statut) {
        if (statut == null) return;
        switch (statut) {
            case VALIDE:
                this.text = "Validé";
                this.dotColor = new Color(16, 185, 129);
                this.bgColor = new Color(236, 253, 245);
                this.textColor = new Color(5, 150, 105);
                break;
            case EN_ATTENTE:
                this.text = "En attente";
                this.dotColor = new Color(59, 130, 246);
                this.bgColor = new Color(239, 246, 255);
                this.textColor = new Color(29, 78, 216);
                break;
            case PIECE_MANQUANTE:
                this.text = "Pièce manquante";
                this.dotColor = new Color(245, 158, 11);
                this.bgColor = new Color(254, 243, 199);
                this.textColor = new Color(180, 83, 9);
                break;
            case REJETE:
                this.text = "Rejeté";
                this.dotColor = new Color(239, 68, 68);
                this.bgColor = new Color(254, 242, 242);
                this.textColor = new Color(185, 28, 28);
                break;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Fond pilule arrondi
        g2.setColor(bgColor != null ? bgColor : new Color(241, 245, 249));
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));

        // Bordure fine subtile
        g2.setColor(new Color(dotColor.getRed(), dotColor.getGreen(), dotColor.getBlue(), 60));
        g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, h, h));

        // Point coloré
        int dotSize = 6;
        int dotY = (h - dotSize) / 2;
        g2.setColor(dotColor);
        g2.fillOval(10, dotY, dotSize, dotSize);

        // Texte
        g2.setColor(textColor);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int textY = (h + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(text, 22, textY);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Font font = new Font("Segoe UI", Font.BOLD, 11);
        FontMetrics fm = getFontMetrics(font);
        int w = (text != null ? fm.stringWidth(text) : 60) + 34;
        return new Dimension(w, 24);
    }
}
