package net.minecraftforge.event;
public class Event {
    public enum Result { DENY, DEFAULT, ALLOW }
    private Result result=Result.DEFAULT;
    public Result getResult() { return result; }
    public void setResult(Result value) { result=java.util.Objects.requireNonNull(value); }
    private boolean canceled;
    public boolean isCanceled() { return canceled; }
    public void setCanceled(boolean value) { canceled = value; }
}
