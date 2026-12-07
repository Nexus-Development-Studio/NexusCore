package cc.synkdev.nexuscore.bukkit.objects;

import java.io.File;

public record PluginUpdate(String num, String plugin, String dl, File current) {
}
