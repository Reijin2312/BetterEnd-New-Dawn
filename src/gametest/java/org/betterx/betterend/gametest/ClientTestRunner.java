package org.betterx.betterend.gametest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.LoadingErrorScreen;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

@EventBusSubscriber(modid = "betterend", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class ClientTestRunner {
    private static final String RESULT = System.getProperty("betterx.clientGameTest.result");
    private static boolean started;
    private static volatile long ticks;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (RESULT == null) return;
        ticks++;
        if (started) return;
        Minecraft client = Minecraft.getInstance();
        if (client.isGameLoadFinished() && client.screen instanceof AccessibilityOnboardingScreen) {
            client.setScreen(new TitleScreen());
        }
        if (client.isGameLoadFinished() && client.screen instanceof LoadingErrorScreen) {
            LoggerFactory.getLogger(ClientTestRunner.class).error("NeoForge reported a fatal loading issue");
            client.stop();
            return;
        }
        if (!client.isGameLoadFinished() || !(client.screen instanceof TitleScreen)) {
            if (ticks > 1200) {
                LoggerFactory.getLogger(ClientTestRunner.class).error("Client GameTest cannot reach title screen: {}", client.screen);
                client.stop();
            }
            return;
        }
        started = true;
        Thread.ofPlatform().daemon().name("BetterX Client GameTest").start(() -> run(client));
    }

    static long tickCount() {
        return ticks;
    }

    private static void run(Minecraft client) {
        var logger = LoggerFactory.getLogger(ClientTestRunner.class);
        try {
            var test = new ClientTestContext(client);
            if (Boolean.getBoolean("betterx.clientGameTest.integrationAssetsOnly")) {
                new BetterEndModelsClientTest().runIntegrationTest(test);
            } else if (Boolean.getBoolean("betterx.test.emiAlloying")) {
                new BetterEndClientGameTest().runEmiRegression(test);
            } else {
                new BetterEndClientGameTest().runTest(test);
            }
            Files.writeString(Path.of(RESULT), "passed");
            logger.info("BETTERX CLIENT GAMETEST PASSED");
        } catch (Throwable failure) {
            logger.error("BETTERX CLIENT GAMETEST FAILED", failure);
        } finally {
            client.execute(client::stop);
        }
    }
}
