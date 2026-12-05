package app.kristallkammer.data

/** Ein bekanntes Mineral / ein bekannter Edelstein mit Grunddaten zum automatischen Ausfüllen. */
data class MineralInfo(
    val name: String,
    val hardness: String?,
    val crystalSystem: String?,
    val fact: String,
)

object Catalog {

    val forms = listOf(
        "Rohstein", "Trommelstein", "Kristallspitze", "Doppelender", "Stufe", "Druse / Geode",
        "Cluster", "Scheibe", "Kugel", "Pyramide", "Herz", "Handschmeichler", "Facettiert", "Schmuck", "Fossil",
    )

    val purities = listOf(
        "Lupenrein", "Sehr rein", "Leichte Einschlüsse", "Deutliche Einschlüsse", "Viele Einschlüsse",
    )

    val transparencies = listOf("Durchsichtig", "Durchscheinend", "Undurchsichtig")

    val acquisitions = listOf("Gefunden", "Gekauft", "Geschenkt", "Getauscht", "Geerbt")

    val crystalSystems = listOf(
        "Kubisch", "Tetragonal", "Hexagonal", "Trigonal", "Orthorhombisch", "Monoklin", "Triklin", "Amorph",
    )

    val colors = listOf(
        "Farblos", "Weiß", "Grau", "Schwarz", "Braun", "Rot", "Rosa", "Orange", "Gelb", "Grün",
        "Türkis", "Blau", "Violett", "Bunt", "Metallisch",
    )

