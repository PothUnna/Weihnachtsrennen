import sas.*;
import java.awt.Color;

/**
 * Weihnachtsrennen fuer zwei Spieler, von oben gesehen.
 *
 * <p>Zwei Schlitten fahren nebeneinander auf derselben Strecke um die Wette.
 * Unterwegs muessen sie Weihnachtsbaeumen, Geschenken, Schneemaennern und
 * Zuckerstangen ausweichen. Wer zuerst die Ziellinie erreicht, gewinnt.
 * Bei einem Zusammenstoss wird man ein Stueck zurueckgesetzt und steht
 * eine Sekunde still.</p>
 *
 * <p><b>Steuerung:</b></p>
 * <ul>
 *   <li>Spieler 1 (links):  A D lenken, W schneller, S langsamer</li>
 *   <li>Spieler 2 (rechts): &larr; &rarr; lenken, &uarr; schneller, &darr; langsamer</li>
 * </ul>
 *
 * <p><b>Warum ohne Threads?</b> In der Spielschleife werden in jedem Bild
 * zuerst die Tasten beider Spieler abgefragt und dann beide Bahnen einen
 * Schritt weiterbewegt. Das geht so schnell, dass es gleichzeitig wirkt.</p>
 *
 * <p><b>Starten:</b></p>
 * <ul>
 *   <li>BlueJ: Rechtsklick auf "Spiel" &rarr; {@code void main(String[] args)}</li>
 *   <li>VS Code: In dieser Datei ueber der main-Methode auf "Run" klicken.</li>
 * </ul>
 *
 * @author  (dein Name)
 * @version 2026-12-20
 */
public class Spiel
{
    /** Breite einer Bahn in Pixeln. Das Fenster ist doppelt so breit. */
    private static final int BAHN_BREITE = 450;

    /** Hoehe des Spielfensters in Pixeln. */
    private static final int HOEHE = 700;

    /**
     * Laenge der Strecke in Pixeln. Bei durchschnittlich ca. 9 Pixeln pro Bild
     * und 50 Bildern pro Sekunde dauert ein Rennen damit ungefaehr 75 Sekunden.
     */
    private static final double STRECKEN_LAENGE = 34000;

    /** Wartezeit pro Bild in Millisekunden (20 ms = ca. 50 Bilder pro Sekunde). */
    private static final int WARTEZEIT = 20;

    private View fenster;
    private Strecke strecke;
    private Bahn spieler1;
    private Bahn spieler2;
    private Text meldung;

    /**
     * Erzeugt das Spielfenster mit den Bahnen fuer beide Spieler.
     * Das Rennen beginnt erst nach dem Aufruf von {@link #starten()}.
     */
    public Spiel()
    {
        fenster = new View(2 * BAHN_BREITE, HOEHE, "Weihnachtsrennen");
        fenster.setBackgroundColor(new Color(245, 248, 255));

        strecke = new Strecke(STRECKEN_LAENGE);
        spieler1 = new Bahn(0, BAHN_BREITE, HOEHE, strecke, "Spieler 1 (WASD)");
        spieler2 = new Bahn(BAHN_BREITE, BAHN_BREITE, HOEHE, strecke, "Spieler 2 (Pfeile)");

        // Trennlinie zwischen den Bahnen
        new Rectangle(BAHN_BREITE - 2, 0, 4, HOEHE, new Color(120, 130, 160));

        // Zuletzt erzeugt, damit die Meldung ueber allem anderen liegt
        meldung = new Text(0, HOEHE / 2 - 40, "", new Color(180, 20, 20));
        meldung.setFontSansSerif(true, 32);
    }

    /**
     * Startet das Spiel. Die Methode laeuft endlos, ein Durchlauf ist ein Rennen:
     * Auf ENTER warten, Countdown, Spielschleife, Sieger anzeigen, von vorne.
     */
    public void starten()
    {
        while (true)
        {
            // Vorbereitung: neue Strecke, beide Spieler an den Start
            strecke.neuErzeugen();
            spieler1.zuruecksetzen();
            spieler2.zuruecksetzen();

            zeigeMeldung("ENTER = Start");
            warteAufEnter();
            countdown();

            long startZeit = System.currentTimeMillis();
            spielschleife();
            double sekunden = (System.currentTimeMillis() - startZeit) / 1000.0;

            // Wer ist weiter ueber die Ziellinie hinaus?
            if (spieler1.getUeberZiel() >= spieler2.getUeberZiel())
            {
                zeigeMeldung("Spieler 1 gewinnt!  " + String.format("%.1f", sekunden) + " s");
            }
            else
            {
                zeigeMeldung("Spieler 2 gewinnt!  " + String.format("%.1f", sekunden) + " s");
            }

            fenster.wait(1500);
            warteAufEnter();
        }
    }

    /**
     * Die Spielschleife. Ein Durchlauf ist ein Bild (ca. 1/50 Sekunde):
     * Tasten beider Spieler abfragen, beide Bahnen weiterfahren lassen, kurz warten.
     * Die Schleife endet, sobald ein Spieler im Ziel ist.
     */
    private void spielschleife()
    {
        while (!spieler1.istImZiel() && !spieler2.istImZiel())
        {
            // Spieler 1: W A S D 
            
            //Füge hier Code für die Steuerung von Spieler 1 ein.



            // Spieler 2: Pfeiltasten 
             
            //Füge hier den Code für die Steuerung von Spieler 2ein.
 


            // Beide fahren ein Bild weiter (inkl. Hindernisse und Crash-Pruefung)
            spieler1.schritt();
            spieler2.schritt();

            fenster.wait(WARTEZEIT);
        }
    }

    /**
     * Zeigt nacheinander 3, 2, 1 und "Los!" an, jeweils fuer eine Sekunde.
     */
    private void countdown()
    {
        for (int i = 3; i > 0; i--)
        {
            zeigeMeldung("" + i);
            fenster.wait(1000);
        }
        zeigeMeldung("Los!");
        fenster.wait(500);
        zeigeMeldung("");
    }

    /**
     * Zeigt einen Text ungefaehr in der Mitte des Fensters an.
     * Die Breite wird grob geschaetzt (ca. 17 Pixel pro Zeichen).
     *
     * @param text der anzuzeigende Text; ein leerer Text blendet die Meldung aus
     */
    private void zeigeMeldung(String text)
    {
        meldung.setText(text);
        double x = BAHN_BREITE - text.length() * 17 / 2.0;
        meldung.moveTo(Math.max(10, x), meldung.getShapeY());
    }

    /**
     * Wartet, bis die ENTER-Taste gedrueckt wird. Danach wird kurz pausiert,
     * damit ein einzelner Tastendruck nicht doppelt gezaehlt wird.
     */
    private void warteAufEnter()
    {
        fenster.keyBufferDelete();
        while (!fenster.keyEnterPressed())
        {
            fenster.wait(WARTEZEIT);
        }
        fenster.wait(200);
    }

    /**
     * Einstiegspunkt des Programms: erzeugt ein Spiel und startet es.
     *
     * @param args Kommandozeilenparameter (werden nicht verwendet)
     */
    public static void main(String[] args)
    {
        new Spiel().starten();
    }
}
