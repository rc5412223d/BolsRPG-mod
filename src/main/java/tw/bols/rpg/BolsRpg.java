package tw.bols.rpg;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BolsRpg implements ModInitializer {
    public static final String MOD_ID = "bolsrpg";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PlayerDataStore.load();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                RpgCommands.register(dispatcher));

        ServerPlayerEvents.JOIN.register(player -> {
            RpgPlayerData data = PlayerDataStore.get(player.getUUID());
            data.playerName = player.getName().getString();
            RpgEquipment.applyPlayerAttributes(player);
            PlayerDataStore.save();
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                RpgEquipment.applyPlayerAttributes(newPlayer));

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity.getType().getCategory() != MobCategory.MONSTER) return;
            if (!(damageSource.getEntity() instanceof ServerPlayer player)) return;

            RpgPlayerData data = PlayerDataStore.get(player.getUUID());
            data.playerName = player.getName().getString();
            if (data.monsterKills < Long.MAX_VALUE) data.monsterKills++;
            int awardedExperience = 12 + Math.min(6, RpgEquipment.effectiveIntelligence(data) / 20);
            int gainedLevels = data.addExperience(awardedExperience);
            player.sendSystemMessage(Component.literal(
                    "§b[RPG] §f擊敗怪物：§a+" + awardedExperience + " 經驗"
                            + (gainedLevels > 0 ? " §6升級！目前等級 " + data.level : "")));
            PlayerDataStore.save();
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> PlayerDataStore.save());
        LOGGER.info("Bols RPG core initialized.");
    }
}
