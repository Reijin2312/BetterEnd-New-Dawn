package org.betterx.betterend.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.betterx.betterend.blocks.EndBlockProperties;
import org.betterx.betterend.blocks.RespawnObeliskBlock;
import org.betterx.betterend.blocks.entities.PedestalBlockEntity;
import org.betterx.wover.block.api.BlockProperties.TripleShape;
import org.betterx.betterend.client.gui.EndStoneSmelterScreen;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndItems;
import org.slf4j.LoggerFactory;

import java.util.List;

final class BetterEndWorkshopClientTest {
    private BetterEndWorkshopClientTest() {}

    static void run(ClientGameTestContext test, TestServerContext server, BlockPos bench) {
        alloyAtSmelter(test, server, bench);
        infuseOnPedestals(test, server, bench);
        plantAndEmptyPot(test, server, bench);
        chargeRespawnObelisk(test, server, bench);
    }

    private static void alloyAtSmelter(ClientGameTestContext test, TestServerContext server, BlockPos bench) {
        server.runCommand("setblock " + position(bench) + " betterend:end_stone_smelter");
        ClientScenario.prepareHotbar(test, server, "minecraft:iron_ingot", "betterend:ender_dust", "minecraft:lava_bucket");
        test.waitFor(client -> client.level.getBlockState(bench).is(EndBlocks.END_STONE_SMELTER));
        ClientScenario.useBlock(test, bench, Direction.UP);
        test.waitForScreen(EndStoneSmelterScreen.class);
        for (int slot = 31; slot < 34; slot++) {
            ClientScenario.clickSlot(test, slot, 0, ContainerInput.QUICK_MOVE);
        }
        ClientScenario.takeResult(test, server, 3,
                stack -> ClientScenario.itemId(stack).equals("betterend:terminite_ingot"), 650);
        ClientScenario.closeMenu(test);
        LoggerFactory.getLogger(BetterEndWorkshopClientTest.class).info("End Stone Smelter alloying and shift-click passed");
    }

    private static void infuseOnPedestals(ClientGameTestContext test, TestServerContext server, BlockPos center) {
        List<BlockPos> catalysts = List.of(center.north(3), center.east(3), center.south(3), center.west(3));
        List<BlockPos> corners = List.of(center.offset(-2, 0, -2), center.offset(2, 0, -2),
                center.offset(-2, 0, 2), center.offset(2, 0, 2));
        server.runCommand("setblock " + position(center) + " betterend:infusion_pedestal");
        for (BlockPos pos : catalysts) {
            server.runCommand("setblock " + position(pos) + " betterend:andesite_pedestal");
        }
        for (BlockPos pos : corners) {
            server.runCommand("setblock " + position(pos) + " betterend:andesite_pedestal");
        }
        for (BlockPos pos : catalysts) {
            placeItem(test, server, pos, "betterend:crystal_shards");
        }
        placeItem(test, server, center, "minecraft:phantom_membrane");
        test.waitFor(client -> client.level.getBlockEntity(center) instanceof PedestalBlockEntity pedestal
                && ClientScenario.itemId(pedestal.getItem(0)).equals("betterend:enchanted_membrane"), 200);
        test.waitFor(client -> catalysts.stream().allMatch(pos -> client.level.getBlockEntity(pos)
                instanceof PedestalBlockEntity pedestal && pedestal.isEmpty()));
        ClientScenario.useBlock(test, center, Direction.UP);
        ClientScenario.waitForServer(test, server, game -> game.getPlayerList().getPlayers().getFirst().getInventory().contains(
                stack -> ClientScenario.itemId(stack).equals("betterend:enchanted_membrane")), 100);
        test.waitFor(client -> client.level.getBlockEntity(center) instanceof PedestalBlockEntity pedestal && pedestal.isEmpty());
        LoggerFactory.getLogger(BetterEndWorkshopClientTest.class).info("Infusion ritual, catalyst consumption and item pickup passed");
    }

    private static void plantAndEmptyPot(ClientGameTestContext test, TestServerContext server, BlockPos bench) {
        final String soil = "betterend:shadow_grass";
        final String plant = "betterend:dragon_tree_sapling";
        server.runCommand("tp @a " + (bench.getX() + 0.5) + " " + bench.getY() + " " + (bench.getZ() + 1.5));
        server.runCommand("setblock " + position(bench) + " betterend:endstone_flower_pot");
        ClientScenario.prepareHotbar(test, server, soil);
        test.waitFor(client -> client.level.getBlockState(bench).hasProperty(EndBlockProperties.SOIL_ID));
        ClientScenario.useBlock(test, bench, Direction.UP);
        test.waitFor(client -> client.level.getBlockState(bench).getValue(EndBlockProperties.SOIL_ID) > 0);
        ClientScenario.prepareHotbar(test, server, plant);
        ClientScenario.useBlock(test, bench, Direction.UP);
        test.waitFor(client -> client.level.getBlockState(bench).getValue(EndBlockProperties.PLANT_ID).id() > 0);
        ClientScenario.prepareHotbar(test, server);
        ClientScenario.useBlock(test, bench, Direction.UP);
        test.waitFor(client -> client.level.getBlockState(bench).getValue(EndBlockProperties.PLANT_ID).id() == 0
                && client.player.getInventory().contains(stack -> ClientScenario.itemId(stack).equals(plant)));
        LoggerFactory.getLogger(BetterEndWorkshopClientTest.class).info("Flower pot planting and plant recovery passed");
    }

