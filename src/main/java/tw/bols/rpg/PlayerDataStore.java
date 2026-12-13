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

    private PlayerDataStore() {}

    public static RpgPlayerData get(UUID uuid) {
        return PLAYERS.computeIfAbsent(uuid, RpgPlayerData::new);
    }

    public static synchronized void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (!Files.exists(FILE)) return;
            try (Reader reader = Files.newBufferedReader(FILE)) {
                Map<String, RpgPlayerData> loaded = GSON.fromJson(reader, MAP_TYPE);
                if (loaded != null) {
                    loaded.forEach((id, data) -> {
                        try {
                            UUID uuid = UUID.fromString(id);
                            if (data.uuid == null) data.uuid = uuid;
                            PLAYERS.put(uuid, data);
                        } catch (IllegalArgumentException ignored) {
                            BolsRpg.LOGGER.warn("忽略無效的玩家 UUID：{}", id);
                        }
                    });
                }
            }
        } catch (Exception e) {
            BolsRpg.LOGGER.error("讀取 RPG 玩家資料失敗。", e);
        }
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Map<String, RpgPlayerData> output = new ConcurrentHashMap<>();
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
