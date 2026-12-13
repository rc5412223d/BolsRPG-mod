package tw.bols.rpg;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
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
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                PlayerDataStore.get(handler.player.getUUID()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> PlayerDataStore.save());
        LOGGER.info("Bols RPG core initialized.");
    }
}
