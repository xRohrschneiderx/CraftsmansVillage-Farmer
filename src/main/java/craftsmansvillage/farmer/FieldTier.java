package craftsmansvillage.farmer;

import java.util.Locale;

import net.minecraft.init.Blocks;

/** Ausbaustufen der FarmersBox in der Reihenfolge, in der sie eingebaut werden. */
public enum FieldTier {

    BASE(0, 11, null, null, 1),
    IRON(4, 13, "ingotIron", "plateIron", 1),
    GOLD(1, 15, "ingotGold", "plateGold", 2),
    OBSIDIAN(5, 17, Blocks.obsidian, "plateObsidian", 2),
    DIAMOND(2, 19, "gemDiamond", "plateDiamond", 3),
    EMERALD(3, 21, "gemEmerald", "plateEmerald", 3),
    RUBY(6, 23, "gemRuby", "plateRuby", 4),
    TANZANITE(7, 26, "gemTanzanite", "plateTanzanite", 5);

    private static final int SHANKS_PER_WORKER = 100;

    /** Feste Nummer in Spielstaenden; 1 bis 3 stammen aus Version 1.0 und duerfen sich nie aendern. */
    public final int id;
    /** Kantenlaenge des Felds. */
    public final int fieldSize;
    /** Material des Upgrades (Block oder Name im Erzlexikon); die Grundform hat keines. */
    public final Object material;
    /** Dasselbe Material als GregTech-Platte. */
    public final String plate;
    /**
     * Spannung in GT New Horizons, 1 = LV bis 5 = IV. Richtet sich nach dem Crop Manager aus CropsNH mit etwa gleich
     * grossem Bereich: LV 11x11, MV 15x15, HV 19x19, EV 23x23, IV 27x27.
     */
    public final int voltage;

    FieldTier(int id, int fieldSize, Object material, String plate, int voltage) {
        this.id = id;
        this.fieldSize = fieldSize;
        this.material = material;
        this.plate = plate;
        this.voltage = voltage;
    }

    /** Die Grundform fuer unbekannte Nummern. */
    public static FieldTier byId(int id) {
        for (FieldTier tier : values()) if (tier.id == id) return tier;
        return BASE;
    }

    /** Die naechste Stufe oder null nach der letzten. */
    public FieldTier next() {
        return ordinal() + 1 < values().length ? values()[ordinal() + 1] : null;
    }

    /** So viele Dorfbewohner duerfen gleichzeitig arbeiten: einer, mit jeder zweiten Stufe einer mehr. */
    public int maxWorkers() {
        return 1 + ordinal() / 2;
    }

    /** Groesse des Essenstanks in Keulen; er waechst zusammen mit der Zahl der Dorfbewohner. */
    public int tankShanks() {
        return SHANKS_PER_WORKER * maxWorkers();
    }

    /** Ob diese Stufe einen weiteren Dorfbewohner und mehr Essensvorrat bringt. */
    public boolean addsWorker() {
        return this != BASE && maxWorkers() > values()[ordinal() - 1].maxWorkers();
    }

    /** Namensteil fuer Texte und Bilder. */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
