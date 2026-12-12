package fr.sejourfacile.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Gestionnaire de notifications Toast flottantes animées (Design Award standard).
 * Affiche un toast stylisé dans le coin supérieur droit de l'application avec auto-fermeture.
 */
public class ToastManager {

    public enum TypeToast {
        SUCCES(new Color(16, 185, 129), "✓ Succès"),
        INFO(new Color(37, 99, 235), "ℹ Information"),
        ATTENTION(new Color(245, 158, 11), "⚠ Attention"),
        ERREUR(new Color(239, 68, 68), "✕ Erreur");

        public final Color couleur;
        public final String titreParDefaut;

        TypeToast(Color couleur, String titreParDefaut) {
            this.couleur = couleur;
            this.titreParDefaut = titreParDefaut;
        }
    }

    public static void showToast(JFrame parent, TypeToast type, String message) {
        showToast(parent, type, type.titreParDefaut, message, 3500);
    }

    public static void showToast(JFrame parent, TypeToast type, String titre, String message, int dureeMs) {
        if (parent == null) return;

        JLayeredPane layeredPane = parent.getLayeredPane();
        if (layeredPane == null) return;

        final int largeur = 360;
        final int hauteur = 72;
        final int cibleX = parent.getWidth() - largeur - 28;
        final int departY = -hauteur;
        final int cibleY = 24;

        JPanel toastPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Ombre douce
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fill(new RoundRectangle2D.Float(0, 4, w, h - 4, 18, 18));

                // Fond blanc immaculé
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h - 4, 18, 18));

                // Bande d'accentuation à gauche
                g2.setColor(type.couleur);
                g2.fillRoundRect(0, 0, 6, h - 4, 6, 6);

                // Bordure fine
                g2.setColor(new Color(226, 232, 240));
                g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 5, 18, 18));

                g2.dispose();
                super.paintComponent(g);
            }
        };

        toastPanel.setOpaque(false);
        toastPanel.setLayout(new BorderLayout(12, 0));
        toastPanel.setBorder(new EmptyBorder(10, 18, 10, 14));
        toastPanel.setBounds(cibleX, departY, largeur, hauteur);

        // Contenu
        JPanel pnlTexte = new JPanel(new GridLayout(2, 1, 0, 2));
        pnlTexte.setOpaque(false);

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitre.setForeground(new Color(15, 23, 42));

        JLabel lblMsg = new JLabel(message);
        lblMsg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMsg.setForeground(new Color(100, 116, 139));

        pnlTexte.add(lblTitre);
        pnlTexte.add(lblMsg);
        toastPanel.add(pnlTexte, BorderLayout.CENTER);

        // Bouton fermer '✕'
        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnClose.setForeground(new Color(148, 163, 184));
        btnClose.setBorder(null);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toastPanel.add(btnClose, BorderLayout.EAST);

        layeredPane.add(toastPanel, JLayeredPane.POPUP_LAYER);
        layeredPane.revalidate();
        layeredPane.repaint();

        // Animation d'entrée glissée (Slide Down)
        AnimationEngine.animateBounds(toastPanel,
                new Rectangle(cibleX, departY, largeur, hauteur),
                new Rectangle(cibleX, cibleY, largeur, hauteur),
                300,
                null
        );

        // Minuteur de fermeture automatique
        Timer timerFermeture = new Timer(dureeMs, e -> {
            AnimationEngine.animateBounds(toastPanel,
                    new Rectangle(cibleX, cibleY, largeur, hauteur),
                    new Rectangle(cibleX, -hauteur, largeur, hauteur),
                    250,
                    () -> {
                        layeredPane.remove(toastPanel);
                        layeredPane.repaint();
                    }
            );
        });
        timerFermeture.setRepeats(false);
        timerFermeture.start();

        btnClose.addActionListener(e -> {
            timerFermeture.stop();
            layeredPane.remove(toastPanel);
            layeredPane.repaint();
        });
    }
}
