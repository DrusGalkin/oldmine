import java.awt.image.BufferedImage;

/** Trial summons use Alpha entity AI. Persist the variant on the entity, not its numeric mob ID. */
public final class DivineSummon extends di {
    static final String[] SKINS={"hellspider","junglespider","enderSpider","aridwarrior",
        "enchantedWarrior","enchantedArcher","mythrilArcher","FrozenArcher"};
    static final String[] NAMES={"Адский паук","Паук джунглей","Паук Края","Воин пустыни",
        "Зачарованный воин","Зачарованный лучник","Мифриловый лучник","Ледяной лучник"};
    static final int FIRST=9000;
    private static final int[] HEALTH={120,120,45,100,430,430,430,120};
    private static final int[] DAMAGE={16,16,5,5,30,30,30,30};
    private static final int[] COLORS={0xd74020,0x6ab439,0x9240d1,0xe89c35,0x3c88e7,0x28c887,0xd66ddb,0x80e5ff};
    private final int kind;

    DivineSummon(int index) {
        super(FIRST+index-256);
        kind=index;
        a(236+index);
    }

    static void paint(BufferedImage image) {
        if(di.c[FIRST]==null) return;
        for(int i=0;i<SKINS.length;i++) {
            int tile=236+i;
            for(int y=0;y<16;y++) for(int x=0;x<16;x++) {
                int d=Math.abs(7-x)+Math.abs(7-y);
                int color=d>7?0:d==7?0xff21172c:d==6?0xffedc36a:d==5?0xff302539:
                    y==6 && (x==5 || x==9)?0xffffffff:0xff000000|COLORS[i];
                image.setRGB(tile%16*16+x,tile/16*16+y,color);
            }
        }
    }

    private static void variant(ge entity,int kind) {
        entity.u="/mob/"+SKINS[kind]+".png";
        ((dq)entity).e=DAMAGE[kind];
    }
    public static void save(ge entity,hm tag) {
        if(!(entity instanceof dq)) return;
        for(int i=0;i<SKINS.length;i++)
            if(("/mob/"+SKINS[i]+".png").equals(entity.u)) tag.a("OldmineDivine",i+1);
    }
    public static void load(ge entity,hm tag) {
        int kind=tag.e("OldmineDivine")-1;
        if(kind>=0 && kind<SKINS.length && entity instanceof dq && di.c[FIRST]!=null) variant(entity,kind);
    }
    @Override public boolean a(ev stack,dm player,cn world,int x,int y,int z,int side) {
        if(side!=1 || world.a(x,y+1,z)!=0 || world.a(x,y+2,z)!=0) return false;
        dq mob=kind<3 ? new ax(world) : kind<5 ? new mb(world) : new cw(world);
        variant(mob,kind);
        mob.E=HEALTH[kind];
        mob.c(x+0.5,y+1.01,z+0.5,180F,0F);
        if(!world.a(mob)) return false;
        stack.a--;
        return true;
    }
}
