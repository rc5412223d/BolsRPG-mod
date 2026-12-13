package tw.bols.rpg;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Monster;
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
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            RpgPlayerData data = PlayerDataStore.get(handler.player.getUUID());
            data.playerName = handler.player.getName().getString();
            RpgEquipment.applyPlayerAttributes(handler.player);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(entity instanceof Monster)) return;
            if (!(damageSource.getEntity() instanceof ServerPlayer player)) return;

            RpgPlayerData data = PlayerDataStore.get(player.getUUID());
            data.playerName = player.getName().getString();
            data.monsterKills++;
            int awardedExperience = 12 + Math.min(6, data.intelligence / 20);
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
