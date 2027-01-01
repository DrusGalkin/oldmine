public class ano extends ForgeSlots {
    private final java.util.Random random=new java.util.Random();
    public ano() { super(9); }
    public String b() { return "container.dispenser"; }
    public int i() {
        int selected=-1, seen=0;
        for (int i=0;i<k_();i++) if (a(i)!=null && random.nextInt(++seen)==0) selected=i;
        return selected;
    }
    public int a(ur stack) {
        for (int i=0;i<k_();i++) if (a(i)==null || a(i).c==0) {
            a(i,stack);
            return i;
        }
        return -1;
    }
}
