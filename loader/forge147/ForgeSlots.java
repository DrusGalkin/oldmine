/** Common slot operations for in-memory Forge tile entities. */
public abstract class ForgeSlots extends any implements la {
    private final ur[] slots;
    ForgeSlots(int capacity) { slots=new ur[capacity]; }
    public int k_() { return slots.length; }
    public ur a(int index) { return slots[index]; }
    public ur a(int index,int amount) {
        ur stack = slots[index];
        if (stack==null || amount<=0) return null;
        if (amount>=stack.a) return a_(index);
        stack.a -= amount;
        ur split=new ur(stack.c,amount,stack.j());
        if (stack.d!=null) split.d=(bq)stack.d.b();
        return split;
    }
    public ur a_(int index) {
        ur result = slots[index];
        slots[index] = null;
        return result;
    }
    public void a(int index,ur stack) {
        if (stack!=null) stack.a = Math.min(stack.a,c());
        slots[index] = stack;
    }
    public int c() { return 64; }
    public boolean a_(qx player) { return false; }
    public void l_() {}
    public void f() {}
    public void a(bq data) {
        super.a(data);
        by items=data.m("Items");
        java.util.Arrays.fill(slots,null);
        for (int i=0;i<items.c();i++) {
            bq entry=(bq)items.b(i);
            int index=entry.c("Slot")&255;
            if (index<slots.length) a(index,ur.a((bq)entry.b()));
        }
    }
    public void b(bq data) {
        super.b(data);
        by items=new by();
        for (int i=0;i<slots.length;i++) if (slots[i]!=null) {
            bq entry=slots[i].b(new bq());
            entry.a("Slot",(byte)i);
            items.a(entry.b());
        }
        data.a("Items",items);
    }
}
