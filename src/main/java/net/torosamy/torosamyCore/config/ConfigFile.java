package net.torosamy.torosamyCore.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ConfigFile {
    private static final String YAML_SUFFIX = ".yml";

    private final List<String> path;

    private final Plugin plugin;

    private final String fileName;

    public ConfigFile(Plugin plugin, String fileName, List<String> path) {
        this.plugin = plugin;
        this.fileName = fileName;
        this.path = path == null ? List.of() : List.copyOf(path);
    }

    public ConfigFile(Plugin plugin, String fileName) {
        this(plugin, fileName, null);
    }

    public YamlConfiguration getConfig() {
        return getConfig(true);
    }

    public YamlConfiguration getConfig(boolean saveResource) {
        File file = getFile(saveResource);
        return YamlConfiguration.loadConfiguration(file);
    }

    public Boolean exists() {
        File file = getFile(false);
        return file.exists();
    }

    public File getFile() {
        return getFile(true);
    }

    public File getFile(boolean saveResource) {
        String folderPath = plugin.getDataFolder() + File.separator;

        if (!this.path.isEmpty()) {
            folderPath += String.join(File.separator, this.path);

            File folder = new File(folderPath);
            if (!folder.exists()) {
                folder.mkdirs();
            }
        }

        File file = new File(folderPath, fileName);

        if (!file.exists() && saveResource) {
            saveResource(getResourceName());
        }

        return file;
    }

    // 目标文件不存在时从插件 jar 释放默认文件
    public boolean saveDefault() {
        if (getFile(false).exists()) {
            return false;
        }

        return saveResource(getResourceName());
    }

    public void save(YamlConfiguration config) {
        try {
            config.save(getFile());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // 读取插件 jar 内打包的默认配置文件，作为用户配置文件缺失项的兜底值
    @Nullable
    public YamlConfiguration getDefaultConfig() {
        try (InputStream stream = plugin.getResource(getResourceName())) {
            if (stream == null) {
                return null;
            }

            return YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            return null;
        }
    }

    public String getResourceName() {
        return this.path.isEmpty() ? fileName : String.join("/", this.path) + "/" + fileName;
    }

    // 当目录不存在或为空时，释放 jar 内同名目录下的全部 yml 默认文件
    public static void saveDefaultFolder(Plugin plugin, String folder) {
        File target = new File(plugin.getDataFolder(), folder.replace('/', File.separatorChar));

        String[] children = target.list();

        if (children != null && children.length > 0) {
            return;
        }

        target.mkdirs();

        for (String resourceName : listDefaultFiles(plugin, folder)) {
            saveResource(plugin, resourceName);
        }
    }

    // 列出 jar 内指定目录下的 yml 文件名
    public static List<String> listDefaultFiles(Plugin plugin, String folder) {
        try {
            URL location = plugin.getClass().getProtectionDomain().getCodeSource().getLocation();

            return listDefaultFiles(new File(location.toURI()), folder);
        } catch (Exception ignored) {
            return List.of();
        }
    }

    // 从插件 jar 或已解压的类目录中列出指定目录下的 yml 文件名
    public static List<String> listDefaultFiles(File source, String folder) {
        List<String> names = new ArrayList<>();

        String base = folder.replace('\\', '/');

        String prefix = base.endsWith("/") ? base : base + "/";

        try {
            if (source.isDirectory()) {
                File[] files = new File(source, prefix).listFiles();
                if (files == null) {
                    return names;
                }

                for (File file : files) {
                    if (file.isFile() && file.getName().endsWith(YAML_SUFFIX)) {
                        names.add(prefix + file.getName());
                    }
                }

                return names;
            }

            try (JarFile jar = new JarFile(source)) {
                jar.stream()
                        .map(JarEntry::getName)
                        .filter(name -> name.startsWith(prefix) && name.endsWith(YAML_SUFFIX))
                        .filter(name -> !name.substring(prefix.length()).contains("/"))
                        .forEach(names::add);
            }
        } catch (Exception ignored) {
        }

        return names;
    }

    private boolean saveResource(String resourceName) {
        return saveResource(plugin, resourceName);
    }

    private static boolean saveResource(Plugin plugin, String resourceName) {
        if (plugin.getResource(resourceName) == null) {
            return false;
        }

        plugin.saveResource(resourceName, false);

        return true;
    }
}
