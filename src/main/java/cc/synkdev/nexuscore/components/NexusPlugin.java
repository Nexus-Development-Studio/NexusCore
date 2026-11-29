package cc.synkdev.nexuscore.components;

import java.util.Map;

public interface NexusPlugin {
    String name();
    String ver();
    String dlLink();
    String prefix();
    @Deprecated(since = "2.3.0", forRemoval = true)
    default String lang() {
        return null;
    }
    Map<String, String> langMap();
    default String getLangUrl() {
        return "https://raw.githubusercontent.com/Nexus-Development-Studio/NexusTranslations/refs/heads/main/lang-pld/"+name()+"/lang.json";
    }
}
