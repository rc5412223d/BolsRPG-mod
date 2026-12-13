package tw.bols.rpg;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.Map;

/**
 * Accessory items use vanilla item IDs as carriers. The item_model component
 * selects the resource-pack appearance; custom_data identifies the server-side
 * RPG item and its fixed definition.
 */
public final class RpgEquipment {
    private static final String DATA_ID = "bolsrpg_item";
    private static final Map<String, Definition> DEFINITIONS = Map.of(
            "relic", new Definition(
                    "relic", "relic", "古代遺物", Items.AMETHYST_SHARD,
                    "bolsrpg:relic", 0, 0, 2, 1),
            "talisman", new Definition(
                    "talisman", "talisman", "海潮護符", Items.PRISMARINE_CRYSTALS,
                    "bolsrpg:talisman", 0, 2, 0, 2),
            "ring", new Definition(
                    "ring", "ring", "星光戒指", Items.GOLD_NUGGET,
                    "bolsrpg:ring", 1, 1, 0, 0)
    );

    private RpgEquipment() {}

    public static Definition get(String id) {
        return DEFINITIONS.get(id);
    }

    public static ItemStack createStack(String id) {
        Definition definition = get(id);
        if (definition == null) {
            throw new IllegalArgumentException("Unknown BolsRPG accessory: " + id);
        }

        ItemStack stack = new ItemStack(definition.baseItem());
        stack.set(DataComponents.MAX_STACK_SIZE, 1);
        stack.set(DataComponents.ITEM_MODEL, Identifier.parse(definition.modelId()));
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(definition.displayName()));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag ->
                tag.putString(DATA_ID, definition.id()));
        return stack;
    }

    public static Definition identify(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) return null;
        CompoundTag tag = customData.copyTag();
        if (!tag.contains(DATA_ID)) return null;
        return get(tag.getString(DATA_ID).orElse(""));
    }

    public static String getEquippedId(RpgPlayerData data, String slot) {
        if (data == null) return "";
        return switch (slot) {
            case "relic" -> safe(data.equippedRelic);
            case "talisman" -> safe(data.equippedTalisman);
            case "ring" -> safe(data.equippedRing);
            default -> "";
        };
    }

    public static void setEquippedId(RpgPlayerData data, String slot, String id) {
        switch (slot) {
            case "relic" -> data.equippedRelic = safe(id);
            case "talisman" -> data.equippedTalisman = safe(id);
            case "ring" -> data.equippedRing = safe(id);
            default -> throw new IllegalArgumentException("Unknown accessory slot: " + slot);
        }
    }

    public static StatBonus getBonuses(RpgPlayerData data) {
        int strength = 0;
        int agility = 0;
        int intelligence = 0;
        int vitality = 0;

        for (String slot : new String[]{"relic", "talisman", "ring"}) {
            Definition definition = get(getEquippedId(data, slot));
            if (definition == null) continue;
            strength += definition.strength();
            agility += definition.agility();
            intelligence += definition.intelligence();
            vitality += definition.vitality();
        }
        return new StatBonus(strength, agility, intelligence, vitality);
    }

    public static String displayName(String id) {
        Definition definition = get(id);
        return definition == null ? "空" : definition.displayName();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    public record Definition(
            String id,
            String slot,
            String displayName,
            Item baseItem,
            String modelId,
            int strength,
            int agility,
            int intelligence,
            int vitality
    ) {}

    public record StatBonus(int strength, int agility, int intelligence, int vitality) {}
}
