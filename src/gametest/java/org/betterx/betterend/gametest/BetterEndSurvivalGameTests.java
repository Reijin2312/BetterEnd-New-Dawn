package org.betterx.betterend.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import org.betterx.bclib.blocks.BaseCropBlock;
import org.betterx.bclib.complexmaterials.set.wood.WoodSlots;
import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.blocks.SilkMothHiveBlock;
import org.betterx.betterend.blocks.UmbrellaTreeClusterBlock;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndEntities;
import org.betterx.betterend.registry.EndItems;
import org.betterx.wover.tag.api.predefined.CommonItemTags;

import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder("betterend")
@PrefixGameTestTemplate(false)
public final class BetterEndSurvivalGameTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    @GameTest(template = "biome/lantern_woods/stump_1")
    public static void boneMealGrowsShadowBerriesToHarvest(GameTestHelper helper) {
        helper.setBlock(POS.below(), EndBlocks.SHADOW_GRASS);
        helper.setBlock(POS, EndBlocks.SHADOW_BERRY);
        var level = helper.getLevel();
        var pos = helper.absolutePos(POS);
        var boneMeal = new ItemStack(Items.BONE_MEAL, 4);
        for (int age = 1; age <= 3; age++) {
            helper.assertTrue(BoneMealItem.growCrop(boneMeal, level, pos), "Bone meal rejected an immature Shadow Berry");
            helper.assertTrue(level.getBlockState(pos).getValue(BaseCropBlock.AGE) == age,
                    "Shadow Berry should reach growth stage " + age);
        }
        helper.assertTrue(!BoneMealItem.growCrop(boneMeal, level, pos) && boneMeal.getCount() == 1,
                "A mature crop must not consume any more bone meal");
        var drops = Block.getDrops(level.getBlockState(pos), level, pos, null, null, ItemStack.EMPTY);
        helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(EndItems.SHADOW_BERRY_RAW)),
                "Harvesting mature Shadow Berries must yield berries");
        helper.succeed();
    }

    @GameTest(template = "biome/lantern_woods/stump_1")
    public static void bottleCollectsJuiceAndPreservesNaturalCluster(GameTestHelper helper) {
        helper.setBlock(POS, EndBlocks.UMBRELLA_TREE_CLUSTER.defaultBlockState()
                .setValue(UmbrellaTreeClusterBlock.NATURAL, true));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 2));
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        var state = helper.getBlockState(POS);
        helper.assertTrue(state.is(EndBlocks.UMBRELLA_TREE_CLUSTER_EMPTY)
                        && state.getValue(UmbrellaTreeClusterBlock.NATURAL),
                "Bottling must empty the cluster and preserve its natural regrowth flag");
        helper.assertTrue(player.getMainHandItem().getCount() == 1
                        && player.getInventory().contains(new ItemStack(EndItems.UMBRELLA_CLUSTER_JUICE)),
                "Only the full cluster should exchange a glass bottle for juice");
        helper.succeed();
    }

    @GameTest(template = "biome/lantern_woods/stump_1")
    public static void silkMothsExitOnlyThroughAnOpenHiveEntrance(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(POS);
        var exit = POS.east();
        var state = EndBlocks.SILK_MOTH_HIVE.defaultBlockState().setValue(SilkMothHiveBlock.FACING, Direction.EAST);
        helper.setBlock(POS, state);
        helper.setBlock(exit, Blocks.STONE);
        state.randomTick(level, pos, level.getRandom());
        var bounds = new AABB(pos).inflate(3);
        var mothType = EndEntities.SILK_MOTH.type();
        helper.assertTrue(level.getEntities(mothType, bounds, entity -> true).isEmpty(),
                "The hive must not spawn a moth into a blocked exit");
        helper.setBlock(exit, Blocks.AIR);
        state.randomTick(level, pos, level.getRandom());
        var moths = level.getEntities(mothType, bounds, entity -> true);
        helper.assertTrue(moths.size() == 1 && moths.getFirst().blockPosition().equals(helper.absolutePos(exit)),
                "Opening the hive must allow exactly one moth out through its front");
        helper.succeed();
    }

    @GameTest(template = "biome/lantern_woods/stump_1", timeoutTicks = 155)
    public static void crystaliteArmorGrantsIndividualAndFullSetEffects(GameTestHelper helper) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, Blocks.AIR);
        helper.setBlock(POS.above(), Blocks.AIR);
        var wearer = helper.spawnWithNoFreeWill(EndEntities.SILK_MOTH.type(), POS);
        wearer.setItemSlot(EquipmentSlot.CHEST, new ItemStack(EndItems.CRYSTALITE_CHESTPLATE));
        wearer.setItemSlot(EquipmentSlot.LEGS, new ItemStack(EndItems.CRYSTALITE_LEGGINGS));
        wearer.setItemSlot(EquipmentSlot.FEET, new ItemStack(EndItems.CRYSTALITE_BOOTS));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(wearer.hasEffect(MobEffects.DIG_SPEED) && wearer.hasEffect(MobEffects.MOVEMENT_SPEED),
                        "Chestplate and boots must grant Haste and Speed"))
                .thenExecute(() -> {
                    helper.assertTrue(!wearer.hasEffect(MobEffects.REGENERATION), "Partial Crystalite set granted Regeneration");
                    wearer.setItemSlot(EquipmentSlot.HEAD, new ItemStack(EndItems.CRYSTALITE_HELMET));
                })
                .thenWaitUntil(() -> helper.assertTrue(wearer.hasEffect(MobEffects.REGENERATION),
                        "Full Crystalite set must grant Regeneration"))
                .thenSucceed();
    }

    @GameTest(template = "biome/lantern_woods/stump_1")
    public static void crashedShipTemplateSuppliesLootForNormalAndTrappedChests(GameTestHelper helper) {
        var level = helper.getLevel();
        var template = level.getStructureManager().get(ResourceLocation.fromNamespaceAndPath("betterend", "crashed_ship"))
                .orElseThrow(() -> new AssertionError("Crashed Ship template did not load"));
        var lootTables = level.getServer().reloadableRegistries().lookup().lookupOrThrow(Registries.LOOT_TABLE);
        var settings = new StructurePlaceSettings();
        for (Block block : List.of(Blocks.CHEST, Blocks.TRAPPED_CHEST)) {
            var chests = template.filterBlocks(BlockPos.ZERO, settings, block);
            helper.assertTrue(!chests.isEmpty(), "Missing " + block + " in the Crashed Ship template");
            for (var chest : chests) {
                var data = chest.nbt();
                ResourceLocation id = data == null ? null : ResourceLocation.tryParse(data.getString("LootTable"));
                helper.assertTrue(id != null && lootTables.get(ResourceKey.create(Registries.LOOT_TABLE, id)).isPresent(),
                        "Crashed Ship " + block + " has no usable loot table");
            }
        }
        helper.succeed();
    }

    @GameTest(template = "biome/lantern_woods/stump_1")
    public static void compostableItemsWorkInVanillaAndBetterEndComposters(GameTestHelper helper) {
        int checked = 0;
        for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(CommonItemTags.COMPOSTABLE)) {
            var item = holder.value();
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (!BetterEnd.MOD_ID.equals(id.getNamespace())) {
                continue;
            }
            float chance = ComposterBlock.getValue(new ItemStack(item));
            helper.assertTrue(chance > 0.0F && chance <= 1.0F,
                    "Tagged compostable item " + id + " has invalid NeoForge compostable chance: " + chance);
            checked++;
        }
        helper.assertTrue(checked > 0, "Expected BetterEnd items in wover:compostable tag");

        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var level = helper.getLevel();
        var worldPos = helper.absolutePos(POS);
        for (Block composter : List.of(Blocks.COMPOSTER, EndBlocks.DRAGON_TREE.getBlock(WoodSlots.COMPOSTER))) {
            for (Block foliage : List.of(EndBlocks.DRAGON_TREE_SAPLING, EndBlocks.DRAGON_TREE_LEAVES)) {
                level.setBlockAndUpdate(worldPos, composter.defaultBlockState());
                var stack = new ItemStack(foliage);
                var state = ComposterBlock.insertItem(player, level.getBlockState(worldPos), level, stack, worldPos);
                helper.assertTrue(state.getValue(ComposterBlock.LEVEL) == 1 && stack.isEmpty(),
                        foliage + " must compost in " + composter);
            }
        }
        helper.succeed();
    }
}
