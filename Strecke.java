import sas.*;

/**
 * Die Rennstrecke: eine zufaellig erzeugte, feste Folge von Hindernissen.
 *
 * <p>Beide {@link Bahn}en benutzen dieselbe Strecke. So haben beide Spieler
 * genau dieselben Hindernisse an denselben Stellen und das Rennen ist fair.</p>
 *
 * <p>Fuer jedes Hindernis werden drei Werte gespeichert:</p>
 * <ul>
 *   <li><b>Position</b>: bei welcher gefahrenen Strecke (in Pixeln) das
 *       Hindernis den Schlitten erreicht,</li>
 *   <li><b>Typ</b>: welche Art von Hindernis (siehe {@link Bahn#erzeugeHindernis(int)}),</li>
 *   <li><b>x-Anteil</b>: wo es waagrecht steht, als Zahl von 0.0 (ganz links)
 *       bis 1.0 (ganz rechts).</li>
 * </ul>
 *
 * @author  (dein Name)
 * @version 2026-12-20
 */
public class Strecke
{
    /** Anzahl der verschiedenen Hindernis-Typen. */
    public static final int ANZAHL_TYPEN = 4;

    /** Kleinster Abstand zwischen zwei Hindernissen in Pixeln. */
    private static final int MIN_ABSTAND = 140;

    /** Groesster Abstand zwischen zwei Hindernissen in Pixeln. */
    private static final int MAX_ABSTAND = 260;

    /** Laenge der hindernisfreien Strecke am Anfang in Pixeln. */
    private static final int FREI_AM_START = 700;

    /** Laenge der hindernisfreien Zielgeraden am Ende in Pixeln. */
    private static final int FREI_AM_ZIEL = 600;

    private double laenge;
    private int anzahl;
    private double[] position;
    private int[] typ;
    private double[] xAnteil;

    /**
     * Erzeugt eine neue, zufaellige Strecke.
     *
     * @param laenge Gesamtlaenge der Strecke vom Start bis zur Ziellinie in Pixeln
     */
    public Strecke(double laenge)
    {
        this.laenge = laenge;
        neuErzeugen();
    }

    /**
     * Wuerfelt eine neue Hindernisfolge aus. Die alte wird dabei ersetzt.
     */
    public void neuErzeugen()
    {
        int maxAnzahl = (int) (laenge / MIN_ABSTAND) + 1;
        position = new double[maxAnzahl];
        typ = new int[maxAnzahl];
        xAnteil = new double[maxAnzahl];
        anzahl = 0;

        double p = FREI_AM_START;
        while (p < laenge - FREI_AM_ZIEL)
        {
            position[anzahl] = p;
            typ[anzahl] = Tools.randomNumber(0, ANZAHL_TYPEN - 1);
            xAnteil[anzahl] = Math.random();
            anzahl++;
            p = p + Tools.randomNumber(MIN_ABSTAND, MAX_ABSTAND);
        }
    }

    /**
     * Gibt die Laenge der Strecke zurueck.
     *
     * @return Gesamtlaenge der Strecke in Pixeln
     */
    public double getLaenge()
    {
        return laenge;
    }

    /**
     * Gibt zurueck, wie viele Hindernisse auf der Strecke stehen.
     *
     * @return Anzahl der Hindernisse auf der Strecke
     */
    public int getAnzahl()
    {
        return anzahl;
    }

    /**
     * Gibt zurueck, an welcher Stelle der Strecke ein Hindernis steht.
     *
     * @param i Nummer des Hindernisses (0 bis {@code getAnzahl() - 1})
     * @return gefahrene Strecke in Pixeln, bei der das Hindernis den Schlitten erreicht
     */
    public double getPosition(int i)
    {
        return position[i];
    }

    /**
     * Gibt zurueck, welche Art von Hindernis es ist.
     *
     * @param i Nummer des Hindernisses (0 bis {@code getAnzahl() - 1})
     * @return Typ des Hindernisses (0 bis {@code ANZAHL_TYPEN - 1})
     */
    public int getTyp(int i)
    {
        return typ[i];
    }

    /**
     * Gibt zurueck, wo das Hindernis waagrecht steht.
     *
     * @param i Nummer des Hindernisses (0 bis {@code getAnzahl() - 1})
     * @return waagrechte Lage von 0.0 (ganz links) bis 1.0 (ganz rechts)
     */
    public double getXAnteil(int i)
    {
        return xAnteil[i];
    }
}
