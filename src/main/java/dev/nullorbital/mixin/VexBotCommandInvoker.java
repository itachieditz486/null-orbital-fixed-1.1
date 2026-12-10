package dev.nullorbital.mixin;

import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Calls VexBot's existing private Null Portal implementation without copying it. */
@Mixin(targets = "vexbot.command.VexBotCommand")
public interface VexBotCommandInvoker {
    @Invoker("nullPortalSpawn")
    static int nullorbital$invokeNullPortalSpawn(ServerCommandSource source, Vec3d position, int count, String kitId) {
        throw new AssertionError("Mixin invoker was not transformed");
    }
}
