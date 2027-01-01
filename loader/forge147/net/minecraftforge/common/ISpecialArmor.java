package net.minecraftforge.common;

public interface ISpecialArmor extends ArmorCallbacks {
    final class ArmorProperties {
        public int Priority, AbsorbMax, Slot;
        public double AbsorbRatio;
        public ArmorProperties(int priority, double ratio, int maximum) {
            Priority = priority;
            AbsorbMax = maximum;
            AbsorbRatio = ratio;
        }
    }
}
