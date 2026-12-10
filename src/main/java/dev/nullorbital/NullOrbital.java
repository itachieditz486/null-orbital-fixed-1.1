package dev.nullorbital;

import dev.nullorbital.command.NullOrbitalCommands;
import dev.nullorbital.config.OrbitalConfig;
import dev.nullorbital.item.NullOrbitalRod;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NullOrbital implements ModInitializer {
    public static final String MOD_ID = "nullorbital";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Item NULL_ROD = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "null_rod"),
            new NullOrbitalRod(new Item.Settings().maxCount(1))
    );

    @Override
    public void onInitialize() {
        try {
            OrbitalConfig.load();
        } catch (Exception e) {
            LOGGER.error("Could not load nullorbital.json; using defaults", e);
        }
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(NULL_ROD));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                NullOrbitalCommands.register(dispatcher));
        LOGGER.info("Null Orbital initialized. VexBot's existing Null Portal logic is used through an invoker.");
    }
}
