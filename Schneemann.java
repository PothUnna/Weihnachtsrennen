import sas.*;
import java.awt.Color;

/**
 * Ein Schneemann mit Hut, Karottennase und Knoepfen als Hindernis.
 *
 * <p>Weil ein weisser Schneemann auf weissem Schnee kaum zu sehen waere,
 * liegt hinter Kopf und Bauch jeweils ein etwas groesserer blaugrauer
 * Kreis als Umriss. Der Schneemann ist etwa 52 Pixel breit und 87 Pixel hoch.</p>
 *
 * @author  (dein Name)
 * @version 2026-12-20
 */
public class Schneemann extends Hindernis
{
    /**
     * Erzeugt einen Schneemann. Er wird zunaechst bei (0, 0) gezeichnet
     * und spaeter vom Spiel mit {@link #platzieren(double, double)}
     * an seine eigentliche Position gesetzt.
     */
    public Schneemann()
    {
        super();
        Color schnee = Color.WHITE;
        Color rand = new Color(170, 185, 210);

        Circle bauchRand = new Circle(-1, 33, 26, rand);
        Circle bauch = new Circle(1, 35, 24, schnee);
        Circle kopfRand = new Circle(10, 9, 17, rand);
        Circle kopf = new Circle(12, 11, 15, schnee);

        Rectangle hutKrempe = new Rectangle(8, 10, 34, 4, Color.BLACK);
        Rectangle hut = new Rectangle(14, -6, 22, 17, Color.BLACK);

        Circle auge1 = new Circle(19, 19, 2, Color.BLACK);
        Circle auge2 = new Circle(28, 19, 2, Color.BLACK);

        // Karottennase: Dreieck mit Startpunkt (25, 25).
        // Die Punkte bei add(...) sind relativ zum Startpunkt!
        Polygon nase = new Polygon(25, 25, new Color(240, 120, 20));
        nase.add(12, 3);   // Spitze      -> (37, 28)
        nase.add(0, 5);    // untere Ecke -> (25, 30)

        Circle knopf1 = new Circle(23, 48, 2, Color.BLACK);
        Circle knopf2 = new Circle(23, 58, 2, Color.BLACK);
        Circle knopf3 = new Circle(23, 68, 2, Color.BLACK);

        figur.add(bauchRand);
        figur.add(bauch);
        figur.add(kopfRand);
        figur.add(kopf);
        figur.add(hutKrempe);
        figur.add(hut);
        figur.add(auge1);
        figur.add(auge2);
        figur.add(nase);
        figur.add(knopf1);
        figur.add(knopf2);
        figur.add(knopf3);
    }
}
