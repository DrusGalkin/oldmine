/** Use the installed Alpha model and animation for built-in model families. */
abstract class NativeModel extends axa {
    private final fo model;
    NativeModel(fo model) { this.model=model; }
    @Override public void a(lq actor,float phase,float stride,float time,float yaw,float pitch,float scale) {
        model.j=p;
        model.k=q;
        model.b(phase,stride,time,yaw,pitch,scale);
    }
}
