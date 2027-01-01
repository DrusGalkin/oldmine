package net.minecraftforge.common;

public final class Property {
    public String value, comment;
    final String name;
    final char type;
    Property(String name, char type, String value) {
        this.name = name;
        this.type = type;
        this.value = value;
    }
    public String getName() { return name; }
    public int getInt() { return getInt(-1); }
    public int getInt(int fallback) {
        try { return Integer.parseInt(value); } catch (NumberFormatException e) { return fallback; }
    }
    public boolean getBoolean(boolean fallback) {
        return "true".equalsIgnoreCase(value) || (!"false".equalsIgnoreCase(value) && fallback);
    }
    public double getDouble(double fallback) {
        try { return Double.parseDouble(value); } catch (NumberFormatException e) { return fallback; }
    }
}
