public final class sv {
    public static final sv a = new sv("CLOTH",5,new int[]{1,3,2,1},15),
            b = new sv("CHAIN",15,new int[]{2,5,4,1},12), c = new sv("IRON",15,new int[]{2,6,5,2},9),
            d = new sv("GOLD",7,new int[]{2,5,3,1},25), e = new sv("DIAMOND",33,new int[]{3,8,6,3},10);
    public up customCraftingMaterial;
    public int b() {
        if (this==a) return 334;
        if (this==b || this==c) return 265;
        if (this==d) return 266;
        if (this==e) return 264;
        return customCraftingMaterial==null ? 0 : customCraftingMaterial.cj;
    }
    private final String name;
    private final int multiplier, enchant;
    private final int[] defense;
    public sv(String name, int multiplier, int[] defense, int enchant) {
        if (defense.length != 4) throw new IllegalArgumentException("Expected 4 armor slots");
        this.name = name;
        this.multiplier = multiplier;
        this.defense = defense.clone();
        this.enchant = enchant;
    }
    public String name() { return name; }
    public int a(int slot) { return new int[]{11,16,15,13}[slot] * multiplier; }
    public int b(int slot) { return defense[slot]; }
    public int a() { return enchant; }
}
