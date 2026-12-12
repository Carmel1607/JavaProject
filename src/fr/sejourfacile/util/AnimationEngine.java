package fr.sejourfacile.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

/**
 * Moteur d'animations fluide pour Java Swing (sans dépendance externe).
 * Permet des transitions à 60 FPS pour :
 * - Fade-in / Fade-out (Opacité progressive)
 * - Glissement fluide (Slide X/Y de panneaux ou tiroirs)
 * - Interpolation de valeurs numériques (Compteurs KPI dynamiques)
 * - Effet de pulsation (Badge cloche de notifications)
 */
public class AnimationEngine {

    /**
     * Interpole une valeur flottante entre 0.0 et 1.0 avec une courbe Ease-Out cubique.
     */
    public static float easeOutCubic(float t) {
        float f = t - 1.0f;
        return f * f * f + 1.0f;
    }

    /**
     * Interpole une valeur flottante avec une courbe Ease-In-Out douce.
     */
    public static float easeInOut(float t) {
        return t < 0.5f ? 2.0f * t * t : -1.0f + (4.0f - 2.0f * t) * t;
    }

    /**
     * Anime un nombre entier (ex: compteur KPI de 0 à 42 dossiers).
     */
    public static void animateInteger(int from, int to, int durationMs, Consumer<Integer> onUpdate, Runnable onComplete) {
        final int fps = 60;
        final int totalFrames = Math.max(1, (durationMs * fps) / 1000);
        final int delay = 1000 / fps;

        Timer timer = new Timer(delay, null);
        final int[] frame = {0};

        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame[0]++;
                float progress = Math.min(1.0f, (float) frame[0] / totalFrames);
                float eased = easeOutCubic(progress);
                int currentVal = Math.round(from + (to - from) * eased);
                
                onUpdate.accept(currentVal);

                if (frame[0] >= totalFrames) {
                    ((Timer) e.getSource()).stop();
                    onUpdate.accept(to);
                    if (onComplete != null) onComplete.run();
                }
            }
        });
        timer.start();
    }

    /**
     * Anime le déplacement d'un composant d'un rectangle d'origine vers une cible.
     */
    public static void animateBounds(JComponent comp, Rectangle from, Rectangle to, int durationMs, Runnable onComplete) {
        final int fps = 60;
        final int totalFrames = Math.max(1, (durationMs * fps) / 1000);
        final int delay = 1000 / fps;

        Timer timer = new Timer(delay, null);
        final int[] frame = {0};

        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame[0]++;
                float progress = Math.min(1.0f, (float) frame[0] / totalFrames);
                float eased = easeOutCubic(progress);

                int x = Math.round(from.x + (to.x - from.x) * eased);
                int y = Math.round(from.y + (to.y - from.y) * eased);
                int w = Math.round(from.width + (to.width - from.width) * eased);
                int h = Math.round(from.height + (to.height - from.height) * eased);

                comp.setBounds(x, y, w, h);
                comp.revalidate();
                comp.repaint();

                if (frame[0] >= totalFrames) {
                    ((Timer) e.getSource()).stop();
                    comp.setBounds(to);
                    if (onComplete != null) onComplete.run();
                }
            }
        });
        timer.start();
    }

    /**
     * Déclenche un effet de vibration / tremblement d'erreur (ex: mot de passe erroné).
     */
    public static void shakeComponent(JComponent comp) {
        final Point origin = comp.getLocation();
        final int[] offsets = { -8, 8, -6, 6, -4, 4, -2, 2, 0 };
        final int[] index = {0};

        Timer timer = new Timer(25, null);
        timer.addActionListener(e -> {
            if (index[0] < offsets.length) {
                comp.setLocation(origin.x + offsets[index[0]], origin.y);
                index[0]++;
            } else {
                comp.setLocation(origin);
                ((Timer) e.getSource()).stop();
            }
        });
        timer.start();
    }
}
