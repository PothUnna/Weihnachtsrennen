import sas.*;
import java.awt.Color;

/**
 * Eine Spielhaelfte des Rennens: Piste, Schlitten, Hindernisse und Ziellinie
 * eines Spielers.
 *
 * <p><b>Wie die Bewegung funktioniert:</b> Der Schlitten bleibt senkrecht immer
 * an derselben Stelle. Die Bahn merkt sich in {@link #gefahren}, wie weit der
 * Spieler schon gekommen ist. Daraus wird in jedem Bild berechnet, wo die
 * Hindernisse und die Ziellinie auf dem Bildschirm stehen
 * (siehe {@link #bildschirmY(double)}).</p>
 *
 * <p><b>Wiederverwendung der Hindernisse:</b> Die Strecke hat weit ueber hundert
 * Hindernisse, sichtbar sind aber immer nur wenige. Deshalb erzeugt jede Bahn
 * am Anfang einen festen Vorrat an Hindernis-Objekten und setzt sie immer
 * wieder neu ein, sobald sie unten aus dem Bild gefahren sind.</p>
 *
 * <p><b>Steuerung:</b> Die Bahn fragt selbst keine Tasten ab. Das macht die
 * Spielschleife in {@link Spiel} und ruft dann {@link #lenkeLinks()},
 * {@link #lenkeRechts()}, {@link #schneller()} oder {@link #langsamer()} auf.
 * Dass man nicht ueber den Rand faehrt, das Tempo in seinen Grenzen bleibt
 * und nach einem Crash nichts passiert, regelt die Bahn selbst.</p>
 *
 * <p><b>Crash:</b> Beruehrt der Schlitten ein Hindernis, wird er so weit
 * zurueckgesetzt, dass das Hindernis mit etwas Abstand vor ihm steht. Dann
 * steht er eine Sekunde still und faehrt langsam wieder los.</p>
 *
 * @author  (dein Name)
 * @version 2026-12-20
 */
public class Bahn
{
    /** Breite der Schneewaelle links und rechts in Pixeln. */
    private static final double RAND = 35;

    /** Abstand der Schlitten-Oberkante vom unteren Fensterrand in Pixeln. */
    private static final double SCHLITTEN_ABSTAND_UNTEN = 130;

    /** Tempo beim Start und nach einem Crash, in Pixeln pro Bild. */
    private static final double START_TEMPO = 5;

    /** Kleinstes Tempo in Pixeln pro Bild. Langsamer geht es nicht. */
    private static final double MIN_TEMPO = 3;

    /** Hoechstes Tempo in Pixeln pro Bild. */
    private static final double MAX_TEMPO = 14;

    /** Um so viel aendert sich das Tempo pro Bild, solange Gas oder Bremse gedrueckt ist. */
    private static final double BESCHLEUNIGUNG = 0.15;

    /** So viele Pixel bewegt sich der Schlitten pro Bild beim Lenken. */
    private static final double LENK_TEMPO = 7;

    /** Freier Platz zwischen Schlitten und Hindernis nach einem Crash, in Pixeln. */
    private static final double ABSTAND_NACH_CRASH = 100;

    /** So viele Bilder steht der Schlitten nach einem Crash still (50 Bilder = 1 Sekunde). */
    private static final int PAUSE_NACH_CRASH = 50;

    /**
     * So weit unterhalb des Fensters bleibt ein Hindernis noch "in Benutzung".
     * Muss groesser sein als das weiteste Zuruecksetzen bei einem Crash,
     * damit schon freigegebene Hindernisse nicht wieder ins Bild rutschen.
     */
    private static final double NACHLAUF = 400;

    /** So viele Hindernis-Objekte jedes Typs hat der Vorrat. */
    private static final int VORRAT_PRO_TYP = 6;

    /** Umrechnung von Pixeln pro Bild in die angezeigten km/h (nur zur Anzeige). */
    private static final double KMH_FAKTOR = 8;

    // --- Aufbau der Bahn ---
    private double xVersatz;
    private double breite;
    private double hoehe;
    private double schlittenY;
    private Strecke strecke;
    private String name;

    // --- Grafik ---
    private Schlitten schlitten;
    private Hindernis[] vorrat;
    private Circle[] schneeflecken;
    private Sprite ziellinie;
    private Text nameAnzeige;
    private Text tempoAnzeige;

    // --- Zustand waehrend des Rennens ---
    /** Zurueckgelegte Strecke in Pixeln. */
    private double gefahren;

    /** Aktuelles Tempo in Pixeln pro Bild. */
    private double tempo;

    /** Verbleibende Bilder Stillstand nach einem Crash (0 = faehrt). */
    private int pause;

    /** Nummer des naechsten Strecken-Hindernisses, das noch nicht im Bild ist. */
    private int naechsterEintrag;

