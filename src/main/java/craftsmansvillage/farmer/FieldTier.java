package craftsmansvillage.farmer;

/** Ausbaustufen des Felds in der Reihenfolge, in der sie eingebaut werden. */
public enum FieldTier {

    BASE(11, null),
    GOLD(14, "ingotGold"),
    DIAMOND(17, "gemDiamond"),
    EMERALD(21, "gemEmerald");

    /** Kantenlaenge des Felds. */
    public final int fieldSize;
    /** Material des Upgrades im Erzlexikon; die Grundform hat keines. */
    public final String material;

    FieldTier(int fieldSize, String material) {
        this.fieldSize = fieldSize;
        this.material = material;
    }

    public static FieldTier byIndex(int index) {
        return values()[Math.max(0, Math.min(values().length - 1, index))];
    }

    /** Die naechste Stufe oder null nach der letzten. */
    public FieldTier next() {
        return this == EMERALD ? null : values()[ordinal() + 1];
    }
}
