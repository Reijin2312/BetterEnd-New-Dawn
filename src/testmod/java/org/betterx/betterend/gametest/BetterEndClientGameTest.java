package org.betterx.betterend.gametest;

import net.minecraft.world.item.CreativeModeTabs;
import org.betterx.bclib.config.Configs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.item.Items;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.level.Level;
import org.betterx.betterend.blocks.entities.EternalPedestalEntity;
import org.betterx.betterend.config.FarmersDelightConfig;
import org.betterx.betterend.registry.EndBlocks;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class BetterEndClientGameTest implements FabricClientGameTest {
    private static final BlockPos WORKBENCH = new BlockPos(0, 100, 0);
    // Keep the ritual clear of the dragon fight's exit fountain at the origin.
    private static final BlockPos PORTAL = new BlockPos(16, 100, 0);
    private static final String[] SMITHING_CASES = {
            "leather_handle_attachment aeternium_axe_head leather_wrapped_stick aeternium_axe",
            "plate_upgrade terminite_boots aeternium_forged_plate aeternium_boots",
            "tool_assembly aeternium_sword_blade aeternium_sword_handle aeternium_sword",
            "terminite_upgrade leather_wrapped_stick terminite_ingot aeternium_sword_handle",
            "aeternium_upgrade minecraft:elytra aeternium_ingot elytra_armored",
            "netherite_upgrade diamond_hammer minecraft:netherite_ingot netherite_hammer",
            "handle_attachment terminite_axe_head minecraft:stick terminite_axe",
            "thallasium_upgrade minecraft:stick thallasium_ingot thallasium_sword_handle"
    };

    @Override
    public void runTest(ClientGameTestContext test) {
        try (var world = test.worldBuilder().setUseConsistentSettings(true).create()) {
            var server = world.getServer();
            server.runCommand("fill -10 99 -10 10 99 10 minecraft:stone");
            server.runCommand("tp @a 0.5 100 2.5");
            test.waitFor(client -> client.player != null && client.player.getY() == 100);
            checkAnvil(test, server);
            server.runCommand("setblock 0 100 0 minecraft:smithing_table");
            test.waitFor(client -> client.level.getBlockState(WORKBENCH).is(net.minecraft.world.level.block.Blocks.SMITHING_TABLE));
            for (String fixture : SMITHING_CASES) {
                String[] items = fixture.split(" ");
                ClientScenario.smith(test, server, WORKBENCH, id(items[0] + "_smithing_template"),
                        id(items[1]), id(items[2]), id(items[3]));
            }
            LoggerFactory.getLogger(getClass()).info("BetterEnd anvil and eight smithing template families passed");
            checkEntityRenderers(test);
            checkElytraFlight(test, server);
            BetterEndWorkshopClientTest.run(test, server, WORKBENCH);
            checkWoodenContentTabs(test);
            checkWoodenChest(test, server, "betterend:dragon_tree_chest");
            if (FarmersDelightConfig.isEnabled() && net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("farmersdelight")) {
                checkWoodenChest(test, server, "betterend:dragon_tree_cabinet");
            }
            checkPortal(test, server);
        }
    }

    private static void checkAnvil(ClientGameTestContext test, TestServerContext server) {
        server.runCommand("setblock 0 100 0 betterend:aeternium_anvil");
        ClientScenario.prepareHotbar(test, server, "betterend:netherite_hammer", "betterend:aeternium_ingot");
        test.waitFor(client -> client.level.getBlockState(WORKBENCH).is(EndBlocks.AETERNIUM_ANVIL)
                && ClientScenario.itemId(client.player.getInventory().getItem(1)).equals("betterend:aeternium_ingot"));
        ClientScenario.useBlock(test, WORKBENCH, Direction.UP);
        test.waitForScreen(AnvilScreen.class);
        ClientScenario.clickSlot(test, 0, 0, ContainerInput.SWAP);
        ClientScenario.clickSlot(test, 1, 1, ContainerInput.SWAP);
        test.waitFor(client -> client.gui.screen() instanceof AnvilScreen screen
                && screen.children().stream().anyMatch(widget -> widget instanceof net.minecraft.client.gui.components.Button button
                && button.visible && button.getMessage().getString().equals(">")));
        String first = test.computeOnClient(client -> ClientScenario.itemId(client.player.containerMenu.getSlot(2).getItem()));
        test.clickScreenButton(">");
        test.waitFor(client -> !ClientScenario.itemId(client.player.containerMenu.getSlot(2).getItem()).equals(first));
        String next = test.computeOnClient(client -> ClientScenario.itemId(client.player.containerMenu.getSlot(2).getItem()));
        test.clickScreenButton("<");
        test.waitFor(client -> ClientScenario.itemId(client.player.containerMenu.getSlot(2).getItem()).equals(first));
        test.clickScreenButton(">");
        test.waitFor(client -> ClientScenario.itemId(client.player.containerMenu.getSlot(2).getItem()).equals(next));
        ClientScenario.clickSlot(test, 2, 0, ContainerInput.QUICK_MOVE);
        test.waitFor(client -> client.player.getInventory().contains(stack -> ClientScenario.itemId(stack).equals(next)));
        server.waitFor(game -> game.getPlayerList().getPlayers().getFirst().getInventory()
                .contains(stack -> ClientScenario.itemId(stack).equals(next)), 100);
        test.runOnClient(client -> client.gui.screen().onClose());
        test.waitFor(client -> client.gui.screen() == null);
    }

    private static void checkWoodenContentTabs(ClientGameTestContext test) {
        test.runOnClient(client -> {
            CreativeModeTabs.tryRebuildTabContents(client.player.connection.enabledFeatures(), false,
                    client.player.connection.registryAccess());
            var visible = CreativeModeTabs.allTabs().stream().flatMap(tab -> tab.getDisplayItems().stream())
                    .map(ClientScenario::itemId).collect(java.util.stream.Collectors.toSet());
            var config = Configs.MAIN_CONFIG;
            if (visible.contains("betterend:dragon_tree_chair") != config.woodenFurniture()
                    || visible.contains("betterend:dragon_tree_chest") != config.woodenUtilityBlocks()
                    || !visible.contains("betterend:dragon_tree_planks")) {
                throw new AssertionError("Creative tabs did not respect the wooden content settings");
            }
        });
    }

    private static void checkWoodenChest(ClientGameTestContext test, TestServerContext server, String blockId) {
        server.runCommand("tp @a 0.5 100 2.5");
        server.runCommand("setblock 0 100 0 " + blockId);
        ClientScenario.prepareHotbar(test, server, "minecraft:diamond");
        test.waitFor(client -> BuiltInRegistries.BLOCK.getKey(client.level.getBlockState(WORKBENCH).getBlock())
                .toString().equals(blockId));
        ClientScenario.useBlock(test, WORKBENCH, Direction.UP);
        test.waitForScreen(ContainerScreen.class);
        ClientScenario.clickSlot(test, 0, 0, ContainerInput.SWAP);
        server.waitFor(game -> game.getPlayerList().getPlayers().getFirst().containerMenu.getSlot(0).getItem()
                .is(Items.DIAMOND), 100);
        test.runOnClient(client -> client.gui.screen().onClose());
        test.waitFor(client -> client.gui.screen() == null);
        ClientScenario.useBlock(test, WORKBENCH, Direction.UP);
        test.waitForScreen(ContainerScreen.class);
        test.waitFor(client -> client.player.containerMenu.getSlot(0).getItem().is(Items.DIAMOND));
        ClientScenario.clickSlot(test, 0, 0, ContainerInput.QUICK_MOVE);
        server.waitFor(game -> game.getPlayerList().getPlayers().getFirst().getInventory()
                .contains(stack -> stack.is(Items.DIAMOND)), 100);
        test.runOnClient(client -> client.gui.screen().onClose());
        test.waitFor(client -> client.gui.screen() == null);
        LoggerFactory.getLogger(BetterEndClientGameTest.class).info("{} retained its inventory after closing and reopening", blockId);
    }

    private static void checkPortal(ClientGameTestContext test, TestServerContext server) {
        String end = "execute in minecraft:the_end run ";
        server.runCommand(end + "forceload add " + (PORTAL.getX() - 10) + " -10 " + (PORTAL.getX() + 10) + " 10");
        server.waitFor(game -> game.getLevel(Level.END).hasChunkAt(PORTAL.north(10).west(10))
                && game.getLevel(Level.END).hasChunkAt(PORTAL.south(10).east(10))
                && game.getLevel(Level.END).hasChunkAt(PORTAL.north(10).east(10))
                && game.getLevel(Level.END).hasChunkAt(PORTAL.south(10).west(10)), 800);
        server.runCommand(end + "fill " + position(PORTAL.offset(-10, -1, -10)) + " "
                + position(PORTAL.offset(10, -1, 10)) + " minecraft:end_stone");
        server.runCommand("fill " + position(PORTAL.offset(-10, -1, -10)) + " "
                + position(PORTAL.offset(10, -1, 10)) + " minecraft:stone");
        List<BlockPos> pedestals = List.of(PORTAL.offset(-4, 0, -5), PORTAL.offset(-4, 0, 5),
                PORTAL.west(6), PORTAL.offset(4, 0, -5), PORTAL.offset(4, 0, 5), PORTAL.east(6));
        for (BlockPos pedestal : pedestals) {
            server.runCommand(end + "setblock " + position(pedestal) + " betterend:eternal_pedestal");
        }
        int[][] frame = {{0, 0}, {0, 6}, {1, 0}, {1, 6}, {2, 1}, {2, 5}, {3, 2}, {3, 3}, {3, 4}};
        for (int[] offset : frame) {
            for (int side = offset[0] == 0 ? 1 : -1; side <= 1; side += 2) {
                BlockPos stone = PORTAL.below().offset(0, offset[1], side * offset[0]);
                server.runCommand(end + "setblock " + position(stone) + " betterend:flavolite_runed_eternal");
            }
        }
        server.runCommand(end + "tp @a " + (PORTAL.getX() + 0.5) + " 100 8.5");
        test.waitFor(client -> client.level != null && client.level.dimension().equals(Level.END), 800);
        for (BlockPos pedestal : pedestals) {
            toggleCrystal(test, server, pedestal, true);
        }
        test.waitFor(client -> org.betterx.bclib.util.BackgroundInfo.hasSkyHorizonColor);
        BlockPos last = pedestals.getLast();
        requireCharging(server, pedestals);
        test.waitFor(client -> client.level.getBlockState(PORTAL).is(EndBlocks.END_PORTAL_BLOCK), 1000);
        toggleCrystal(test, server, last, false);
        test.waitFor(client -> !client.level.getBlockState(PORTAL).is(EndBlocks.END_PORTAL_BLOCK));
        toggleCrystal(test, server, last, true);
        test.waitFor(client -> client.level.getBlockState(PORTAL).is(EndBlocks.END_PORTAL_BLOCK), 800);
        server.runCommand(end + "tp @a " + (PORTAL.getX() + 0.5) + " 100 0.5");
        test.waitFor(client -> client.level != null && client.level.dimension().equals(Level.OVERWORLD), 800);
        ClientScenario.returnThroughPortal(test, server, EndBlocks.END_PORTAL_BLOCK, Level.END);
        LoggerFactory.getLogger(BetterEndClientGameTest.class).info("Eternal Portal activation, reactivation and round trip passed");
    }

    private static void requireCharging(TestServerContext server, List<BlockPos> pedestals) {
        server.runOnServer(game -> {
            var end = game.getLevel(Level.END);
            for (BlockPos pos : pedestals) {
                if (!(end.getBlockEntity(pos) instanceof EternalPedestalEntity pedestal) || pedestal.isEmpty()) {
                    throw new AssertionError("Missing crystal at " + pos);
                }
                var ritual = pedestal.getRitual();
                if (ritual == null || !PORTAL.equals(ritual.getCenter()) || !(ritual.willActivate() || ritual.isActive())) {
                    throw new AssertionError("Eternal Portal did not start charging at " + pos
                            + " (center: " + (ritual == null ? null : ritual.getCenter()) + ")");
                }
            }
        });
    }

    private static void toggleCrystal(ClientGameTestContext test, TestServerContext server, BlockPos pedestal, boolean insert) {
        double x = pedestal.getX() + 0.5;
        double z = pedestal.getZ() + 2.5;
        server.runCommand("execute in minecraft:the_end run tp @a " + x + " 100 " + z);
        if (insert) {
            ClientScenario.prepareHotbar(test, server, "betterend:eternal_crystal");
        } else {
            ClientScenario.prepareHotbar(test, server);
        }
        test.waitFor(client -> client.player != null && Math.abs(client.player.getX() - x) < 0.01
                && Math.abs(client.player.getZ() - z) < 0.01
                && client.level.getBlockEntity(pedestal) instanceof EternalPedestalEntity entity
                && entity.isEmpty() == insert && client.player.getMainHandItem().isEmpty() != insert);
        ClientScenario.useBlock(test, pedestal, Direction.UP);
        test.waitFor(client -> client.level.getBlockEntity(pedestal) instanceof EternalPedestalEntity entity
                && entity.isEmpty() != insert);
    }

    private static String position(BlockPos pos) {
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    private static String id(String path) {
        return path.contains(":") ? path : "betterend:" + path;
    }

    private static void checkEntityRenderers(ClientGameTestContext test) {
        test.runOnClient(client -> {
            int checked = 0;
            for (var type : BuiltInRegistries.ENTITY_TYPE) {
                var id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
                if (!id.getNamespace().equals("betterend")) continue;
                var entity = type.create(client.level, EntitySpawnReason.COMMAND);
                if (entity == null) throw new AssertionError("Cannot create client fixture for " + id);
                entity.setId(Integer.MAX_VALUE - checked);
                entity.setPos(client.player.position());
                var renderer = client.getEntityRenderDispatcher().getRenderer(entity);
                if (renderer == null || renderer.createRenderState(entity, 0).entityType != type) {
                    throw new AssertionError("Cannot extract a render state for " + id);
                }
                checked++;
            }
            if (checked == 0) throw new AssertionError("No BetterEnd entity renderers checked");
            LoggerFactory.getLogger(BetterEndClientGameTest.class).info("Extracted render states for {} BetterEnd entity types", checked);
        });
    }

    private static void checkElytraFlight(ClientGameTestContext test, TestServerContext server) {
        for (String item : List.of("minecraft:elytra", "betterend:elytra_armored", "betterend:elytra_crystalite")) {
            server.runCommand("item replace entity @a armor.chest with " + item);
            server.runCommand("tp @a 0.5 160 2.5");
            test.waitFor(client -> ClientScenario.itemId(client.player.getItemBySlot(EquipmentSlot.CHEST)).equals(item)
                    && client.player.getY() > 130 && client.player.getY() < 159
                    && client.player.getDeltaMovement().y < 0 && !client.player.onGround());
            test.runOnClient(client -> {
                var player = client.player;
                if (!LivingEntity.canGlideUsing(player.getItemBySlot(EquipmentSlot.CHEST), EquipmentSlot.CHEST)
                        || !player.tryToStartFallFlying()) {
                    throw new AssertionError("The client cannot start gliding with " + item);
                }
                client.getConnection().send(new ServerboundPlayerCommandPacket(
                        player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
            });
            server.waitFor(game -> game.getPlayerList().getPlayers().getFirst().isFallFlying(), 100);
            test.waitFor(client -> client.player.isFallFlying());
            server.runCommand("tp @a 0.5 100 2.5");
            test.waitFor(client -> client.player.onGround() && !client.player.isFallFlying());
        }
        server.runCommand("item replace entity @a armor.chest with minecraft:air");
        LoggerFactory.getLogger(BetterEndClientGameTest.class).info("Both armored elytra variants started and ended gliding normally");
    }
}