    /** Kleines Steinlexikon – beim Tippen des Namens werden passende Einträge vorgeschlagen. */
    val minerals: List<MineralInfo> = listOf(
        MineralInfo("Achat", "6,5–7", "Trigonal", "Achate entstehen in Hohlräumen von Vulkangestein – Schicht für Schicht."),
        MineralInfo("Amazonit", "6–6,5", "Triklin", "Ein grüner Feldspat, benannt nach dem Amazonas."),
        MineralInfo("Amethyst", "7", "Trigonal", "Violette Quarz-Variante; die Farbe kommt von Eisen und natürlicher Strahlung."),
        MineralInfo("Ametrin", "7", "Trigonal", "Halb Amethyst, halb Citrin – in einem einzigen Kristall."),
        MineralInfo("Apatit", "5", "Hexagonal", "Steht auf der Mohs-Skala genau bei 5 und ist ein Baustoff unserer Zähne."),
        MineralInfo("Aquamarin", "7,5–8", "Hexagonal", "Meerwasserblauer Beryll – Verwandter des Smaragds."),
        MineralInfo("Aventurin", "7", "Trigonal", "Glitzert durch winzige Glimmerplättchen im Quarz."),
        MineralInfo("Azurit", "3,5–4", "Monoklin", "Tiefblaues Kupfermineral, früher als Malfarbe verwendet."),
        MineralInfo("Baryt", "3–3,5", "Orthorhombisch", "Auffällig schwer für seine Größe."),
        MineralInfo("Bergkristall", "7", "Trigonal", "Reiner, klarer Quarz – eines der häufigsten Minerale der Erde."),
        MineralInfo("Bernstein", "2–2,5", "Amorph", "Kein Stein, sondern versteinertes Baumharz – oft Millionen Jahre alt."),
        MineralInfo("Calcit", "3", "Trigonal", "Durch klaren Calcit sieht man alles doppelt (Doppelbrechung)."),
        MineralInfo("Chalcedon", "6,5–7", "Trigonal", "Mikrokristalliner Quarz mit wachsartigem Glanz."),
        MineralInfo("Chrysokoll", "2–4", null, "Blaugrünes Kupfermineral, oft zusammen mit Malachit."),
        MineralInfo("Citrin", "7", "Trigonal", "Gelber Quarz; viele Citrine im Handel sind gebrannte Amethyste."),
        MineralInfo("Coelestin", "3–3,5", "Orthorhombisch", "Der Name kommt vom lateinischen „caelestis“ – himmlisch."),
        MineralInfo("Diamant", "10", "Kubisch", "Das härteste natürliche Mineral – reiner Kohlenstoff."),
        MineralInfo("Dolomit", "3,5–4", "Trigonal", "Hat einem ganzen Gebirge seinen Namen gegeben."),
        MineralInfo("Fluorit", "4", "Kubisch", "Leuchtet unter UV-Licht oft – daher das Wort „Fluoreszenz“."),
        MineralInfo("Galenit (Bleiglanz)", "2,5", "Kubisch", "Bildet oft perfekte, silbrig glänzende Würfel."),
        MineralInfo("Granat", "6,5–7,5", "Kubisch", "Kristalle sehen oft aus wie kleine Fußbälle (Rhombendodekaeder)."),
        MineralInfo("Hämatit", "5,5–6,5", "Trigonal", "Hinterlässt auf rauem Porzellan einen roten Strich – obwohl er grau aussieht."),
        MineralInfo("Howlith", "3,5", "Monoklin", "Weiß mit grauen Adern, wird oft blau gefärbt als Türkis-Imitat verkauft."),
        MineralInfo("Jade (Jadeit)", "6,5–7", "Monoklin", "Extrem zäh – wurde früher für Werkzeuge verwendet."),
        MineralInfo("Jaspis", "6,5–7", "Trigonal", "Undurchsichtiger, bunter Quarz mit vielen Mustern."),
        MineralInfo("Karneol", "6,5–7", "Trigonal", "Orangeroter Chalcedon, schon im alten Ägypten beliebt."),
        MineralInfo("Kunzit", "6,5–7", "Monoklin", "Rosafarbener Spodumen, verblasst im Sonnenlicht."),
        MineralInfo("Labradorit", "6–6,5", "Triklin", "Schillert in Blau und Grün, wenn man ihn dreht (Labradoreszenz)."),
        MineralInfo("Lapislazuli", "5–5,5", null, "Ein Gestein; die goldenen Pünktchen sind Pyrit."),
        MineralInfo("Larimar", "4,5–5", "Triklin", "Kommt nur in der Dominikanischen Republik vor."),
        MineralInfo("Lepidolith", "2,5–3", "Monoklin", "Lila Glimmer, enthält das Element Lithium."),
        MineralInfo("Magnetit", "5,5–6,5", "Kubisch", "Ist selbst magnetisch!"),
        MineralInfo("Malachit", "3,5–4", "Monoklin", "Grün gebändertes Kupfermineral."),
        MineralInfo("Moldavit", "5,5", "Amorph", "Grünes Glas, entstanden beim Einschlag eines Meteoriten vor ca. 15 Mio. Jahren."),
        MineralInfo("Mondstein", "6–6,5", "Monoklin", "Zeigt einen bläulich-weißen Lichtschein wie Mondlicht."),
        MineralInfo("Obsidian", "5–5,5", "Amorph", "Natürliches vulkanisches Glas mit sehr scharfen Bruchkanten."),
        MineralInfo("Onyx", "6,5–7", "Trigonal", "Schwarz oder schwarz-weiß gebänderter Chalcedon."),
        MineralInfo("Opal", "5,5–6,5", "Amorph", "Enthält Wasser; Edelopal schillert in allen Regenbogenfarben."),
        MineralInfo("Peridot (Olivin)", "6,5–7", "Orthorhombisch", "Wurde sogar in Meteoriten gefunden."),
        MineralInfo("Pyrit", "6–6,5", "Kubisch", "„Katzengold“ – bildet manchmal perfekte Würfel."),
        MineralInfo("Quarz", "7", "Trigonal", "Ritzt Glas und ist Referenz für Härte 7 auf der Mohs-Skala."),
        MineralInfo("Rauchquarz", "7", "Trigonal", "Brauner bis schwarzer Quarz, gefärbt durch natürliche Strahlung."),
        MineralInfo("Rhodochrosit", "3,5–4", "Trigonal", "Rosa gebändert, Nationalstein Argentiniens."),
        MineralInfo("Rhodonit", "5,5–6,5", "Triklin", "Rosarot mit schwarzen Adern aus Manganoxid."),
        MineralInfo("Rosenquarz", "7", "Trigonal", "Rosa Quarz; bildet nur sehr selten echte Kristalle."),
        MineralInfo("Rubin", "9", "Trigonal", "Roter Korund – nach dem Diamanten eines der härtesten Minerale."),
        MineralInfo("Saphir", "9", "Trigonal", "Korund in allen Farben außer Rot – am bekanntesten in Blau."),
        MineralInfo("Schungit", "3,5", "Amorph", "Fast reiner Kohlenstoff aus Russland."),
        MineralInfo("Selenit (Gips)", "2", "Monoklin", "So weich, dass man ihn mit dem Fingernagel ritzen kann."),
        MineralInfo("Smaragd", "7,5–8", "Hexagonal", "Grüner Beryll; Einschlüsse nennt man „Jardin“ (Garten)."),
        MineralInfo("Sodalith", "5,5–6", "Kubisch", "Blau mit weißen Adern, ähnelt Lapislazuli."),
        MineralInfo("Spinell", "8", "Kubisch", "Wurde früher oft mit Rubin verwechselt."),
        MineralInfo("Tansanit", "6,5–7", "Orthorhombisch", "Kommt nur an einem Ort der Welt vor: in Tansania."),
        MineralInfo("Tigerauge", "7", "Trigonal", "Hat einen seidigen Lichtstreifen, der beim Drehen wandert."),
        MineralInfo("Topas", "8", "Orthorhombisch", "Referenzmineral für Härte 8 auf der Mohs-Skala."),
        MineralInfo("Turmalin", "7–7,5", "Trigonal", "Kann mehrfarbig sein – z. B. als „Wassermelonen-Turmalin“."),
        MineralInfo("Türkis", "5–6", "Triklin", "Einer der ältesten Schmucksteine der Menschheit."),
        MineralInfo("Unakit", "6–7", null, "Ein Gestein aus rosa Feldspat und grünem Epidot."),
        MineralInfo("Zirkon", "7,5", "Tetragonal", "Zirkone gehören zu den ältesten Mineralen der Erde – über 4 Mrd. Jahre."),
    )

    fun findMineral(name: String?): MineralInfo? {
        if (name.isNullOrBlank()) return null
        val n = name.trim()
        return minerals.firstOrNull { it.name.equals(n, ignoreCase = true) }
            ?: minerals.firstOrNull { it.name.substringBefore(" (").equals(n, ignoreCase = true) }
    }

    fun suggestMinerals(query: String): List<MineralInfo> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return minerals.filter { it.name.contains(q, ignoreCase = true) && !it.name.equals(q, ignoreCase = true) }
            .sortedBy { if (it.name.startsWith(q, ignoreCase = true)) 0 else 1 }
            .take(6)
    }
}