    /** Hindernisse mit kleinerer Nummer sind schon passiert und zaehlen nicht mehr fuer Crashs. */
    private int sperrNummer;

    /**
     * Fuer jedes Objekt im Vorrat: welches Strecken-Hindernis es gerade darstellt,
     * oder -1, wenn es frei ist.
     */
    private int[] zeigtEintrag;

    /** Fuer jedes Objekt im Vorrat: sein Typ (siehe {@link #erzeugeHindernis(int)}). */
    private int[] typImVorrat;

    /**
     * Erzeugt eine Bahn mit allen Grafiken.
     *
     * @param xVersatz  x-Koordinate des linken Randes dieser Bahn im Fenster
     * @param breite    Breite der Bahn in Pixeln
     * @param hoehe     Hoehe des Fensters in Pixeln
     * @param strecke   die Strecke mit den Hindernissen (fuer beide Bahnen dieselbe)
     * @param name      Name des Spielers, wird oben angezeigt
     */
    public Bahn(double xVersatz, double breite, double hoehe,
                Strecke strecke, String name)
    {
        this.xVersatz = xVersatz;
        this.breite = breite;
        this.hoehe = hoehe;
        this.strecke = strecke;
        this.name = name;
        this.schlittenY = hoehe - SCHLITTEN_ABSTAND_UNTEN;

        // Reihenfolge wichtig: Was zuerst erzeugt wird, liegt ganz unten.
        zeichnePiste();
        ziellinie = erzeugeZiellinie();
        erzeugeVorrat();
        schlitten = new Schlitten(xVersatz + breite / 2 - 20, schlittenY);

        nameAnzeige = new Text(xVersatz + RAND + 8, 8, name, Color.DARK_GRAY);
        nameAnzeige.setFontSansSerif(true, 18);
        tempoAnzeige = new Text(xVersatz + RAND + 8, 32, "", Color.GRAY);
        tempoAnzeige.setFontSansSerif(false, 14);

        zuruecksetzen();
    }

    // ------------------------------------------------------------------
    //  Aufbau
    // ------------------------------------------------------------------

    /**
     * Zeichnet die Schneewaelle am Rand und erzeugt die Schneeflecken.
     */
    private void zeichnePiste()
    {
        Color wall = new Color(215, 225, 240);
        new Rectangle(xVersatz, 0, RAND, hoehe, wall);
        new Rectangle(xVersatz + breite - RAND, 0, RAND, hoehe, wall);

        schneeflecken = new Circle[20];
        for (int i = 0; i < schneeflecken.length; i++)
        {
            schneeflecken[i] = new Circle(zufallsXSchnee(), Tools.randomNumber(0, (int) hoehe),
                                          Tools.randomNumber(1, 3), new Color(200, 210, 230));
        }
    }

    /**
     * Erzeugt eine Ziellinie als Schachbrettmuster ueber die ganze Pistenbreite.
     *
     * @return die Ziellinie als Sprite
     */
    private Sprite erzeugeZiellinie()
    {
        Sprite linie = new Sprite();
        double feld = 15;
        int spalten = (int) ((breite - 2 * RAND) / feld);
        for (int zeile = 0; zeile < 2; zeile++)
        {
            for (int spalte = 0; spalte < spalten; spalte++)
            {
                Color c = ((zeile + spalte) % 2 == 0) ? Color.BLACK : Color.WHITE;
                linie.add(new Rectangle(xVersatz + RAND + spalte * feld, zeile * feld, feld, feld, c));
            }
        }
        return linie;
    }

    /**
     * Erzeugt den Vorrat an Hindernis-Objekten: von jedem Typ
     * {@link #VORRAT_PRO_TYP} Stueck. Alle sind zunaechst frei und
     * warten oberhalb des Fensters.
     */
    private void erzeugeVorrat()
    {
        int anzahl = Strecke.ANZAHL_TYPEN * VORRAT_PRO_TYP;
        vorrat = new Hindernis[anzahl];
        zeigtEintrag = new int[anzahl];
        typImVorrat = new int[anzahl];
        for (int i = 0; i < anzahl; i++)
        {
            typImVorrat[i] = i % Strecke.ANZAHL_TYPEN;
            vorrat[i] = erzeugeHindernis(typImVorrat[i]);
        }
    }

    /**
     * Erzeugt ein Hindernis des angegebenen Typs.
     * Fuer ein neues Hindernis hier einen weiteren {@code case} ergaenzen.
     *
     * @param typ Nummer des Typs (0 bis {@code Strecke.ANZAHL_TYPEN - 1})
     * @return das neue Hindernis
     */
    public static Hindernis erzeugeHindernis(int typ)
    {
        switch (typ)
        {
            case 0:  return new Weihnachtsbaum();
            case 1:  return new Geschenk();
            case 2:  return new Schneemann();
            default: return new Zuckerstange();
        }
    }

