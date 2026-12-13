package tw.bols.rpg;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.Map;

/**
 * Accessory items use vanilla item IDs as carriers. The item_model component
 * selects the resource-pack appearance; custom_data identifies the server-side
 * RPG item and its fixed definition.
 */
public final class RpgEquipment {
    private static final String DATA_ID = "bolsrpg_item";
    private static final Identifier STRENGTH_MODIFIER = Identifier.parse("bolsrpg:rpg_strength");
    private static final Identifier AGILITY_MODIFIER = Identifier.parse("bolsrpg:rpg_agility");
    private static final Identifier VITALITY_MODIFIER = Identifier.parse("bolsrpg:rpg_vitality");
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
        Definition definition = get(tag.getString(DATA_ID).orElse(""));
        if (definition == null || stack.getItem() != definition.baseItem()) return null;
        Identifier model = stack.get(DataComponents.ITEM_MODEL);
        if (model == null || !model.toString().equals(definition.modelId())) return null;
        return definition;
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

    public static int effectiveIntelligence(RpgPlayerData data) {
        if (data == null) return 1;
        return Math.max(1, data.intelligence + getBonuses(data).intelligence());
    }

    /**
     * Applies the RPG stats and equipped accessory bonuses as transient vanilla
     * attributes. The stable modifier identifiers prevent duplicate stacking.
     */
    public static void applyPlayerAttributes(ServerPlayer player) {
        RpgPlayerData data = PlayerDataStore.get(player.getUUID());
        StatBonus bonus = getBonuses(data);

        int effectiveStrength = Math.max(1, data.strength + bonus.strength());
        int effectiveAgility = Math.max(1, data.agility + bonus.agility());
        int effectiveVitality = Math.max(1, data.vitality + bonus.vitality());

        applyModifier(player, Attributes.ATTACK_DAMAGE, STRENGTH_MODIFIER,
                Math.min(20.0, (effectiveStrength - 1) * 0.2));
        applyModifier(player, Attributes.MOVEMENT_SPEED, AGILITY_MODIFIER,
                Math.min(0.15, (effectiveAgility - 1) * 0.001));
        applyModifier(player, Attributes.MAX_HEALTH, VITALITY_MODIFIER,
                Math.min(40.0, (effectiveVitality - 1) * 0.5));

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void applyModifier(ServerPlayer player, Holder<Attribute> attribute,
                                      Identifier id, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        if (amount <= 0.0) {
            instance.removeModifier(id);
            return;
        }
        instance.addOrUpdateTransientModifier(
                new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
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
