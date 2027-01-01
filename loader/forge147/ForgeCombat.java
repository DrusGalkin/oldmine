import net.minecraftforge.common.ISpecialArmor;

public final class ForgeCombat implements AlphaCombat.Shield {
    private final su armor;
    private final ISpecialArmor effect;
    ForgeCombat(su armor) {
        this.armor = armor;
        effect = (ISpecialArmor)armor;
    }
    private static qx actor(dm player) {
        yc world = new ayp(AlphaCombat.world(player));
        return AlphaCombat.clientPlayer(player) ? new ays(world,player) : new qx(world,player);
    }
    public double absorption(ev stack, dm player, int damage, int slot) {
        ISpecialArmor.ArmorProperties props = effect.getProperties(actor(player),
                new ur(armor,stack.a,stack.d), new lh(), damage, slot);
        if (props.Priority != 0 || !Double.isFinite(props.AbsorbRatio) || props.AbsorbRatio < 0 || props.AbsorbMax < 0)
            throw new UnsupportedOperationException("Armor priorities or invalid absorption");
        return Math.min(props.AbsorbMax/25.0, props.AbsorbRatio*damage);
    }
    public void wear(ev stack, dm player, int damage, int slot) {
        double absorbed = absorption(stack,player,damage,slot);
        if (absorbed <= 0) return;
        ur copy = new ur(armor, stack.a, stack.d);
        effect.damageArmor(actor(player),copy,new lh(),Math.max(1,(int)absorbed),slot);
        stack.d = copy.j();
        stack.a = copy.a;
    }
    static void hit(vu sword, ev stack, ge target, dm attacker) {
        ur copy = new ur(sword,stack.a,stack.d);
        sword.a(copy, new md(new yc(AlphaCombat.world(target)),target), actor(attacker));
        stack.d = copy.j();
        stack.a = copy.a;
    }
}
