package dev.nullorbital.item;

import dev.nullorbital.config.OrbitalConfig;
import dev.nullorbital.mixin.VexBotCommandInvoker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import vexbot.BotSettings;

public final class NullOrbitalRod extends Item {
    public NullOrbitalRod(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient()) return ActionResult.SUCCESS;
        if (!(user instanceof ServerPlayerEntity player) || !(world instanceof ServerWorld serverWorld)) return ActionResult.PASS;

        ItemStack stack = player.getStackInHand(hand);
        OrbitalConfig cfg = OrbitalConfig.get();
        HitResult hit = player.raycast(cfg.maxUseRange, 0.0F, false);
        if (!(hit instanceof BlockHitResult blockHit)) {
            player.sendMessage(net.minecraft.text.Text.literal("[Null Orbital] Aim at a solid block within range."), true);
            return ActionResult.FAIL;
        }
        Vec3d target = blockHit.getBlockPos().toCenterPos();
        MinecraftServer server = player.getCommandSource().getServer();
        if (server == null) return ActionResult.FAIL;

        ServerCommandSource source = server.getCommandSource()
                .withEntity(player)
                .withWorld(serverWorld)
                .withPosition(target);

        // The VexBot implementation reads these settings synchronously during its spawn call.
        // Restore them immediately afterward so the addon's per-orbital values do not silently
        // overwrite VexBot's own global configuration.
        boolean oldBreak = BotSettings.nullPortalBreakAfterSpawn;
        boolean oldJoinTeam = BotSettings.nullPortalJoinTeam;
        boolean oldSkin = BotSettings.nullPortalSkin;
        double oldCommander = BotSettings.nullPortalCommanderChance;
        double oldSpecial = BotSettings.nullPortalSpecialChance;
        double oldJamatop = BotSettings.nullPortalJamatopChance;
        String oldCommanderKit = BotSettings.nullPortalCommanderKit;
        String oldSpecialKit = BotSettings.nullPortalSpecialKit;
        String oldSpokeKit = BotSettings.nullPortalSpokeKit;
        String oldLeader = BotSettings.nullPortalLeader;
        String oldTeam = BotSettings.nullPortalTeam;

        int result;
        try {
            BotSettings.nullPortalBreakAfterSpawn = cfg.breakPortalAfterSpawn;
            BotSettings.nullPortalCommanderChance = cfg.commanderChance;
            BotSettings.nullPortalSpecialChance = cfg.specialChance;
            BotSettings.nullPortalJamatopChance = cfg.jamatopChance;
            BotSettings.nullPortalCommanderKit = cfg.commanderKit;
            BotSettings.nullPortalSpecialKit = cfg.specialKit;
            BotSettings.nullPortalSpokeKit = cfg.spokeKit;
            BotSettings.nullPortalLeader = cfg.leader;
            BotSettings.nullPortalJoinTeam = cfg.joinTeam;
            BotSettings.nullPortalTeam = cfg.team;
            result = VexBotCommandInvoker.nullorbital$invokeNullPortalSpawn(source, target, cfg.spawnCount, cfg.soldierKit);
        } catch (Throwable error) {
            player.sendMessage(net.minecraft.text.Text.literal("[Null Orbital] VexBot spawn call failed: " + error.getClass().getSimpleName()), false);
            return ActionResult.FAIL;
        } finally {
            BotSettings.nullPortalBreakAfterSpawn = oldBreak;
            BotSettings.nullPortalJoinTeam = oldJoinTeam;
            BotSettings.nullPortalSkin = oldSkin;
            BotSettings.nullPortalCommanderChance = oldCommander;
            BotSettings.nullPortalSpecialChance = oldSpecial;
            BotSettings.nullPortalJamatopChance = oldJamatop;
            BotSettings.nullPortalCommanderKit = oldCommanderKit;
            BotSettings.nullPortalSpecialKit = oldSpecialKit;
            BotSettings.nullPortalSpokeKit = oldSpokeKit;
            BotSettings.nullPortalLeader = oldLeader;
            BotSettings.nullPortalTeam = oldTeam;
        }

        if (result <= 0) {
            player.sendMessage(net.minecraft.text.Text.literal("[Null Orbital] VexBot did not spawn any Nulls; the item was not consumed."), false);
            return ActionResult.FAIL;
        }
        if (cfg.singleUse) stack.decrement(1);
        player.sendMessage(net.minecraft.text.Text.literal("[Null Orbital] Activated VexBot Null Portal."), false);
        return ActionResult.SUCCESS;
    }
}
