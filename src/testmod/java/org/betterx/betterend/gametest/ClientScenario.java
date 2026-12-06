package org.betterx.betterend.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class ClientScenario {
    private ClientScenario() {}

    static void useBlock(ClientGameTestContext test, BlockPos block, Direction face) {
        test.runOnClient(client -> client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(block).relative(face, 0.5), face, block, false)));
    }

    static void clickSlot(ClientGameTestContext test, int slot, int button, ContainerInput input) {
        test.runOnClient(client -> client.gameMode.handleContainerInput(
                client.player.containerMenu.containerId, slot, button, input, client.player));
    }

    static void prepareHotbar(ClientGameTestContext test, TestServerContext server, String... items) {
        ClientScenario.waitForServer(test, server, game -> {
            var player = game.getPlayerList().getPlayers().getFirst();
            return player.containerMenu == player.inventoryMenu;
        }, 100);
        server.runOnServer(game -> {
            var player = game.getPlayerList().getPlayers().getFirst();
            var inventory = player.getInventory();
            inventory.clearContent();
            for (int slot = 0; slot < items.length; slot++) {
                inventory.setItem(slot, stack(items[slot]));
            }
            player.inventoryMenu.broadcastFullState();
        });
        test.getInput().pressKey(options -> options.keyHotbarSlots[0]);
        test.waitFor(client -> {
            var inventory = client.player.getInventory();
            if (inventory.getSelectedSlot() != 0) return false;
            for (int slot = 0; slot < items.length; slot++) {
                if (!ItemStack.matches(inventory.getItem(slot), stack(items[slot]))) return false;
            }
            return items.length > 0 || inventory.getSelectedItem().isEmpty();
        });
    }

    static void smith(ClientGameTestContext test, TestServerContext server, BlockPos table,
                      String template, String base, String addition, String result) {
        prepareHotbar(test, server, template, base, addition);
        useBlock(test, table, Direction.UP);
        test.waitForScreen(net.minecraft.client.gui.screens.inventory.SmithingScreen.class);
        for (int slot = 0; slot < 3; slot++) {
            clickSlot(test, slot, slot, ContainerInput.SWAP);
        }
        test.waitFor(client -> itemId(client.player.containerMenu.getSlot(3).getItem()).equals(result));
        clickSlot(test, 3, 0, ContainerInput.QUICK_MOVE);
        test.waitFor(client -> client.player.getInventory().contains(
                stack -> itemId(stack).equals(result))
                && client.player.containerMenu.getSlot(0).getItem().isEmpty()
                && client.player.containerMenu.getSlot(1).getItem().isEmpty()
                && client.player.containerMenu.getSlot(2).getItem().isEmpty());
        ClientScenario.waitForServer(test, server, game -> game.getPlayerList().getPlayers().getFirst().getInventory()
                .contains(stack -> itemId(stack).equals(result)), 100);
        test.runOnClient(client -> ((AbstractContainerScreen<?>) client.gui.screen()).onClose());
        test.waitFor(client -> client.gui.screen() == null);
    }

    static void returnThroughPortal(ClientGameTestContext test, TestServerContext server, Block portalBlock,
                                    ResourceKey<Level> expectedDimension) {
        BlockPos exit = server.computeOnServer(game -> {
            var player = game.getPlayerList().getPlayers().getFirst();
            var level = player.level();
            var arrival = player.blockPosition();
            return BlockPos.betweenClosedStream(arrival.offset(-4, -4, -4), arrival.offset(4, 4, 4))
                    .filter(pos -> level.getBlockState(pos).is(portalBlock)
                            && level.getBlockState(pos.above()).is(portalBlock)
                            && !level.getBlockState(pos.below()).is(portalBlock))
                    .map(BlockPos::immutable)
                    .min(java.util.Comparator.comparingDouble(pos -> pos.distSqr(arrival)))
                    .orElseThrow(() -> new AssertionError("No return portal near the arrival point " + arrival));
        });
        server.runOnServer(game -> {
            var player = game.getPlayerList().getPlayers().getFirst();
            var level = player.level();
            Direction.Axis axis = level.getBlockState(exit).getValue(BlockStateProperties.HORIZONTAL_AXIS);
            BlockPos landing = exit.relative(axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST, 3);
            level.setBlockAndUpdate(landing.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(landing, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(landing.above(), Blocks.AIR.defaultBlockState());
            player.teleportTo(landing.getX() + 0.5, landing.getY(), landing.getZ() + 0.5);
        });
        ClientScenario.waitForServer(test, server, game -> !game.getPlayerList().getPlayers().getFirst().isOnPortalCooldown(), 500);
        server.runCommand("tp @a " + (exit.getX() + 0.5) + " " + exit.getY() + " " + (exit.getZ() + 0.5));
        test.waitFor(client -> client.level != null && client.level.dimension().equals(expectedDimension), 1200);
    }

    static void waitForServer(ClientGameTestContext test, TestServerContext server,
                              java.util.function.Predicate<MinecraftServer> condition, int timeoutTicks) {
        for (int tick = 0; tick < timeoutTicks; tick++) {
            if (server.computeOnServer(condition::test)) return;
            test.waitTick();
        }
        throw new AssertionError("Timed out waiting for the server after " + timeoutTicks + " ticks");
    }

    private static ItemStack stack(String name) {
        var id = Identifier.parse(name);
        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            throw new AssertionError("Unknown test item " + id);
        }
        return new ItemStack(BuiltInRegistries.ITEM.getValue(id));
    }

    static String itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    static void takeResult(ClientGameTestContext test, TestServerContext server, int slot,
                           java.util.function.Predicate<ItemStack> matches, int timeoutTicks) {
        test.waitFor(client -> matches.test(client.player.containerMenu.getSlot(slot).getItem()), timeoutTicks);
        clickSlot(test, slot, 0, ContainerInput.QUICK_MOVE);
        ClientScenario.waitForServer(test, server, game -> game.getPlayerList().getPlayers().getFirst().getInventory().contains(matches), 100);
        test.waitFor(client -> client.player.getInventory().contains(matches));
    }

    static void closeMenu(ClientGameTestContext test) {
        test.runOnClient(client -> client.gui.screen().onClose());
        test.waitFor(client -> client.gui.screen() == null);
    }
}
