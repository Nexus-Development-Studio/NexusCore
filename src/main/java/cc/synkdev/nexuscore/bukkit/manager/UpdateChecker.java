package cc.synkdev.nexuscore.bukkit.manager;

import cc.synkdev.nexuscore.bukkit.NexusCore;
import cc.synkdev.nexuscore.bukkit.objects.PluginData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.Plugin;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class UpdateChecker {
    private UpdateChecker() {
        /* This utility class should not be instantiated */
    }

    private static final NexusCore core = NexusCore.getInstance();
    public static JSONObject readData() {
        try {
            URL url = URI.create("https://synkdev.cc/storage/versions.json").toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder content = new StringBuilder();
            String ln;
            while ((ln = in.readLine()) != null) {
                content.append(ln);
            }
            in.close();
            conn.disconnect();
            return new JSONObject(content.toString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<PluginData> checkOutated() {
        NexusCore.setPl(NexusCore.getInstance());
        core.getPlugins().clear();
        for (Plugin pl : Bukkit.getPluginManager().getPlugins()) {
            if (pl.getDescription().getAuthors().contains("Synk") || pl.getDescription().getAuthors().contains("NDS") || pl.getDescription().getAuthors().contains("Nexus Development Studio")) {
                if (!core.versions.containsKey(pl.getName())) core.versions.put(pl.getName(), pl.getDescription().getVersion());
                core.getPlugins().add(pl.getDescription().getName());
            }
        }

        return Utils.getPlugins().stream()
                .filter(pluginData -> core.getPlugins().contains(pluginData.getName()))
                .filter(pluginData -> !pluginData.getDisabled())
                .filter(pluginData -> pluginData.getVersionCurr() != null)
                .filter(pluginData -> !pluginData.getVersionCurr().endsWith("-DEV"))
                .filter(pluginData -> !pluginData.getVersionCurr().endsWith("-SNAPSHOT"))
                .filter(pluginData -> !pluginData.getVersionCurr().equals(pluginData.getVersionNew()))
                .toList();
    }
    public static void update(List<PluginData> list) {
        AtomicInteger downloaded = new AtomicInteger();
        for (PluginData pd : list) {
            AtomicBoolean doUpdate = new AtomicBoolean(true);
            try {
                File original = Utils.getFile(pd.getName());
                if (pd.getDl() == null || pd.getDl().isBlank()) continue;
                if (pd.getVersionNew().equals(core.versions.getOrDefault(pd.getName(), ""))) doUpdate.set(false);
                if (!pd.getDisabled() && !pd.getJavaVer().isEmpty()) {
                    pd.getJavaVer().forEach((integer, pluginUpdate) -> {
                        if (Runtime.version().feature() < integer) {
                            pd.setVersionNew(pluginUpdate.num());
                            pd.setDl(pluginUpdate.dl());
                            if (pd.getVersionNew().equals(pd.getVersionCurr())) {
                                doUpdate.set(false);
                            }
                        }
                    });
                }
                if (doUpdate.get()) {
                    if (pd.getPremium()) {
                        Utils.broadcastUpdate(pd);
                        continue;
                    }
                    URL url = URI.create(pd.getDl()).toURL();
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    boolean valid = true;

                    if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                        try (InputStream in = conn.getInputStream();
                             OutputStream out = Files.newOutputStream(new File(Utils.getFile(pd.getName()).getParentFile(), pd.getName() + ".jar").toPath())) {
                            Utils.debug("Downloading " + pd.getName() + " v" + pd.getVersionNew() + " from " + pd.getDl());

                            byte[] buffer = new byte[4096];
                            int read;
                            while ((read = in.read(buffer)) != -1) {
                                out.write(buffer, 0, read);
                            }
                            out.flush();
                            core.versions.put(pd.getName(), pd.getVersionNew());
                            downloaded.getAndIncrement();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        } catch (NullPointerException ee) {
                            Utils.debug("Auto-updater NPE");
                            if (core.context.errorTrackerService().isPresent()) {
                                core.context.errorTrackerService().get().globalErrorTracker().trackError(ee);
                            }
                            valid = false;
                        }

                    }
                    conn.disconnect();
                    File output = new File(Utils.getFile(pd.getName()).getParentFile(), pd.getName() + ".jar");
                    if (valid && !original.getName().equals(output.getName())) {
                        boolean deleted = original.delete();
                        if (!deleted) {
                            Utils.log(ChatColor.YELLOW + "Could not delete " + original.getName() + " (likely still in use), scheduling delete on exit");
                            original.deleteOnExit();
                        }
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        if (downloaded.get()>0) Utils.log(ChatColor.GOLD+"New plugin versions have been downloaded! Restart your server for the changes to apply.");
    }

}
