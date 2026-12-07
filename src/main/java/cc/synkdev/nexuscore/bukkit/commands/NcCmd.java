package cc.synkdev.nexuscore.bukkit.commands;


import cc.synkdev.nexuscore.bukkit.manager.Lang;
import cc.synkdev.nexuscore.bukkit.NexusCore;
import cc.synkdev.nexuscore.bukkit.manager.UpdateChecker;
import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.io.*;

@CommandAlias("nc|nexuscore")
public class NcCmd extends BaseCommand {
    private final NexusCore core;
    public NcCmd(NexusCore core) {
        this.core = core;
    }

    @Subcommand("reload")
    @CommandPermission("nexuscore.command.reload")
    public void onReload(CommandSender sender) {
        core.loadConfig();
        sender.sendMessage(core.prefix()+ ChatColor.GREEN+ Lang.translate("reloaded", core));
    }

    @Subcommand("checkUpdates")
    @CommandPermission("nexuscore.command.checkupdates")
    public void onCheckUpdates(CommandSender sender) {
        boolean old = core.doAutoUpdate;
        core.doAutoUpdate = true;
        UpdateChecker.update(UpdateChecker.checkOutated());
        core.doAutoUpdate = old;
        sender.sendMessage(core.prefix()+Lang.translate("checkedUpdate", core));
    }
}