    private static void chargeRespawnObelisk(ClientGameTestContext test, TestServerContext server, BlockPos bench) {
        server.runCommand("setblock " + position(bench) + " minecraft:air");
        ClientScenario.prepareHotbar(test, server, "betterend:respawn_obelisk");
        test.waitFor(client -> client.level.getBlockState(bench).isAir());
        ClientScenario.useBlock(test, bench.below(), Direction.UP);
        test.waitFor(client -> client.level.getBlockState(bench).is(EndBlocks.RESPAWN_OBELISK)
                && client.level.getBlockState(bench.above(2)).is(EndBlocks.RESPAWN_OBELISK)
                && client.level.getBlockState(bench.above(2)).getValue(RespawnObeliskBlock.SHAPE) == TripleShape.TOP);
        ClientScenario.waitForServer(test, server, game -> {
            var level = game.overworld();
            return level.getBlockState(bench).is(EndBlocks.RESPAWN_OBELISK)
                    && level.getBlockState(bench.above()).is(EndBlocks.RESPAWN_OBELISK)
                    && level.getBlockState(bench.above(2)).is(EndBlocks.RESPAWN_OBELISK);
        }, 100);
        server.runCommand("item replace entity @a hotbar.0 with betterend:amber_gem 6");
        test.waitFor(client -> client.player.getMainHandItem().is(EndItems.AMBER_GEM)
                && client.player.getMainHandItem().getCount() == 6);
        BlockPos chargeBlock = bench.above();
        test.runOnClient(client -> client.gameMode.useItemOn(
                client.player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(chargeBlock).relative(Direction.SOUTH, 0.375),
                        Direction.SOUTH, chargeBlock, false)
        ));
        ClientScenario.waitForServer(test, server, game -> {
            var player = game.getPlayerList().getPlayers().getFirst();
            var respawn = player.getRespawnConfig();
            return respawn != null && respawn.respawnData().pos().equals(chargeBlock) && player.getMainHandItem().isEmpty();
        }, 100);
        server.runCommand("tp @a 8.5 100 8.5");
        server.runCommand("kill @a");
        test.waitForScreen(DeathScreen.class);
        String respawnLabel = test.computeOnClient(client -> Component.translatable("deathScreen.respawn").getString());
        test.waitFor(client -> client.gui.screen() instanceof DeathScreen screen
                && screen.children().stream().anyMatch(widget -> widget instanceof Button button
                && button.active && button.getMessage().getString().equals(respawnLabel)));
        test.clickScreenButton(respawnLabel);
        ClientScenario.waitForServer(test, server, game -> {
            var player = game.getPlayerList().getPlayers().getFirst();
            return player.isAlive() && player.blockPosition().distManhattan(bench) == 1;
        }, 200);
        test.waitFor(client -> client.gui.screen() == null && client.player.isAlive()
                && client.player.blockPosition().distManhattan(bench) == 1);
        server.runCommand("setblock " + position(chargeBlock) + " minecraft:air");
        ClientScenario.waitForServer(test, server, game -> game.getPlayerList().getPlayers().getFirst().getRespawnConfig() == null
                && game.overworld().getBlockState(bench).isAir()
                && game.overworld().getBlockState(bench.above(2)).isAir(), 100);
        LoggerFactory.getLogger(BetterEndWorkshopClientTest.class).info("Respawn Obelisk placement, amber charge, respawn and removal passed");
    }

    private static void placeItem(ClientGameTestContext test, TestServerContext server, BlockPos pos, String item) {
        server.runCommand("tp @a " + (pos.getX() + 0.5) + " " + pos.getY() + " " + (pos.getZ() + 1.5));
        ClientScenario.prepareHotbar(test, server, item);
        test.waitFor(client -> client.level.getBlockEntity(pos) instanceof PedestalBlockEntity);
        ClientScenario.useBlock(test, pos, Direction.UP);
        test.waitFor(client -> client.level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal
                && ClientScenario.itemId(pedestal.getItem(0)).equals(item));
    }

    private static String position(BlockPos pos) {
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }
}
