package cc.synkdev.nexuscore.bukkit.objects;

import java.util.HashMap;
import java.util.Map;

public interface NexusPlugin {
    /**
     * Get the name of the plugin.
     * @return The name of the plugin.
     */
    String name();

    /**
     * Get the version of the plugin.
     * @return The version of the plugin.
     */
    String ver();

    /**
     * Get the download link of the plugin. No direct download link, only a link to the plugin page.
     * @return The download link of the plugin.
     */
    String dlLink();

    /**
     * Get the prefix of the plugin. This is used for logging and messages. You may use Lang.translate() to translate the prefix.
     * @return The prefix of the plugin.
     */
    String prefix();
    /**
     * @deprecated since 2.3.0, for removal in future versions. Use getLangUrl() instead.
     * Get the language URL of the plugin.
     * @return The language URL of the plugin.
     */
    @Deprecated(since = "2.3.0", forRemoval = true)
    default String lang() {
        return null;
    }

    /**
     * The Map used for storing plugin translations.
     * @return The Map used for storing plugin translations.
     */
    Map<String, String> langMap();

    /**
     * Get the language URL of the plugin. This is used for loading translations from a remote source. The default implementation returns a URL based on the plugin name, but can be overridden to provide a custom URL.
     * @return The language URL of the plugin.
     */
    default String getLangUrl() {
        Map<String, String> langOverrides = new HashMap<>(Map.of("NexusAuctionHousePlus", "NexusAuctionHouse"));
        return "https://raw.githubusercontent.com/Nexus-Development-Studio/NexusTranslations/refs/heads/main/lang-pld/"+langOverrides.getOrDefault(name(),name())+"/lang.json";
    }
}
