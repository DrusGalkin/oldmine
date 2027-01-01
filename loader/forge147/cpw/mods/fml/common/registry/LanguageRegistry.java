package cpw.mods.fml.common.registry;

import java.util.*;

public final class LanguageRegistry {
    private static final LanguageRegistry registry = new LanguageRegistry();
    private final Map<String,Properties> languages = new HashMap<>();
    public static LanguageRegistry instance() { return registry; }
    public static void addName(Object key,String value) { NameBridge.addName(key,value); }
    public void addNameForObject(Object object,String language,String value) {
        addStringLocalization(String.valueOf(object),language,value);
    }
    public String getStringLocalization(String key) { return getStringLocalization(key,"en_US"); }
    public String getStringLocalization(String key,String lang) {
        Properties data = languages.get(lang);
        return data == null ? "" : data.getProperty(key,"");
    }
    public void addStringLocalization(String key,String value) { addStringLocalization(key,"en_US",value); }
    public void addStringLocalization(String key,String lang,String value) {
        languages.computeIfAbsent(lang,k -> new Properties()).setProperty(key,value);
    }
    public void addStringLocalization(Properties entries,String lang) {
        languages.computeIfAbsent(lang,k -> new Properties()).putAll(entries);
    }
    public void addStringLocalization(Properties entries) { addStringLocalization(entries,"en_US"); }
}
