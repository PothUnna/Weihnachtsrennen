import sas.*;
import java.awt.Color;

/**
 * Ein Geschenkpaket mit Band und Schleife als Hindernis.
 *
 * <p>Die Farbe des Geschenkpapiers wird bei jedem neuen Geschenk zufaellig
 * aus Blau, Lila und Gruen ausgewaehlt. Das Paket ist etwa 44 Pixel breit
 * und 50 Pixel hoch.</p>
 *
 * @author  (dein Name)
 * @version 2026-12-20
 */
public class Geschenk extends Hindernis
{
    /**
     * Erzeugt ein Geschenk mit zufaelliger Papierfarbe. Es wird zunaechst
     * bei (0, 0) gezeichnet und spaeter vom Spiel mit
     * {@link #platzieren(double, double)} an seine eigentliche Position gesetzt.
     */
    public Geschenk()
    {
        super();
        Color[] farben = { new Color(40, 90, 200), new Color(150, 40, 170), new Color(30, 150, 80) };
        Color papier = farben[Tools.randomNumber(0, farben.length - 1)];
        Color band = Color.YELLOW;

        Rectangle paket = new Rectangle(0, 10, 44, 40, papier);
        Rectangle bandSenkrecht = new Rectangle(18, 10, 8, 40, band);
        Rectangle bandWaagrecht = new Rectangle(0, 26, 44, 8, band);

        Ellipse schleifeLinks = new Ellipse(8, 2, 14, 10, band);
        Ellipse schleifeRechts = new Ellipse(22, 2, 14, 10, band);
        Circle knoten = new Circle(18, 5, 4, band.darker());

        figur.add(paket);
        figur.add(bandSenkrecht);
        figur.add(bandWaagrecht);
        figur.add(schleifeLinks);
        figur.add(schleifeRechts);
        figur.add(knoten);
    }
}
