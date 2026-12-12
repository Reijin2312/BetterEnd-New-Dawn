package org.betterx.betterend.gametest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public final class NetherPortalFixClientTest implements ClientModInitializer {
    private boolean worldRequested;
    private boolean portalPlaced;
    private boolean passed;
    private int ticks;

    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("betterx.test.netherPortalFix")) return;
        if (!FabricLoader.getInstance().isModLoaded("netherportalfix")) {
            throw new IllegalStateException("The portal regression requires NetherPortalFix");
        }
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (passed || !client.isGameLoadFinished()) return;
            if (++ticks > 2400) throw new AssertionError("The client did not reach the End through the portal");
            if (!worldRequested && client.screen instanceof AccessibilityOnboardingScreen) {
                client.setScreen(new TitleScreen());
            } else if (!worldRequested && client.screen instanceof TitleScreen) {
                worldRequested = true;
                client.options.pauseOnLostFocus = false;
                client.options.renderDistance().set(5);
                client.options.simulationDistance().set(5);
                var name = "portal-regression-" + UUID.randomUUID();
                var settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL,
                        true, new GameRules(), WorldDataConfiguration.DEFAULT);
                client.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(42, false, false),
                        registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
                                .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
            }
            var server = client.getSingleplayerServer();
            if (!portalPlaced && server != null && client.player != null && client.screen == null) {
                portalPlaced = true;
                var id = client.player.getUUID();
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(id);
                    player.serverLevel().setBlockAndUpdate(player.blockPosition(), Blocks.END_PORTAL.defaultBlockState());
                });
            }
            if (portalPlaced && client.level != null && client.level.dimension().equals(Level.END)) {
                passed = true;
                LoggerFactory.getLogger(NetherPortalFixClientTest.class).info("Client reached the End with NetherPortalFix");
                client.stop();
            }
        });
    }
}
