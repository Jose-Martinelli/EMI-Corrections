package com.toothifruti.emicorrections.config;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Config em arquivo simples (lê cedo no MixinPlugin, antes dos mixins).
 * Caminho: {@code config/emicorrections/emicorrections.txt}
 */
public final class ModConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("EMI Corrections");

    private static final Path CONFIG_DIR = resolveConfigRoot().resolve("emicorrections");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("emicorrections.txt");

    public static final String KEY_JEMI_API = "jemi.api";
    public static final String KEY_JEMI_NULL_GUARD = "jemi.null_guard";
    public static final String KEY_ACCELERATOR_CLIENT_THREAD_BAKE = "accelerator.client_thread_bake";

    private static final Map<String, String> DEFAULTS = new LinkedHashMap<>();
    private static final Map<String, String> VALUES = new ConcurrentHashMap<>();

    private static volatile boolean loaded = false;

    static {
        DEFAULTS.put(KEY_JEMI_API, "true");
        DEFAULTS.put(KEY_JEMI_NULL_GUARD, "true");
        DEFAULTS.put(KEY_ACCELERATOR_CLIENT_THREAD_BAKE, "true");
        VALUES.putAll(DEFAULTS);
    }

    private ModConfig() {
    }

    /** Pasta config da instância (FMLPaths); cai para ./config se o FML ainda não tiver inicializado. */
    private static Path resolveConfigRoot() {
        try {
            return net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get();
        } catch (Throwable t) {
            return Path.of("config");
        }
    }

    public static synchronized void init() {
        if (loaded) {
            return;
        }
        try {
            Files.createDirectories(CONFIG_DIR);
            if (Files.exists(CONFIG_FILE)) {
                load();
            } else {
                save();
            }
            loaded = true;
            LOGGER.info("Config loaded from {}", CONFIG_FILE.toAbsolutePath());
        } catch (Exception e) {
            LOGGER.error("Failed to load config from {}; using defaults", CONFIG_FILE.toAbsolutePath(), e);
            VALUES.clear();
            VALUES.putAll(DEFAULTS);
            loaded = true;
        }
    }

    public static boolean isJemiApiEnabled() {
        return isTrue(KEY_JEMI_API);
    }

    public static boolean isJemiNullGuardEnabled() {
        return isTrue(KEY_JEMI_NULL_GUARD);
    }

    public static boolean isAcceleratorClientThreadBakeEnabled() {
        return isTrue(KEY_ACCELERATOR_CLIENT_THREAD_BAKE);
    }

    private static boolean isTrue(String key) {
        String value = VALUES.getOrDefault(key, DEFAULTS.getOrDefault(key, "true"));
        return "true".equalsIgnoreCase(value.trim())
                || "1".equals(value.trim())
                || "yes".equalsIgnoreCase(value.trim());
    }

    private static void load() throws IOException {
        Map<String, String> parsed = new LinkedHashMap<>(DEFAULTS);
        try (BufferedReader reader = Files.newBufferedReader(CONFIG_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int eq = trimmed.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = trimmed.substring(0, eq).trim();
                String value = trimmed.substring(eq + 1).trim();
                if (DEFAULTS.containsKey(key)) {
                    parsed.put(key, value);
                }
            }
        }
        VALUES.clear();
        VALUES.putAll(parsed);
    }

    private static void save() throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(CONFIG_FILE, StandardCharsets.UTF_8)) {
            writer.write("# EMI Corrections — options (true/false). Restart the game after changing.");
            writer.newLine();
            writer.write("#");
            writer.newLine();
            writer.write("# jemi.api — missing JEI 15.x methods in JEMI (setPosition, widgets, etc.)");
            writer.newLine();
            writer.write(KEY_JEMI_API + "=" + VALUES.getOrDefault(KEY_JEMI_API, DEFAULTS.get(KEY_JEMI_API)));
            writer.newLine();
            writer.write("#");
            writer.newLine();
            writer.write("# jemi.null_guard — prevents NPEs in JemiUtil.getStack with null ingredients");
            writer.newLine();
            writer.write(KEY_JEMI_NULL_GUARD + "=" + VALUES.getOrDefault(KEY_JEMI_NULL_GUARD, DEFAULTS.get(KEY_JEMI_NULL_GUARD)));
            writer.newLine();
            writer.write("#");
            writer.newLine();
            writer.write("# accelerator.client_thread_bake — runs the emi_accelerator bake on the client thread (C2ME)");
            writer.newLine();
            writer.write(KEY_ACCELERATOR_CLIENT_THREAD_BAKE + "="
                    + VALUES.getOrDefault(KEY_ACCELERATOR_CLIENT_THREAD_BAKE, DEFAULTS.get(KEY_ACCELERATOR_CLIENT_THREAD_BAKE)));
            writer.newLine();
        }
    }
}