    // ------------------------------------------------------------------
    //  Rennen
    // ------------------------------------------------------------------

    /**
     * Setzt die Bahn fuer ein neues Rennen auf den Anfang zurueck.
     */
    public void zuruecksetzen()
    {
        gefahren = 0;
        tempo = START_TEMPO;
        pause = 0;
        naechsterEintrag = 0;
        sperrNummer = 0;
        for (int i = 0; i < vorrat.length; i++)
        {
            freigeben(i);
        }
        schlitten.zurueckZumStart();
        nameAnzeige.setText(name);
        aktualisiereAnsicht();
    }

    // ------------------------------------------------------------------
    //  Befehle fuer die Spielschleife
    // ------------------------------------------------------------------

    /**
     * Lenkt den Schlitten ein Stueck nach links, aber nicht ueber den Pistenrand.
     * Waehrend der Pause nach einem Crash passiert nichts.
     */
    public void lenkeLinks()
    {
        if (pause == 0)
        {
            schlitten.lenken(-LENK_TEMPO, xVersatz + RAND, xVersatz + breite - RAND);
        }
    }

    /**
     * Lenkt den Schlitten ein Stueck nach rechts, aber nicht ueber den Pistenrand.
     * Waehrend der Pause nach einem Crash passiert nichts.
     */
    public void lenkeRechts()
    {
        if (pause == 0)
        {
            schlitten.lenken(LENK_TEMPO, xVersatz + RAND, xVersatz + breite - RAND);
        }
    }

    /**
     * Erhoeht das Tempo ein wenig, hoechstens bis {@link #MAX_TEMPO}.
     * Waehrend der Pause nach einem Crash passiert nichts.
     */
    public void schneller()
    {
        if (pause == 0)
        {
            tempo = Math.min(MAX_TEMPO, tempo + BESCHLEUNIGUNG);
        }
    }

    /**
     * Verringert das Tempo ein wenig, hoechstens bis {@link #MIN_TEMPO}.
     * Waehrend der Pause nach einem Crash passiert nichts.
     */
    public void langsamer()
    {
        if (pause == 0)
        {
            tempo = Math.max(MIN_TEMPO, tempo - BESCHLEUNIGUNG);
        }
    }

    /**
     * Faehrt ein Bild weiter: Strecke erhoehen, Schnee und Hindernisse
     * neu positionieren und auf Zusammenstoesse pruefen.
     * Wird von der Spielschleife in {@link Spiel} etwa 50-mal pro Sekunde aufgerufen.
     * Nach einem Crash steht der Schlitten stattdessen still, bis die Pause vorbei ist.
     */
    public void schritt()
    {
        // Nach einem Crash: stillstehen und herunterzaehlen
        if (pause > 0)
        {
            pause--;
            if (pause == 0)
            {
                nameAnzeige.setText(name);
            }
            return;
        }

        gefahren = gefahren + tempo;
        bewegeSchnee();
        aktualisiereAnsicht();
        pruefeCrash();
    }

    /**
     * Bewegt die Schneeflecken um das aktuelle Tempo nach unten.
     * Unten herausgefallene Flecken kommen oben wieder herein.
     */
    private void bewegeSchnee()
    {
        for (Circle fleck : schneeflecken)
        {
            fleck.move(0, tempo);
            if (fleck.getShapeY() > hoehe)
            {
                fleck.moveTo(zufallsXSchnee(), -5);
            }
        }
    }

    /**
     * Setzt Hindernisse und Ziellinie an die Stelle, die zur gefahrenen
     * Strecke passt, und aktualisiert die Tempoanzeige.
     */
    private void aktualisiereAnsicht()
    {
        // Neue Hindernisse ins Spiel bringen, sobald sie oben ins Bild kommen
        while (naechsterEintrag < strecke.getAnzahl()
               && bildschirmY(strecke.getPosition(naechsterEintrag)) > -150)
        {
            int frei = freiesHindernis(strecke.getTyp(naechsterEintrag));
            if (frei >= 0)
            {
                zeigtEintrag[frei] = naechsterEintrag;
            }
            naechsterEintrag++;
        }

        // Alle benutzten Hindernisse positionieren
        for (int i = 0; i < vorrat.length; i++)
        {
            int e = zeigtEintrag[i];
            if (e < 0)
            {
                continue;
            }
            double y = bildschirmY(strecke.getPosition(e));
            if (y > hoehe + NACHLAUF)
            {
                freigeben(i);
            }
            else
            {
                double platz = breite - 2 * RAND - vorrat[i].getBreite();
                double x = xVersatz + RAND + strecke.getXAnteil(e) * platz;
                vorrat[i].platzieren(x, y);
            }
        }

        ziellinie.moveTo(xVersatz + RAND, bildschirmY(strecke.getLaenge()));
        tempoAnzeige.setText("Tempo: " + Math.round(tempo * KMH_FAKTOR) + " km/h");
    }

