package org.betterx.betterend.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/** Bridges test assertions to the actual render and integrated-server threads. */
final class ClientTestContext {
    private final Minecraft client;

    ClientTestContext(Minecraft client) {
        this.client = client;
    }

    void runOnClient(Consumer<Minecraft> operation) {
        computeOnClient(game -> {
            operation.accept(game);
            return null;
        });
    }

    <T> T computeOnClient(Function<Minecraft, T> operation) {
        return await(client.submit(() -> operation.apply(client)));
    }

    void waitFor(Predicate<Minecraft> predicate) {
        waitFor(predicate, 200);
    }

    void waitFor(Predicate<Minecraft> predicate, int ticks) {
        poll(() -> computeOnClient(predicate::test), ticks);
    }

    void waitForScreen(Class<? extends Screen> screen) {
        waitFor(game -> screen.isInstance(game.gui.screen()));
    }

    void clickScreenButton(String label) {
        runOnClient(game -> {
            Screen screen = game.gui.screen();
            AbstractButton button = screen.children().stream()
                    .filter(child -> child instanceof AbstractButton widget
                            && widget.isVisible() && widget.isActive() && widget.getMessage().getString().equals(label))
                    .map(AbstractButton.class::cast)
                    .findFirst().orElseThrow(() -> new AssertionError("Missing enabled screen button " + label));
            var click = new net.minecraft.client.input.MouseButtonEvent(
                    button.getX() + button.getWidth() / 2.0, button.getY() + button.getHeight() / 2.0,
                    new net.minecraft.client.input.MouseButtonInfo(0, 0));
            button.onPress(click);
        });
    }

    TestWorld openWorld() {
        String worldId = "client-test-" + UUID.randomUUID();
        runOnClient(game -> {
            game.options.pauseOnLostFocus = false;
            game.options.renderDistance().set(6);
            game.options.simulationDistance().set(5);
            var settings = new LevelSettings(worldId, GameType.SURVIVAL,
                    new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, false),
                    true, WorldDataConfiguration.DEFAULT);
            game.createWorldOpenFlows().createFreshLevel(worldId, settings, new WorldOptions(1, false, false),
                    registries -> registries.lookupOrThrow(Registries.WORLD_PRESET)
                            .getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    new TitleScreen());
        });
        waitFor(game -> game.player != null && game.level != null && game.getSingleplayerServer() != null
                && game.gui.screen() == null, 3000);
        var server = new TestServerContext(computeOnClient(Minecraft::getSingleplayerServer));
        server.waitFor(game -> !game.getPlayerList().getPlayers().isEmpty(), 200);
        server.runOnServer(game -> {
            var rules = game.overworld().getGameRules();
            rules.set(GameRules.SPAWN_MOBS, false, game);
            rules.set(GameRules.ADVANCE_TIME, false, game);
            rules.set(GameRules.ADVANCE_WEATHER, false, game);
        });
        return new TestWorld(server);
    }

    final class TestWorld implements AutoCloseable {
        private final TestServerContext server;

        private TestWorld(TestServerContext server) {
            this.server = server;
        }

        TestServerContext getServer() {
            return server;
        }

        @Override
        public void close() {
            // Request a normal save and stop before the client waits for server shutdown.
            server.runOnServer(game -> game.halt(false));
            runOnClient(game -> game.disconnect(new TitleScreen(), false));
        }
    }

    void waitTick() {
        long start = ClientTestRunner.tickCount();
        poll(() -> ClientTestRunner.tickCount() > start, 100);
    }

    void pressKey(Function<Options, KeyMapping> binding) {
        runOnClient(game -> KeyMapping.click(InputConstants.getKey(binding.apply(game.options).saveString())));
    }

    void holdKeyFor(Function<Options, KeyMapping> binding, int ticks) {
        long start = ClientTestRunner.tickCount();
        runOnClient(game -> {
            KeyMapping key = binding.apply(game.options);
            key.setDown(true);
            KeyMapping.click(InputConstants.getKey(key.saveString()));
        });
        try {
            poll(() -> ClientTestRunner.tickCount() - start >= ticks, ticks + 100);
        } finally {
            runOnClient(game -> binding.apply(game.options).setDown(false));
        }
    }

    static <T> T await(java.util.concurrent.CompletableFuture<T> task) {
        try {
            return task.get(120, TimeUnit.SECONDS);
        } catch (java.util.concurrent.ExecutionException failure) {
            throw new AssertionError("Game thread failed", failure.getCause());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Client GameTest interrupted", interrupted);
        } catch (java.util.concurrent.TimeoutException timeout) {
            throw new AssertionError("Game thread stopped responding", timeout);
        }
    }

    static void poll(java.util.function.BooleanSupplier ready, int ticks) {
        var frame = StackWalker.getInstance().walk(frames -> frames
                .filter(item -> !item.getClassName().equals(ClientTestContext.class.getName())
                        && !item.getClassName().equals(TestServerContext.class.getName()))
                .findFirst().orElseThrow());
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(50L * ticks + 2000L);
        while (!ready.getAsBoolean()) {
            if (System.nanoTime() >= deadline) {
                throw new AssertionError("Timed out after " + ticks + " ticks at " + frame);
            }
            try {
                Thread.sleep(25L);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new AssertionError("Client GameTest interrupted", interrupted);
            }
        }
    }
}
