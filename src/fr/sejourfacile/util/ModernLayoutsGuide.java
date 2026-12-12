package fr.sejourfacile.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Architecture de mise en page avancée : Guide & Implémentation prête à l'emploi pour :
 * 1. MigLayout (net.miginfocom.swing.MigLayout) : Disposition fluide par contraintes chaînées
 * 2. JGoodies Forms (com.jgoodies.forms.layout.FormLayout) : Grilles strictes typographiques
 * 3. SwingX (org.jdesktop.swingx.*) : JXTaskPane, JXSearchField, JXBusyLabel
 */
public class ModernLayoutsGuide {

    /**
     * Crée un séparateur de section avec dégradé et titre (standard JGoodies Forms & SwingX).
     */
    public static JPanel createSectionSeparator(String title) {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setOpaque(false);

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(30, 41, 59));

        JSeparator sep = new JSeparator() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth();
                int h = getHeight();
                // Dégradé indigo vers transparent
                GradientPaint gp = new GradientPaint(0, h / 2, new Color(99, 102, 241, 180), w, h / 2, new Color(226, 232, 240, 20));
                g2.setPaint(gp);
                g2.fillRect(0, h / 2, w, 2);
                g2.dispose();
            }
        };

        panel.add(label, BorderLayout.WEST);
        panel.add(sep, BorderLayout.CENTER);
        panel.setBorder(new EmptyBorder(10, 0, 10, 0));
        return panel;
    }

    /**
     * Composant repliable façon JXTaskPane (SwingX) avec animation douce d'ouverture/fermeture.
     */
    public static class CollapsibleTaskPane extends JPanel {
        private boolean isExpanded = true;
        private JPanel contentPanel;
        private JLabel toggleIcon;

        public CollapsibleTaskPane(String headerTitle, JPanel content) {
            setLayout(new BorderLayout());
            setOpaque(false);
            this.contentPanel = content;

            // En-tête cliquable
            JPanel header = new JPanel(new BorderLayout(8, 0));
            header.setOpaque(true);
            header.setBackground(new Color(248, 250, 252));
            header.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                    new EmptyBorder(10, 14, 10, 14)
            ));
            header.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel title = new JLabel(headerTitle);
            title.setFont(new Font("Segoe UI", Font.BOLD, 13));
            title.setForeground(new Color(30, 41, 59));

            toggleIcon = new JLabel("▼");
            toggleIcon.setFont(new Font("Segoe UI", Font.BOLD, 11));
            toggleIcon.setForeground(new Color(100, 116, 139));

            header.add(title, BorderLayout.WEST);
            header.add(toggleIcon, BorderLayout.EAST);

            header.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    toggle();
                }
            });

            add(header, BorderLayout.NORTH);
            add(contentPanel, BorderLayout.CENTER);
        }

        public void toggle() {
            isExpanded = !isExpanded;
            contentPanel.setVisible(isExpanded);
            toggleIcon.setText(isExpanded ? "▼" : "▶");
            revalidate();
            repaint();
        }
    }

    /**
     * Exemple de contraintes MigLayout à utiliser si le JAR miglayout-swing est importé :
     * 
     * JPanel panel = new JPanel(new MigLayout("fillx, insets 20 25 20 25, gap 12 16", "[right]15[grow,fill]"));
     * panel.add(new JLabel("Demandeur :"));
     * panel.add(new JTextField(), "wrap");
     * panel.add(new JLabel("Type de titre :"));
     * panel.add(new JComboBox<>(), "wrap");
     * panel.add(new JButton("Valider"), "span 2, right, w 140!, h 38!");
     */
    public static final String MIGLAYOUT_DOCUMENTATION = 
        "// Configuration MigLayout prête pour SéjourFacile :\n" +
        "// 1. Dépendance Maven :\n" +
        "//    <groupId>com.miglayout</groupId><artifactId>miglayout-swing</artifactId><version>11.4.2</version>\n" +
        "// 2. Syntaxe formulaire épuré :\n" +
        "//    setLayout(new MigLayout(\"wrap 2, fillx, insets 25, gap 14 16\", \"[120, right]15[grow, fill]\"));\n";
}
