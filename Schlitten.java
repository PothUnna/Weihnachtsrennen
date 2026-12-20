import sas.*;
import java.awt.Color;

/**
 * Der Schlitten des Spielers, von oben gesehen.
 *
 * <p>Der Schlitten faehrt scheinbar automatisch nach vorne. In Wirklichkeit
 * bleibt er senkrecht an derselben Stelle und die Welt (Hindernisse und
 * Schneeflecken) bewegt sich nach unten. Der Spieler kann ihn nur nach
 * links und rechts lenken.</p>
 *
 * <p>Der Schlitten ist 40 Pixel breit und 70 Pixel lang und besteht aus
 * zwei Kufen, einer Sitzflaeche aus Holz und einem Fahrer mit roter
 * Muetze und weissem Bommel.</p>
 *
 * @author  (dein Name)
 * @version 2026-12-20
 */
public class Schlitten
{
    /** Breite des Schlittens in Pixeln. */
    private static final double BREITE = 40;

    /** Laenge des Schlittens in Pixeln. */
    private static final double LAENGE = 70;

    /** Das Aussehen des Schlittens; ein Sprite fasst alle Formen zusammen. */
    private Sprite figur;

    /** x-Koordinate der Startposition (fuer einen Neustart). */
    private double startX;

    /** y-Koordinate der Startposition (fuer einen Neustart). */
    private double startY;

    /**
     * Erzeugt den Schlitten an der angegebenen Position.
     *
     * @param x x-Koordinate der linken oberen Ecke
     * @param y y-Koordinate der linken oberen Ecke
     */
    public Schlitten(double x, double y)
    {
        Color holz = new Color(150, 90, 40);
        Color metall = new Color(90, 90, 100);

        // Kufen links und rechts
        Rectangle kufeLinks = new Rectangle(x, y, 5, LAENGE, metall);
        Rectangle kufeRechts = new Rectangle(x + BREITE - 5, y, 5, LAENGE, metall);

        // Sitzflaeche aus Holzbrettern
        Rectangle sitz = new Rectangle(x + 4, y + 15, BREITE - 8, 50, holz);
        Rectangle brett1 = new Rectangle(x + 4, y + 30, BREITE - 8, 2, holz.darker());
        Rectangle brett2 = new Rectangle(x + 4, y + 45, BREITE - 8, 2, holz.darker());

        // Fahrer von oben: roter Mantel, Kopf mit Muetze und Bommel
        Ellipse mantel = new Ellipse(x + 8, y + 30, 24, 30, new Color(200, 30, 30));
        Circle kopf = new Circle(x + 11, y + 22, 9, new Color(200, 30, 30));
        Circle bommel = new Circle(x + 16, y + 20, 4, Color.WHITE);

        figur = new Sprite();
        figur.add(kufeLinks);
        figur.add(kufeRechts);
        figur.add(sitz);
        figur.add(brett1);
        figur.add(brett2);
        figur.add(mantel);
        figur.add(kopf);
        figur.add(bommel);

        startX = figur.getShapeX();
        startY = figur.getShapeY();
    }

    /**
     * Lenkt den Schlitten zur Seite, aber nie ueber den Pistenrand hinaus.
     * Wuerde der Schlitten den Rand ueberschreiten, wird er genau an den
     * Rand gesetzt.
     *
     * @param dx          Anzahl der Pixel, um die gelenkt wird
     *                    (negativ = nach links, positiv = nach rechts)
     * @param linkerRand  kleinste erlaubte x-Koordinate der linken Schlittenkante
     * @param rechterRand groesste erlaubte x-Koordinate der rechten Schlittenkante
     */
    public void lenken(double dx, double linkerRand, double rechterRand)
    {
        double neuesX = figur.getShapeX() + dx;
        if (neuesX < linkerRand)
        {
            neuesX = linkerRand;
        }
        if (neuesX + figur.getShapeWidth() > rechterRand)
        {
            neuesX = rechterRand - figur.getShapeWidth();
        }
        figur.moveTo(neuesX, figur.getShapeY());
    }

    /**
     * Prueft, ob der Schlitten ein Hindernis beruehrt.
     * Verglichen werden die tatsaechlichen Formen, nicht nur umgebende Rechtecke.
     *
     * @param h das Hindernis, mit dem verglichen wird
     * @return {@code true}, wenn sich Schlitten und Hindernis ueberlappen,
     *         sonst {@code false}
     */
    public boolean beruehrt(Hindernis h)
    {
        return figur.intersects(h.getFigur());
    }

    /**
     * Setzt den Schlitten an die Position zurueck, an der er erzeugt wurde.
     */
    public void zurueckZumStart()
    {
        figur.moveTo(startX, startY);
    }
}
