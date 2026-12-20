import sas.*;

/**
 * Oberklasse fuer alle Hindernisse auf der Piste.
 *
 * <p>Jede Unterklasse (z.B. {@link Weihnachtsbaum}, {@link Geschenk},
 * {@link Schneemann}, {@link Zuckerstange}) baut in ihrem Konstruktor ihr
 * Aussehen aus einfachen Formen zusammen und fuegt sie mit
 * {@code figur.add(...)} hinzu. Alles, was fuer alle Hindernisse gleich ist
 * (bewegen, platzieren, Position abfragen), steht hier in der Oberklasse
 * und wird vererbt.</p>
 *
 * <p>Die Klasse ist {@code abstract}: Es kann kein "allgemeines" Hindernis
 * erzeugt werden, sondern nur konkrete Unterklassen.</p>
 *
 * <p><b>Neues Hindernis anlegen:</b></p>
 * <ol>
 *   <li>Neue Klasse mit {@code extends Hindernis} erstellen.</li>
 *   <li>Im Konstruktor Formen erzeugen und mit {@code figur.add(...)} hinzufuegen.
 *       Die Koordinaten beziehen sich dabei auf die linke obere Ecke (0, 0).</li>
 *   <li>In {@link Bahn#erzeugeHindernis(int)} einen neuen {@code case} ergaenzen
 *       und in {@link Strecke} die Konstante {@code ANZAHL_TYPEN} erhoehen.</li>
 * </ol>
 *
 * @author  (dein Name)
 * @version 2026-12-20
 */
public abstract class Hindernis
{
    /**
     * Das Aussehen des Hindernisses. Ein Sprite fasst mehrere Formen zusammen,
     * damit sie sich gemeinsam bewegen. {@code protected}, damit die
     * Unterklassen darauf zugreifen koennen.
     */
    protected Sprite figur;

    /**
     * Erzeugt ein leeres Hindernis. Die Unterklassen fuellen die
     * {@link #figur} anschliessend mit Formen.
     */
    public Hindernis()
    {
        figur = new Sprite();
    }

    /**
     * Bewegt das Hindernis senkrecht nach unten.
     *
     * @param dy Anzahl der Pixel, um die das Hindernis nach unten bewegt wird
     *           (ein negativer Wert bewegt es nach oben)
     */
    public void bewegen(double dy)
    {
        figur.move(0, dy);
    }

    /**
     * Setzt das Hindernis an eine neue Position.
     *
     * @param x x-Koordinate der linken oberen Ecke
     * @param y y-Koordinate der linken oberen Ecke
     */
    public void platzieren(double x, double y)
    {
        figur.moveTo(x, y);
    }

    /**
     * Prueft, ob das Hindernis unten komplett aus dem Fenster gefahren ist.
     *
     * @param fensterHoehe Hoehe des Spielfensters in Pixeln
     * @return {@code true}, wenn die Oberkante des Hindernisses unterhalb
     *         des Fensters liegt, sonst {@code false}
     */
    public boolean istUntenRaus(double fensterHoehe)
    {
        return figur.getShapeY() > fensterHoehe;
    }

    /**
     * Gibt die senkrechte Position des Hindernisses zurueck.
     *
     * @return y-Koordinate der Oberkante in Pixeln
     */
    public double getY()
    {
        return figur.getShapeY();
    }

    /**
     * Gibt die Breite des Hindernisses zurueck.
     *
     * @return Breite in Pixeln
     */
    public double getBreite()
    {
        return figur.getShapeWidth();
    }

    /**
     * Gibt die Hoehe des Hindernisses zurueck.
     *
     * @return Hoehe in Pixeln
     */
    public double getHoehe()
    {
        return figur.getShapeHeight();
    }

    /**
     * Gibt das Sprite des Hindernisses zurueck, z.B. fuer die Kollisionspruefung.
     *
     * @return das Sprite mit allen Formen des Hindernisses
     */
    public Sprite getFigur()
    {
        return figur;
    }
}
