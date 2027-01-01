import static org.lwjgl.opengl.GL11.*;

/** Short Russian slot descriptions for Alpha's original inventory screens. */
public final class ItemHints {
    private static String name(int id) {
        if (LoaderItems.labels.containsKey(id)) return LoaderItems.labels.get(id);
        if(id>=DivineSummon.FIRST && id<DivineSummon.FIRST+DivineSummon.NAMES.length)
            return "Призыв: "+DivineSummon.NAMES[id-DivineSummon.FIRST];
        switch(id) {
            case 5:return "Доски";
            case 15:return "Железная руда";
            case 50:return "Факел";
            case 54:return "Сундук";
            case 58:return "Верстак";
            case 61:return "Печь";
            case 257:return "Железная кирка";
            case 261:return "Лук";
            case 262:return "Стрела";
            case 263:return "Уголь";
            case 265:return "Железный слиток";
            case 280:return "Палка";
            case 319:return "Сырая свинина";
            case 320:return "Жареная свинина";
            case Realmite.RAW_SKEWER:return "Сырой шашлык - положите в печь";
            case Realmite.SHASHLIK:return "Шашлык - восстанавливает 5 сердец";
            case Realmite.ORE:return "Реалмитовая руда";
            case Realmite.INGOT:return "Слиток реалмита";
            case Realmite.PICKAXE:return "Реалмитовая кирка";
            case Realmite.AXE:return "Реалмитовый топор";
            case Realmite.HOE:return "Реалмитовая мотыга";
            case Realmite.SHOVEL:return "Реалмитовая лопата";
            case Realmite.SWORD:return "Реалмитовый меч";
            case Realmite.HELMET:return "Реалмитовый шлем";
            case Realmite.CHESTPLATE:return "Реалмитовый нагрудник";
            case Realmite.LEGGINGS:return "Реалмитовые поножи";
            case Realmite.BOOTS:return "Реалмитовые ботинки";
            default:return Divine.description(id);
        }
    }

    public static void draw(ee screen,int mouseX,int mouseY) {
        for(Object entry:screen.i) {
            mm slot=(mm)entry;
            if(!slot.a(mouseX,mouseY)) continue;
            ev stack=slot.b();
            if(stack==null) return;
            String text=name(stack.c);
            if(text==null) return;
            int width=screen.g.a(text);
            int x=Math.max(4,Math.min(mouseX+10,screen.c-width-5));
            int y=Math.max(5,mouseY-15);
            glPushAttrib(GL_ENABLE_BIT | GL_CURRENT_BIT);
            glDisable(GL_LIGHTING);
            glDisable(GL_DEPTH_TEST);
            screen.a(x-3,y-3,x+width+3,y+10,0xec160d21);
            screen.g.a(text,x,y,0xffefcd);
            glPopAttrib();
            return;
        }
    }
}