    /**
     * Prueft, ob der Schlitten ein Hindernis beruehrt, das noch vor ihm liegt.
     * Wenn ja, wird ein Crash ausgeloest.
     */
    private void pruefeCrash()
    {
        for (int i = 0; i < vorrat.length; i++)
        {
            int e = zeigtEintrag[i];
            if (e >= sperrNummer && schlitten.beruehrt(vorrat[i]))
            {
                crash(e, vorrat[i]);
                return;
            }
        }
    }

    /**
     * Setzt den Spieler nach einem Zusammenstoss so weit zurueck, dass das
     * Hindernis mit {@link #ABSTAND_NACH_CRASH} Pixeln Abstand vor dem
     * Schlitten steht, und startet die Pause.
     *
     * <p>Rechnung: Die Unterkante des Hindernisses liegt bei
     * {@code bildschirmY(position) + hoehe}. Sie soll bei
     * {@code schlittenY - ABSTAND_NACH_CRASH} liegen. Umgestellt ergibt das
     * {@code gefahren = position - hoeheHindernis - ABSTAND_NACH_CRASH}.</p>
     *
     * @param eintrag Nummer des getroffenen Hindernisses auf der Strecke
     * @param h       das getroffene Hindernis-Objekt
     */
    private void crash(int eintrag, Hindernis h)
    {
        gefahren = strecke.getPosition(eintrag) - h.getHoehe() - ABSTAND_NACH_CRASH;
        tempo = MIN_TEMPO;
        pause = PAUSE_NACH_CRASH;

        // Alles, was hinter dem getroffenen Hindernis liegt, ist schon passiert
        // und darf beim Zuruecksetzen nicht noch einmal einen Crash ausloesen.
        sperrNummer = eintrag;

        nameAnzeige.setText(name + "  -  CRASH!");
        aktualisiereAnsicht();
    }

    // ------------------------------------------------------------------
    //  Hilfsmethoden
    // ------------------------------------------------------------------

    /**
     * Rechnet eine Stelle auf der Strecke in eine y-Koordinate auf dem
     * Bildschirm um. Ein Hindernis mit Position {@code p} erreicht mit
     * seiner Oberkante genau dann den Schlitten, wenn {@code gefahren == p}.
     *
     * @param streckenPosition Stelle auf der Strecke in Pixeln
     * @return y-Koordinate auf dem Bildschirm (negativ = noch oberhalb des Fensters)
     */
    private double bildschirmY(double streckenPosition)
    {
        return schlittenY - (streckenPosition - gefahren);
    }

    /**
     * Sucht im Vorrat ein freies Hindernis des gewuenschten Typs.
     *
     * @param typ gewuenschter Typ
     * @return Nummer im Vorrat, oder -1, wenn keines frei ist
     */
    private int freiesHindernis(int typ)
    {
        for (int i = 0; i < vorrat.length; i++)
        {
            if (zeigtEintrag[i] < 0 && typImVorrat[i] == typ)
            {
                return i;
            }
        }
        return -1;
    }

    /**
     * Gibt ein Hindernis des Vorrats frei und parkt es oberhalb des Fensters.
     *
     * @param i Nummer im Vorrat
     */
    private void freigeben(int i)
    {
        zeigtEintrag[i] = -1;
        vorrat[i].platzieren(xVersatz + RAND, -1000);
    }

    /**
     * Bestimmt eine zufaellige Position fuer einen Schneefleck.
     *
     * @return zufaellige x-Koordinate fuer einen Schneefleck innerhalb dieser Bahn
     */
    private double zufallsXSchnee()
    {
        return Tools.randomNumber((int) xVersatz, (int) (xVersatz + breite));
    }

    /**
     * Prueft, ob dieser Spieler im Ziel ist.
     *
     * @return {@code true}, wenn der Schlitten die Ziellinie erreicht hat
     */
    public boolean istImZiel()
    {
        return gefahren >= strecke.getLaenge();
    }

    /**
     * Gibt an, wie weit der Schlitten schon ueber die Ziellinie hinaus ist.
     * Damit wird entschieden, wer gewinnt, wenn beide im selben Bild ankommen.
     *
     * @return Pixel hinter der Ziellinie (negativ = noch nicht im Ziel)
     */
    public double getUeberZiel()
    {
        return gefahren - strecke.getLaenge();
    }

    /**
     * Gibt den Namen des Spielers zurueck.
     *
     * @return Name des Spielers dieser Bahn
     */
    public String getName()
    {
        return name;
    }
}
