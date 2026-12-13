package tw.bols.rpg;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerDataStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, RpgPlayerData>>() {}.getType();
    private static final Map<UUID, RpgPlayerData> PLAYERS = new ConcurrentHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("bolsrpg").resolve("players.json");
    private static boolean loadFailed = false;

    private PlayerDataStore() {}

    public static RpgPlayerData get(UUID uuid) {
        if (uuid == null) throw new IllegalArgumentException("Player UUID cannot be null");
        return PLAYERS.compute(uuid, (id, data) -> {
            if (data == null) data = new RpgPlayerData(id);
            data.normalize(id);
            return data;
        });
    }

    public static synchronized void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (!Files.exists(FILE)) return;
            try (Reader reader = Files.newBufferedReader(FILE)) {
                Map<String, RpgPlayerData> loaded = GSON.fromJson(reader, MAP_TYPE);
                if (loaded != null) {
                    loaded.forEach((id, data) -> {
                        if (id == null || data == null) {
                            BolsRpg.LOGGER.warn("忽略空白或無效的 RPG 玩家資料項目。");
                            return;
                        }
                        try {
                            UUID uuid = UUID.fromString(id);
                            data.normalize(uuid);
                            PLAYERS.put(uuid, data);
                        } catch (IllegalArgumentException | NullPointerException ignored) {
                            BolsRpg.LOGGER.warn("忽略無效的玩家 UUID：{}", id);
                        }
                    });
                }
            }
        } catch (Exception e) {
            loadFailed = true;
            BolsRpg.LOGGER.error("讀取 RPG 玩家資料失敗；為避免覆寫原始資料，已暫停自動儲存。", e);
        }
    }

    public static synchronized void save() {
        if (loadFailed) {
            BolsRpg.LOGGER.error("因玩家資料載入失敗，已略過儲存以保留原始 players.json。");
            return;
        }
        try {
            Files.createDirectories(FILE.getParent());
            Map<String, RpgPlayerData> output = new java.util.HashMap<>();
            PLAYERS.forEach((uuid, data) -> output.put(uuid.toString(), data));
            Path temp = FILE.resolveSibling("players.json.tmp");
            try (Writer writer = Files.newBufferedWriter(temp)) {
                GSON.toJson(output, writer);
            }
            try {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            BolsRpg.LOGGER.error("儲存 RPG 玩家資料失敗。", e);
        }
    }
}
