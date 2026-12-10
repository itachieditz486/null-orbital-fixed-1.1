package dev.nullorbital.command;

import com.mojang.brigadier.CommandDispatcher;
import dev.nullorbital.NullOrbital;
import dev.nullorbital.config.OrbitalConfig;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.permission.Permission;
import net.minecraft.command.permission.PermissionLevel;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class NullOrbitalCommands {
    private NullOrbitalCommands() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("nullorbital")
                .then(CommandManager.literal("give")
                        .requires(source -> source.getPermissions().hasPermission(new Permission.Level(PermissionLevel.GAMEMASTERS)))
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(context -> {
                                    var targets = EntityArgumentType.getPlayers(context, "targets");
                                    int given = 0;
                                    for (ServerPlayerEntity target : targets) {
                                        target.giveItemStack(new ItemStack(NullOrbital.NULL_ROD));
                                        given++;
                                    }
                                    final int givenCount = given;
                                    context.getSource().sendFeedback(() -> Text.literal("Gave Null Orbital to " + givenCount + " player(s)."), true);
                                    return givenCount;
                                })))
                .then(CommandManager.literal("reload")
                        .requires(source -> source.getPermissions().hasPermission(new Permission.Level(PermissionLevel.GAMEMASTERS)))
                        .executes(context -> {
                            try {
                                OrbitalConfig.load();
                                context.getSource().sendFeedback(() -> Text.literal("[Null Orbital] Configuration reloaded."), true);
                                return 1;
                            } catch (Exception e) {
                                context.getSource().sendError(Text.literal("[Null Orbital] Config reload failed: " + e.getMessage()));
                                return 0;
                            }
                        }))
                .then(CommandManager.literal("config")
                        .executes(context -> {
                            OrbitalConfig c = OrbitalConfig.get();
                            context.getSource().sendFeedback(() -> Text.literal("Null Orbital: count=" + c.spawnCount
                                    + ", commander=" + c.commanderChance + "%"
                                    + ", special=" + c.specialChance + "%"
                                    + ", jamatop=" + c.jamatopChance + "%"
                                    + ", breakPortal=" + c.breakPortalAfterSpawn), false);
                            context.getSource().sendFeedback(() -> Text.literal("Edit config/nullorbital.json, then run /nullorbital reload."), false);
                            return 1;
                        })));
    }
}
