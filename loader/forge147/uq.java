/** Production tool material names. Additional materials can be created through EnumHelper. */
public final class uq {
    public static final uq a = new uq("WOOD",0,59,2,0,15), b = new uq("STONE",1,131,4,1,5),
            c = new uq("IRON",2,250,6,2,14), d = new uq("EMERALD",3,1561,8,3,10),
            e = new uq("GOLD",0,32,12,0,22);
    public up customCraftingMaterial;
    public int f() {
        if (this==a) return 5;
        if (this==b) return 4;
        if (this==c) return 265;
        if (this==d) return 264;
        if (this==e) return 266;
        return customCraftingMaterial==null ? 0 : customCraftingMaterial.cj;
    }
    private final String name;
    private final int level, uses, bonus, enchant;
    private final float speed;
    public uq(String name, int level, int uses, float speed, int bonus, int enchant) {
        this.name = name;
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.bonus = bonus;
        this.enchant = enchant;
    }
    public String name() { return name; }
    public int a() { return uses; }
    public float b() { return speed; }
    public int c() { return bonus; }
    public int d() { return level; }
    public int e() { return enchant; }
}
