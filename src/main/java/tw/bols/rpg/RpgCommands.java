package tw.bols.rpg;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;

public final class RpgCommands {
    private RpgCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rpg")
            .executes(ctx -> help(ctx.getSource()))
            .then(Commands.literal("profile").executes(ctx -> profile(ctx.getSource())))
            .then(Commands.literal("stats").executes(ctx -> stats(ctx.getSource())))
            .then(Commands.literal("class")
                .then(Commands.literal("warrior").executes(ctx -> chooseClass(ctx.getSource(), "warrior")))
                .then(Commands.literal("mage").executes(ctx -> chooseClass(ctx.getSource(), "mage")))
                .then(Commands.literal("archer").executes(ctx -> chooseClass(ctx.getSource(), "archer")))
                .then(Commands.literal("assassin").executes(ctx -> chooseClass(ctx.getSource(), "assassin"))))
            .then(Commands.literal("allocate")
                .then(Commands.literal("strength").then(Commands.argument("points", IntegerArgument.integer(1, 100))
                    .executes(ctx -> allocate(ctx.getSource(), "strength", IntegerArgument.getInteger(ctx, "points")))))
                .then(Commands.literal("agility").then(Commands.argument("points", IntegerArgument.integer(1, 100))
                    .executes(ctx -> allocate(ctx.getSource(), "agility", IntegerArgument.getInteger(ctx, "points")))))
                .then(Commands.literal("intelligence").then(Commands.argument("points", IntegerArgument.integer(1, 100))
                    .executes(ctx -> allocate(ctx.getSource(), "intelligence", IntegerArgument.getInteger(ctx, "points")))))
                .then(Commands.literal("vitality").then(Commands.argument("points", IntegerArgument.integer(1, 100))
                    .executes(ctx -> allocate(ctx.getSource(), "vitality", IntegerArgument.getInteger(ctx, "points"))))))
            .then(Commands.literal("skill")
                .executes(ctx -> skillInfo(ctx.getSource()))
                .then(Commands.literal("use").executes(ctx -> useSkill(ctx.getSource()))))
            .then(Commands.literal("quest")
                .executes(ctx -> quest(ctx.getSource()))
                .then(Commands.literal("claim").executes(ctx -> claimQuest(ctx.getSource()))))
            .then(Commands.literal("balance").executes(ctx -> balance(ctx.getSource())))
            .then(Commands.literal("pay")
                .then(Commands.argument("target", EntityArgument.player())
                    .then(Commands.argument("amount", IntegerArgument.integer(1, Integer.MAX_VALUE))
                        .executes(ctx -> pay(ctx.getSource(),
                            EntityArgument.getPlayer(ctx, "target"),
                            IntegerArgument.getInteger(ctx, "amount"))))))
            .then(Commands.literal("admin")
                .requires(Commands.hasPermission(new PermissionCheck.Require(
                    new Permission.HasCommandLevel(PermissionLevel.byId(2)))))
                .then(Commands.literal("xp")
                    .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("amount", IntegerArgument.integer(1, 1_000_000_000))
                            .executes(ctx -> adminXp(ctx.getSource(),
                                EntityArgument.getPlayer(ctx, "target"),
                                IntegerArgument.getInteger(ctx, "amount"))))))
                .then(Commands.literal("gold")
                    .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("amount", IntegerArgument.integer(1, 1_000_000_000))
                            .executes(ctx -> adminGold(ctx.getSource(),
                                EntityArgument.getPlayer(ctx, "target"),
                                IntegerArgument.getInteger(ctx, "amount")))))))
        );
    }

    private static int help(CommandSourceStack source) {
        tell(source, "§6Bols RPG §7指令：/rpg profile、stats、class、allocate、skill、quest、balance、pay");
        tell(source, "§7職業：/rpg class warrior|mage|archer|assassin。屬性：/rpg allocate strength|agility|intelligence|vitality <點數>");
        tell(source, "§7管理員：/rpg admin xp|gold <玩家> <數量>。");
        return 1;
    }

    private static int profile(CommandSourceStack source) {
        RpgPlayerData d = playerData(source);
        if (d == null) return 0;
        tell(source, "§6§l角色資料 §r§7" + d.playerName);
        tell(source, "§f職業：§e" + d.classDisplayName() + " §f等級：§a" + d.level);
        tell(source, "§f經驗：§b" + d.experience + "§7/§b" + d.experienceToNextLevel());
        tell(source, "§f金幣：§6" + d.gold + " §f可用屬性點：§a" + d.unspentPoints);
        tell(source, "§f擊敗怪物：§a" + d.monsterKills + " §7（僅統計由玩家擊敗的敵對怪物）");
        return 1;
    }

    private static int stats(CommandSourceStack source) {
        RpgPlayerData d = playerData(source);
        if (d == null) return 0;
        tell(source, "§6角色屬性");
        tell(source, "§f力量：§e" + d.strength + " §f敏捷：§e" + d.agility);
        tell(source, "§f智力：§e" + d.intelligence + " §f體力：§e" + d.vitality);
        return 1;
    }

    private static int chooseClass(CommandSourceStack source, String selected) {
        RpgPlayerData d = playerData(source);
        if (d == null) return 0;
        if (!d.playerClass.equals("none")) {
            tell(source, "§c你已選擇職業；轉職功能將於後續版本加入。");
            return 0;
        }
        d.playerClass = selected;
        PlayerDataStore.save();
        tell(source, "§a職業選擇成功：§e" + d.classDisplayName());
        return 1;
    }

    private static int allocate(CommandSourceStack source, String attribute, int points) {
        RpgPlayerData d = playerData(source);
        if (d == null) return 0;
        if (points > d.unspentPoints) {
            tell(source, "§c可用屬性點不足。");
            return 0;
        }
        switch (attribute) {
            case "strength" -> d.strength += points;
            case "agility" -> d.agility += points;
            case "intelligence" -> d.intelligence += points;
            case "vitality" -> d.vitality += points;
            default -> { tell(source, "§c未知屬性。"); return 0; }
        }
        d.unspentPoints -= points;
        PlayerDataStore.save();
        tell(source, "§a屬性分配完成，剩餘點數：" + d.unspentPoints);
        return 1;
    }

    private static int skillInfo(CommandSourceStack source) {
        RpgPlayerData d = playerData(source);
        if (d == null) return 0;
        if (d.playerClass.equals("none")) {
            tell(source, "§c請先選擇職業。");
            return 0;
        }
        tell(source, "§6職業技能 §f" + d.classDisplayName());
        tell(source, "§7技能效果、升級與冷卻 UI 正在下一階段開發。");
        return 1;
    }

    private static int useSkill(CommandSourceStack source) {
        RpgPlayerData d = playerData(source);
        if (d == null) return 0;
        if (d.playerClass.equals("none")) {
            tell(source, "§c請先選擇職業。");
            return 0;
        }
        tell(source, "§e技能施放尚未實作；此版本不會顯示虛假的施放成功訊息。");
        return 0;
    }

    private static int quest(CommandSourceStack source) {
        RpgPlayerData d = playerData(source);
        if (d == null) return 0;
        tell(source, "§6新手委託：§f累積取得 100 點 RPG 經驗。");
        tell(source, "§f累積進度：§a" + Math.min(d.lifetimeExperience, 100) + "§7/§a100");
        tell(source, d.lifetimeExperience >= 100 && !d.starterQuestClaimed
                ? "§e已完成！使用 /rpg quest claim 領取獎勵。"
                : d.starterQuestClaimed ? "§7此委託已領取。" : "§7繼續冒險以累積經驗。");
        return 1;
    }

    private static int claimQuest(CommandSourceStack source) {
        RpgPlayerData d = playerData(source);
        if (d == null) return 0;
        if (d.lifetimeExperience < 100 || d.starterQuestClaimed) {
            tell(source, "§c任務尚未完成或已領取。");
            return 0;
        }
        d.starterQuestClaimed = true;
        d.gold += 50;
        d.addExperience(25);
        PlayerDataStore.save();
        tell(source, "§a任務獎勵：50 金幣、25 經驗！");
        return 1;
    }

    private static int balance(CommandSourceStack source) {
        RpgPlayerData d = playerData(source);
        if (d == null) return 0;
        tell(source, "§6你的金幣：§e" + d.gold);
        return 1;
    }

    private static int pay(CommandSourceStack source, ServerPlayer target, int amount) {
        RpgPlayerData from = playerData(source);
        if (from == null) return 0;
        if (target.getUUID().equals(from.uuid)) {
            tell(source, "§c不能轉帳給自己。");
            return 0;
        }
        if (from.gold < amount) {
            tell(source, "§c金幣不足。");
            return 0;
        }
        RpgPlayerData to = PlayerDataStore.get(target.getUUID());
        if (Long.MAX_VALUE - to.gold < amount) {
            tell(source, "§c對方金幣已達上限。");
            return 0;
        }
        from.gold -= amount;
        to.gold += amount;
        PlayerDataStore.save();
        tell(source, "§a已轉帳 " + amount + " 金幣給 " + target.getName().getString());
        target.sendSystemMessage(Component.literal("§a你收到 " + amount + " 金幣。"));
        return 1;
    }

    private static int adminXp(CommandSourceStack source, ServerPlayer target, int amount) {
        RpgPlayerData d = PlayerDataStore.get(target.getUUID());
        d.playerName = target.getName().getString();
        d.addExperience(amount);
        PlayerDataStore.save();
        tell(source, "§a已給予 " + target.getName().getString() + " " + amount + " 經驗。");
        return 1;
    }

    private static int adminGold(CommandSourceStack source, ServerPlayer target, int amount) {
        RpgPlayerData d = PlayerDataStore.get(target.getUUID());
        d.playerName = target.getName().getString();
        if (Long.MAX_VALUE - d.gold < amount) {
            tell(source, "§c金幣超過上限。");
            return 0;
        }
        d.gold += amount;
        PlayerDataStore.save();
        tell(source, "§a已給予 " + target.getName().getString() + " " + amount + " 金幣。");
        return 1;
    }

    private static RpgPlayerData playerData(CommandSourceStack source) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            RpgPlayerData d = PlayerDataStore.get(player.getUUID());
            d.playerName = player.getName().getString();
            return d;
        } catch (Exception e) {
            tell(source, "§c此指令只能由玩家使用。");
            return null;
        }
    }

    private static void tell(CommandSourceStack source, String message) {
        source.sendSuccess(() -> Component.literal(message), false);
    }
}
