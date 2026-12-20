import sas.*;
import java.awt.Color;

/**
 * Eine rot-weiss gestreifte Zuckerstange als Hindernis.
 *
 * <p>Der gerade Stiel besteht aus acht abwechselnd roten und weissen
 * Rechtecken, der Bogen oben aus fuenf kleinen Kreisen.
 * Die Zuckerstange ist etwa 33 Pixel breit und 70 Pixel hoch.</p>
 *
 * @author  (dein Name)
 * @version 2026-12-20
 */
public class Zuckerstange extends Hindernis
{
    /**
     * Erzeugt eine Zuckerstange. Sie wird zunaechst bei (0, 0) gezeichnet
     * und spaeter vom Spiel mit {@link #platzieren(double, double)}
     * an ihre eigentliche Position gesetzt.
     */
    public Zuckerstange()
    {
        super();
        Color rot = new Color(210, 20, 30);

        // Der gerade Stiel aus abwechselnd roten und weissen Stuecken
        for (int i = 0; i < 8; i++)
        {
            Color c = (i % 2 == 0) ? rot : Color.WHITE;
            figur.add(new Rectangle(24, 14 + i * 7, 9, 7, c));
        }

        // Der Bogen oben aus kleinen Kreisen, von rechts nach links
        figur.add(new Circle(23, 6, 5, Color.WHITE));
        figur.add(new Circle(16, 0, 5, rot));
        figur.add(new Circle(7, 0, 5, Color.WHITE));
        figur.add(new Circle(1, 6, 5, rot));
        figur.add(new Circle(1, 14, 5, Color.WHITE));
    }
}
