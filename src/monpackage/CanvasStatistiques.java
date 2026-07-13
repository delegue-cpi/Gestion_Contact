package monpackage;

import javax.swing.*;
import java.awt.*;

public class CanvasStatistiques extends JPanel {

    private int nbPersonnel = 0;
    private int nbProfessionnel = 0;
    private int nbAutre = 0;

    private static final Color COULEUR_PERSONNEL = new Color(46, 134, 193);
    private static final Color COULEUR_PROFESSIONNEL = new Color(30, 132, 73);
    private static final Color COULEUR_AUTRE = new Color(212, 172, 13);
    private static final Color COULEUR_TEXTE = new Color(28, 40, 51);

    public CanvasStatistiques() {
        setBackground(Color.WHITE);
    }

    public void majDonnees(int nbPersonnel, int nbProfessionnel, int nbAutre) {
        this.nbPersonnel = nbPersonnel;
        this.nbProfessionnel = nbProfessionnel;
        this.nbAutre = nbAutre;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // efface proprement le fond avant de redessiner
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int largeur = getWidth();
        int hauteur = getHeight();

        int max = Math.max(1, Math.max(nbPersonnel, Math.max(nbProfessionnel, nbAutre)));
        int zoneGraphHauteur = hauteur - 45;
        int largeurBarre = 60;
        int espace = 40;
        int xDepart = (largeur - (3 * largeurBarre + 2 * espace)) / 2;

        g2.setColor(COULEUR_TEXTE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.drawString("Repartition des contacts par type", 16, 22);

        dessinerBarre(g2, xDepart, zoneGraphHauteur, largeurBarre, nbPersonnel, max, COULEUR_PERSONNEL, "Personnel");
        dessinerBarre(g2, xDepart + largeurBarre + espace, zoneGraphHauteur, largeurBarre, nbProfessionnel, max, COULEUR_PROFESSIONNEL, "Pro");
        dessinerBarre(g2, xDepart + 2 * (largeurBarre + espace), zoneGraphHauteur, largeurBarre, nbAutre, max, COULEUR_AUTRE, "Autre");
    }

    private void dessinerBarre(Graphics2D g2, int x, int baseY, int largeurBarre,
                                int valeur, int max, Color couleur, String libelle) {
        int hauteurMax = baseY - 34;
        int hauteurBarre = (int) (((double) valeur / max) * hauteurMax);
        if (hauteurBarre < 2 && valeur > 0) hauteurBarre = 2;

        int y = baseY - hauteurBarre;

        g2.setColor(couleur);
        g2.fillRoundRect(x, y, largeurBarre, hauteurBarre, 10, 10);

        g2.setColor(COULEUR_TEXTE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        String valTxt = String.valueOf(valeur);
        g2.drawString(valTxt, x + largeurBarre / 2 - fm.stringWidth(valTxt) / 2, y - 6);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        FontMetrics fmLibelle = g2.getFontMetrics();
        g2.drawString(libelle, x + largeurBarre / 2 - fmLibelle.stringWidth(libelle) / 2, baseY + 18);
    }
}
