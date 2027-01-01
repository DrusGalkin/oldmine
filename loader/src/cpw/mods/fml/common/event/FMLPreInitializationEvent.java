package cpw.mods.fml.common.event;

import java.io.File;

public final class FMLPreInitializationEvent {
    private final File source, directory, suggested;
    public FMLPreInitializationEvent(File file, File config, String id) {
        source = file;
        directory = config;
        suggested = new File(config, id + ".cfg");
    }
    public File getSuggestedConfigurationFile() { return suggested; }
    public File getModConfigurationDirectory() { return directory; }
    public File getSourceFile() { return source; }
}
