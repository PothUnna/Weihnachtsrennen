import sas.*;
import java.awt.Color;

/**
 * Ein Tannenbaum mit Stern und Kugeln als Hindernis.
 *
 * <p>Der Baum besteht aus drei uebereinanderliegenden gruenen Dreiecken,
 * einem braunen Stamm, einem gelben Stern an der Spitze und drei Kugeln.
 * Er ist etwa 50 Pixel breit und 74 Pixel hoch.</p>
 *
 * <p><b>Achtung bei {@link sas.Polygon}:</b> Die Punkte, die mit
 * {@code add(dx, dy)} hinzugefuegt werden, sind <i>relativ</i> zum
 * Startpunkt aus dem Konstruktor angegeben, nicht absolut.</p>
 *
 * @author  (dein Name)
 * @version 2026-12-20
 */
public class Weihnachtsbaum extends Hindernis
{
    /**
     * Erzeugt einen Weihnachtsbaum. Er wird zunaechst bei (0, 0) gezeichnet
     * und spaeter vom Spiel mit {@link #platzieren(double, double)}
     * an seine eigentliche Position gesetzt.
     */
    public Weihnachtsbaum()
    {
        super();
        Color gruen = new Color(20, 110, 40);

        Rectangle stamm = new Rectangle(20, 58, 10, 12, new Color(110, 60, 20));

        // Unteres, breitestes Dreieck: Spitze bei (25, 28), Ecken bei (0, 60) und (50, 60)
        Polygon unten = new Polygon(25, 28, gruen);
        unten.add(25, 32);    // rechte Ecke -> (50, 60)
        unten.add(-25, 32);   // linke Ecke  -> (0, 60)

        // Mittleres Dreieck: Spitze bei (25, 14), Ecken bei (5, 42) und (45, 42)
        Polygon mitte = new Polygon(25, 14, gruen);
        mitte.add(20, 28);
        mitte.add(-20, 28);

        // Oberes, kleinstes Dreieck: Spitze bei (25, 2), Ecken bei (10, 26) und (40, 26)
        Polygon oben = new Polygon(25, 2, gruen);
        oben.add(15, 24);
        oben.add(-15, 24);

        Circle stern = new Circle(21, -4, 4, Color.YELLOW);
        Circle kugel1 = new Circle(12, 50, 3, Color.RED);
        Circle kugel2 = new Circle(32, 46, 3, Color.YELLOW);
        Circle kugel3 = new Circle(22, 32, 3, Color.RED);

        figur.add(stamm);
        figur.add(unten);
        figur.add(mitte);
        figur.add(oben);
        figur.add(stern);
        figur.add(kugel1);
        figur.add(kugel2);
        figur.add(kugel3);
    }
}
