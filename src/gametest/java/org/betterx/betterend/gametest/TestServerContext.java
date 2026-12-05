package org.betterx.betterend.gametest;

import net.minecraft.server.MinecraftServer;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

final class TestServerContext {
    private final MinecraftServer server;

    TestServerContext(MinecraftServer server) {
        this.server = server;
    }

    <T> T computeOnServer(Function<MinecraftServer, T> operation) {
        return ClientTestContext.await(server.submit(() -> operation.apply(server)));
    }

    void runOnServer(Consumer<MinecraftServer> operation) {
        computeOnServer(game -> {
            operation.accept(game);
            return null;
        });
    }

    void runCommand(String command) {
        runOnServer(game -> game.getCommands().performPrefixedCommand(game.createCommandSourceStack(), command));
    }

    void waitFor(Predicate<MinecraftServer> predicate, int ticks) {
        ClientTestContext.poll(() -> computeOnServer(predicate::test), ticks);
    }
}
