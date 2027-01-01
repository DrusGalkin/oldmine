package net.minecraftforge.common;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

/** Flat categories and scalar properties from the 1.4.7 Forge config format. */
public final class Configuration {
    public static final String CATEGORY_GENERAL = "general", CATEGORY_BLOCK = "block", CATEGORY_ITEM = "item";
    private final Path file;
    private final Map<String,Map<String,Property>> sections = new LinkedHashMap<>();
    private boolean invalid;

    public Configuration(File file) { this.file = file.toPath().toAbsolutePath(); }

    private static String key(String text) {
        String s = text.trim();
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) s = s.substring(1, s.length()-1);
        if (s.isEmpty() || s.matches("(?s).*[\"{}=\\r\\n].*")) throw new IllegalArgumentException("Invalid key " + s);
        return s;
    }

    private static String quote(String s) { return s.matches("[A-Za-z0-9._-]+") ? s : "\"" + s + "\""; }

    public void load() {
        sections.clear();
        invalid = true;
        String group = null;
        try {
            if (Files.exists(file)) for (String line : Files.readAllLines(file, UTF_8)) {
                String s = line.trim();
                if (s.isEmpty() || s.startsWith("#")) continue;
                if (group == null && s.endsWith("{")) {
                    group = key(s.substring(0, s.length()-1)).toLowerCase(Locale.ROOT);
                    sections.computeIfAbsent(group, k -> new LinkedHashMap<>());
                } else if (group != null && s.equals("}")) {
                    group = null;
                } else if (group != null && s.matches("[IBDS]:.+=.*")) {
                    int eq = s.indexOf('=');
                    String name = key(s.substring(2, eq));
                    Property p = new Property(name, s.charAt(0), s.substring(eq + 1).trim());
                    if (sections.get(group).putIfAbsent(name, p) != null)
                        throw new IllegalArgumentException("Duplicate property " + name);
                } else throw new IllegalArgumentException("Unsupported config line in " + file + ": " + s);
            }
            if (group != null) throw new IllegalArgumentException("Unclosed section " + group);
            invalid = false;
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private Property property(String group, String name, Object fallback, char type, String comment) {
        Property p = sections.computeIfAbsent(key(group).toLowerCase(Locale.ROOT), k -> new LinkedHashMap<>())
                .computeIfAbsent(key(name), k -> new Property(k, type, String.valueOf(fallback)));
        if (p.type != type) throw new IllegalArgumentException("Incorrect config type for " + name);
        p.comment = comment;
        return p;
    }

    public Property get(String g, String k, int v) { return get(g,k,v,null); }
    public Property get(String g, String k, boolean v) { return get(g,k,v,null); }
    public Property get(String g, String k, double v) { return get(g,k,v,null); }
    public Property get(String g, String k, String v) { return get(g,k,v,null); }
    public Property get(String g, String k, int v, String c) { return property(g,k,v,'I',c); }
    public Property get(String g, String k, boolean v, String c) { return property(g,k,v,'B',c); }
    public Property get(String g, String k, double v, String c) { return property(g,k,v,'D',c); }
    public Property get(String g, String k, String v, String c) { return property(g,k,v,'S',c); }
    // Shared within this Forge class loader. Explicit saved IDs are never silently moved.
    private static final BitSet reserved = new BitSet(32000);
    public static void reserveId(int id) {
        if (id < 0 || id >= 32000) throw new IllegalArgumentException("Invalid registry ID " + id);
        reserved.set(id);
    }

    private Property assign(String g,String k,int v,String c,int first,int limit,int offset) {
        Property prop = get(g,k,-1,c);
        int saved = prop.getInt();
        if (saved != -1) {
            if (saved < 0 || saved >= limit-offset) throw new IllegalArgumentException("Invalid ID for " + k);
            reserveId(saved+offset);
            return prop;
        }
        int id = v+offset;
        if (id < first || id >= limit || reserved.get(id)) id = reserved.previousClearBit(limit-1);
        if (id < first) throw new IllegalStateException("No IDs left for " + k);
        reserveId(id);
        prop.value = Integer.toString(id-offset);
        return prop;
    }

    public Property getBlock(String k, int v) { return getBlock("block",k,v,null); }
    public Property getBlock(String k, int v, String c) { return getBlock("block",k,v,c); }
    public Property getBlock(String g, String k, int v, String c) { return assign(g,k,v,c,256,4096,0); }
    public Property getBlock(String g, String k, int v) { return getBlock(g,k,v,null); }
    public Property getTerrainBlock(String g, String k, int v, String c) { return assign(g,k,v,c,1,256,0); }
    public Property getItem(String k, int v) { return getItem("item",k,v,null); }
    public Property getItem(String k, int v, String c) { return getItem("item",k,v,c); }
    public Property getItem(String g, String k, int v, String c) { return assign(g,k,v,c,4096,32000,256); }
    public Property getItem(String g, String k, int v) { return getItem(g,k,v,null); }

    public void save() {
        if (invalid) throw new IllegalStateException("Cannot overwrite unreadable configuration " + file);
        List<String> lines = new ArrayList<>();
        sections.forEach((g, map) -> {
            lines.add(quote(g) + " {");
            for (Property p : map.values()) {
                if (p.comment != null) lines.add("    # " + p.comment.replaceAll("[\\r\\n]+", " "));
                if (p.value.contains("\n") || p.value.contains("\r")) throw new IllegalArgumentException(p.name);
                lines.add("    " + p.type + ":" + quote(p.name) + "=" + p.value);
            }
            lines.add("}");
        });
        try {
            Files.createDirectories(file.getParent());
            Path temp = Files.createTempFile(file.getParent(), "oldmine-", ".tmp");
            try {
                Files.write(temp, lines, UTF_8);
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(temp); }
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
