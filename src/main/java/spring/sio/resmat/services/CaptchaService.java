package spring.sio.resmat.services;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.CubicCurve2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Captcha maison : une image avec 6 caractères déformés (polices mélangées, ondulations, courbes parasites).
 * Utilisé à l'inscription ET à la connexion.
 *
 * Le code attendu est gardé dans la SESSION du visiteur (jamais envoyé au navigateur
 * autrement que sous forme d'image). Il ne sert qu'une fois et expire au bout de 5 minutes.
 */
@Service
public class CaptchaService {

    // Pas de fenêtre graphique sur un serveur : on dessine en mémoire uniquement
    static {
        System.setProperty("java.awt.headless", "true");
    }

    public static final String ATTRIBUT_CODE = "captcha.code";
    static final String ATTRIBUT_EXPIRATION = "captcha.expiration";

    // Sans 0, O, 1, I et L : ils se ressemblent trop et énervent tout le monde
    static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    static final int LONGUEUR = 6;
    private static final long VALIDITE_MS = 5 * 60 * 1000L;

    private static final int LARGEUR = 220;
    private static final int HAUTEUR = 72;

    private final SecureRandom hasard = new SecureRandom();

    /**
     * Tire un nouveau code, le mémorise en session (il remplace l'ancien)
     * et renvoie l'image PNG correspondante.
     */
    public byte[] genererImage(HttpSession session) throws IOException {
        String code = genererCode();
        session.setAttribute(ATTRIBUT_CODE, code);
        session.setAttribute(ATTRIBUT_EXPIRATION, System.currentTimeMillis() + VALIDITE_MS);

        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ImageIO.write(dessiner(code), "png", sortie);
        return sortie.toByteArray();
    }

    /**
     * Compare la saisie au code mémorisé. Le code est supprimé dans tous les cas :
     * une réponse fausse oblige à demander une nouvelle image (pas de devinette en boucle).
     */
    public boolean verifier(HttpSession session, String saisie) {
        Object code = session.getAttribute(ATTRIBUT_CODE);
        Object expiration = session.getAttribute(ATTRIBUT_EXPIRATION);
        session.removeAttribute(ATTRIBUT_CODE);
        session.removeAttribute(ATTRIBUT_EXPIRATION);

        if (!(code instanceof String attendu) || !(expiration instanceof Long limite) || saisie == null) {
            return false;
        }
        if (System.currentTimeMillis() > limite) {
            return false;
        }
        // Comparaison en temps constant, sans tenir compte des majuscules
        byte[] a = attendu.getBytes(StandardCharsets.UTF_8);
        byte[] b = saisie.trim().toUpperCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    String genererCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < LONGUEUR; i++) {
            code.append(ALPHABET.charAt(hasard.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }

    BufferedImage dessiner(String code) {
        // 1. On écrit le texte et les parasites sur une image de travail...
        BufferedImage brut = new BufferedImage(LARGEUR, HAUTEUR, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = brut.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Fond en dégradé (pas de couleur unie à filtrer facilement)
            g.setPaint(new GradientPaint(0, 0, couleurClaire(), LARGEUR, HAUTEUR, couleurClaire()));
            g.fillRect(0, 0, LARGEUR, HAUTEUR);

            // Courbes parasites derrière les caractères
            for (int i = 0; i < 3; i++) {
                g.setColor(couleurMoyenne());
                g.setStroke(new BasicStroke(1.2f + hasard.nextFloat() * 1.3f));
                g.draw(courbeAleatoire());
            }

            // Les caractères : police, taille, inclinaison, cisaillement et hauteur différents,
            // et assez serrés pour se chevaucher un peu
            String[] polices = {Font.SANS_SERIF, Font.SERIF, Font.MONOSPACED};
            int pas = (LARGEUR - 30) / LONGUEUR;
            for (int i = 0; i < code.length(); i++) {
                int style = hasard.nextBoolean() ? Font.BOLD : Font.BOLD | Font.ITALIC;
                g.setFont(new Font(polices[hasard.nextInt(polices.length)], style, 30 + hasard.nextInt(10)));
                g.setColor(couleurSombre());
                AffineTransform ancien = g.getTransform();
                int x = 12 + i * pas + hasard.nextInt(5) - 2;
                int y = 42 + hasard.nextInt(14);
                g.rotate(Math.toRadians(hasard.nextInt(49) - 24), x + 10, y - 10);
                g.shear((hasard.nextDouble() - 0.5) * 0.4, 0);
                g.drawString(String.valueOf(code.charAt(i)), x, y);
                g.setTransform(ancien);
            }

            // Courbes fines par-dessus les caractères (elles les traversent)
            for (int i = 0; i < 2; i++) {
                g.setColor(couleurMoyenne());
                g.setStroke(new BasicStroke(1.1f));
                g.draw(courbeAleatoire());
            }

            // Bruit : petits points de toutes les teintes
            for (int i = 0; i < 130; i++) {
                g.setColor(hasard.nextBoolean() ? couleurClaire() : couleurMoyenne());
                g.fillOval(hasard.nextInt(LARGEUR), hasard.nextInt(HAUTEUR), 2 + hasard.nextInt(2), 2 + hasard.nextInt(2));
            }
        } finally {
            g.dispose();
        }

        // 2. ...puis on tord toute l'image en ondulations : même les traits parasites suivent la déformation
        return onduler(brut);
    }

    /** Déforme l'image avec deux ondes (une horizontale, une verticale) de phase aléatoire. */
    private BufferedImage onduler(BufferedImage source) {
        BufferedImage sortie = new BufferedImage(LARGEUR, HAUTEUR, BufferedImage.TYPE_INT_RGB);
        double phaseX = hasard.nextDouble() * Math.PI * 2;
        double phaseY = hasard.nextDouble() * Math.PI * 2;
        double periodeX = 28 + hasard.nextDouble() * 14;
        double periodeY = 60 + hasard.nextDouble() * 30;
        double amplitudeX = 1.5 + hasard.nextDouble() * 1.5;
        double amplitudeY = 2 + hasard.nextDouble() * 1.5;
        for (int x = 0; x < LARGEUR; x++) {
            for (int y = 0; y < HAUTEUR; y++) {
                int sx = (int) Math.round(x + amplitudeX * Math.sin(2 * Math.PI * y / periodeY + phaseX));
                int sy = (int) Math.round(y + amplitudeY * Math.sin(2 * Math.PI * x / periodeX + phaseY));
                sx = Math.max(0, Math.min(LARGEUR - 1, sx));
                sy = Math.max(0, Math.min(HAUTEUR - 1, sy));
                sortie.setRGB(x, y, source.getRGB(sx, sy));
            }
        }
        return sortie;
    }

    private CubicCurve2D courbeAleatoire() {
        return new CubicCurve2D.Double(
                0, hasard.nextInt(HAUTEUR),
                hasard.nextInt(LARGEUR), hasard.nextInt(HAUTEUR),
                hasard.nextInt(LARGEUR), hasard.nextInt(HAUTEUR),
                LARGEUR, hasard.nextInt(HAUTEUR));
    }

    private Color couleurSombre() {
        return new Color(hasard.nextInt(90), hasard.nextInt(90), hasard.nextInt(90));
    }

    private Color couleurMoyenne() {
        return new Color(120 + hasard.nextInt(70), 120 + hasard.nextInt(70), 120 + hasard.nextInt(70));
    }

    private Color couleurClaire() {
        return new Color(150 + hasard.nextInt(80), 150 + hasard.nextInt(80), 150 + hasard.nextInt(80));
    }
}
