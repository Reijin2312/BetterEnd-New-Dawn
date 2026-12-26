package org.betterx.betterend.gametest;

import org.betterx.betterend.config.FarmersDelightConfig;
import net.neoforged.fml.ModList;
import net.minecraft.tags.TagKey;
import net.minecraft.core.component.DataComponents;
import org.betterx.bclib.config.Configs;
import org.betterx.bclib.config.WoodenContent;
import net.minecraft.world.item.BlockItem;
import org.betterx.betterend.blocks.HydrothermalVentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import org.betterx.betterend.registry.EndEntities;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import org.betterx.betterend.blocks.EndPathBlock;
import org.betterx.betterend.blocks.SulphurCrystalBlock;
import org.betterx.betterend.blocks.UmbrellaTreeClusterBlock;
import org.betterx.betterend.blocks.UmbrellaTreeClusterEmptyBlock;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndItems;
import org.betterx.betterend.registry.EndPortals;
import org.betterx.betterend.registry.EndTags;
import org.betterx.betterend.rituals.EternalRitual;
import org.betterx.betterend.registry.EndBiomes;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Consumer;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;


@EventBusSubscriber(modid = "betterend")
public final class BetterEndGameTests {
    private static final String TEMPLATE = "biome/lantern_woods/stump_1";

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        if (System.getProperty("betterx.clientGameTest.result") != null) return;
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                id("upstream_regressions"), new TestEnvironmentDefinition.AllOf());
        register(event, environment, "farmers_delight_cabinets_and_knives_load_in_game", BetterEndGameTests::farmersDelightCabinetsAndKnivesLoadInGame);
        register(event, environment, "biome_config_keeps_disabled_biomes", BetterEndGameTests::biomeConfigKeepsDisabledBiomes);
        register(event, environment, "november_structures_and_worldgen_tuning_are_loaded", BetterEndGameTests::novemberStructuresAndWorldgenTuningAreLoaded);
        register(event, environment, "paths_restore_their_end_terrain", BetterEndGameTests::pathsRestoreTheirEndTerrain);
        register(event, environment, "late_pedestal_has_block_entity", BetterEndGameTests::latePedestalHasBlockEntity);
        register(event, environment, "lone_eternal_pedestal_does_not_create_broken_ritual", BetterEndGameTests::loneEternalPedestalDoesNotCreateBrokenRitual);
        register(event, environment, "structure_placed_waterloggable_blocks_start_dry", BetterEndGameTests::structurePlacedWaterloggableBlocksStartDry);
        register(event, environment, "dry_crystals_leave_no_water_and_natural_state_tracks_fluid", BetterEndGameTests::dryCrystalsLeaveNoWaterAndNaturalStateTracksFluid);
        register(event, environment, "sulphur_crystal_loot_works_at_every_age", BetterEndGameTests::sulphurCrystalLootWorksAtEveryAge);
        register(event, environment, "natural_umbrella_cluster_refills", BetterEndGameTests::naturalUmbrellaClusterRefills);
        register(event, environment, "invalid_portal_ids_use_safe_fallbacks", BetterEndGameTests::invalidPortalIdsUseSafeFallbacks);
        register(event, environment, "furnace_recipes_are_loaded", BetterEndGameTests::furnaceRecipesAreLoaded);
        register(event, environment, "lacugrove_sapling_survives_on_endstone_dust", BetterEndGameTests::lacugroveSaplingSurvivesOnEndstoneDust);
        register(event, environment, "menger_sponge_has_real_block_properties", BetterEndGameTests::mengerSpongeHasRealBlockProperties);
        register(event, environment, "armor_keeps_configured_durability", BetterEndGameTests::armorKeepsConfiguredDurability);
        register(event, environment, "compatibility_tags_contain_all_biomes_and_furnaces", BetterEndGameTests::compatibilityTagsContainAllBiomesAndFurnaces);
        register(event, environment, "wooden_content_configuration_applies_to_loaded_recipes", BetterEndGameTests::woodenContentConfigurationAppliesToLoadedRecipes);
        register(event, environment, "wooden_chests_transfer_items_through_hoppers", BetterEndGameTests::woodenChestsTransferItemsThroughHoppers);
        register(event, environment, "standard_recipes_match_and_produce_output", BetterEndContentGameTests::everyEnabledStandardRecipeMatchesAndProducesOutput);
        register(event, environment, "packaged_structure_templates_load", BetterEndContentGameTests::everyPackagedStructureTemplateLoads);
        register(event, environment, "end_fish_keeps_appearance_when_caught_and_released", BetterEndGameTests::endFishKeepsAppearanceWhenCaughtAndReleased);
        register(event, environment, "bone_meal_grows_shadow_berries_to_harvest", BetterEndSurvivalGameTests::boneMealGrowsShadowBerriesToHarvest);
        register(event, environment, "bottle_collects_juice_and_preserves_natural_cluster", BetterEndSurvivalGameTests::bottleCollectsJuiceAndPreservesNaturalCluster);
        register(event, environment, "silk_moths_exit_only_through_an_open_hive_entrance", BetterEndSurvivalGameTests::silkMothsExitOnlyThroughAnOpenHiveEntrance);
        register(event, environment, "crystalite_armor_grants_individual_and_full_set_effects", BetterEndSurvivalGameTests::crystaliteArmorGrantsIndividualAndFullSetEffects);
        register(event, environment, "crashed_ship_template_supplies_loot_for_normal_and_trapped_chests", BetterEndSurvivalGameTests::crashedShipTemplateSuppliesLootForNormalAndTrappedChests);
        register(event, environment, "hydrothermal_vent_builds_and_loses_its_bubble_column", BetterEndGameTests::hydrothermalVentBuildsAndLosesItsBubbleColumn);
        register(event, environment, "tall_umbrella_moss_drops_once", BetterEndGameTests::tallUmbrellaMossDropsOnce);
        register(event, environment, "shearing_silk_moth_hive_harvests_once", BetterEndGameTests::shearingSilkMothHiveHarvestsOnce);
        register(event, environment, "end_slime_children_keep_the_parent_variant", BetterEndGameTests::endSlimeChildrenKeepTheParentVariant);
        register(event, environment, "dimension_selects_all_mod_biomes", BetterEndGameTests::dimensionSelectsAllModBiomes);
        register(event, environment, "packaged_recipes_and_loot_tables_load", BetterEndGameTests::packagedRecipesAndLootTablesLoad);
    }

    private static void register(
            RegisterGameTestsEvent event,
            Holder<TestEnvironmentDefinition<?>> environment,
            String name,
            Consumer<GameTestHelper> test
    ) {
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, id(TEMPLATE), 200, 0, true);
        event.registerTest(id(name), new DirectTestInstance(data, test));
    }

    private static final class DirectTestInstance extends GameTestInstance {
        private final Consumer<GameTestHelper> test;

        private DirectTestInstance(TestData<Holder<TestEnvironmentDefinition<?>>> data, Consumer<GameTestHelper> test) {
            super(data);
            this.test = test;
        }

        @Override
        public void run(GameTestHelper helper) {
            test.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return FunctionGameTestInstance.CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("betterend upstream regression");
        }
    }

    private BetterEndGameTests() {
    }

    public static void novemberStructuresAndWorldgenTuningAreLoaded(GameTestHelper helper) {
        assertNovemberStructuresAndWorldgen(helper);
    }

    private static void assertNovemberStructuresAndWorldgen(GameTestHelper helper) {
        var structures = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE);
        var structureSets = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
        for (String path : List.of(
                "crashed_ship", "blossoming_spires_house", "blossoming_spires_ruins",
                "chorus_forest_fallen_tree", "chorus_forest_ruins", "chorus_forest_stump",
                "foggy_mushroomland_tree_house", "lantern_woods_cabin",
                "shadow_forest_small_mansion", "umbrella_jungle_house_1"
        )) {
            Identifier identifier = id(path);
            helper.assertTrue(structures.get(ResourceKey.create(Registries.STRUCTURE, identifier)).isPresent(),
                    "Missing runtime structure betterend:" + path);
            helper.assertTrue(structureSets.get(ResourceKey.create(Registries.STRUCTURE_SET, identifier)).isPresent(),
                    "Missing runtime structure set betterend:" + path);
        }
        try {
            var rarity = org.betterx.betterend.world.features.terrain.BigAuroraCrystalFeature.class
                    .getDeclaredField("RARITY_DIVISOR");
            rarity.setAccessible(true);
            helper.assertTrue(rarity.getInt(null) == 7, "Aurora crystal rarity is not the upstream 1-in-7 value");
        } catch (ReflectiveOperationException exception) {
            helper.fail("Could not verify Aurora crystal rarity: " + exception);
            return;
        }
        assertCrystalMountainTuning(helper);
        assertCrashedShipLoot(helper);
        helper.succeed();
    }

    public static void armorKeepsConfiguredDurability(GameTestHelper helper) {
        assertMaxDamage(helper, EndBlocks.THALLASIUM.helmet, 165);
        assertMaxDamage(helper, EndBlocks.THALLASIUM.chestplate, 240);
        assertMaxDamage(helper, EndBlocks.THALLASIUM.leggings, 225);
        assertMaxDamage(helper, EndBlocks.THALLASIUM.boots, 195);

        assertMaxDamage(helper, EndBlocks.TERMINITE.helmet, 363);
        assertMaxDamage(helper, EndBlocks.TERMINITE.chestplate, 528);
        assertMaxDamage(helper, EndBlocks.TERMINITE.leggings, 495);
        assertMaxDamage(helper, EndBlocks.TERMINITE.boots, 429);

        assertMaxDamage(helper, EndItems.CRYSTALITE_HELMET, 418);
        assertMaxDamage(helper, EndItems.CRYSTALITE_CHESTPLATE, 608);
        assertMaxDamage(helper, EndItems.CRYSTALITE_LEGGINGS, 570);
        assertMaxDamage(helper, EndItems.CRYSTALITE_BOOTS, 494);

        assertMaxDamage(helper, EndItems.AETERNIUM_HELMET, 440);
        assertMaxDamage(helper, EndItems.AETERNIUM_CHESTPLATE, 640);
        assertMaxDamage(helper, EndItems.AETERNIUM_LEGGINGS, 600);
        assertMaxDamage(helper, EndItems.AETERNIUM_BOOTS, 520);

        assertMaxDamage(helper, EndItems.ARMORED_ELYTRA, 900);
        assertMaxDamage(helper, EndItems.CRYSTALITE_ELYTRA, 650);
        helper.succeed();
    }

    public static void pathsRestoreTheirEndTerrain(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        Block path = block("end_moss_path");
        Block source = block("end_moss");
        helper.setBlock(pos, path.defaultBlockState());
        helper.setBlock(pos.above(), Blocks.STONE);

        ((EndPathBlock) path).tick(
                path.defaultBlockState(),
                helper.getLevel(),
                helper.absolutePos(pos),
                RandomSource.create(1L)
        );

        helper.assertBlockPresent(source, pos);
        helper.succeed();
    }

    public static void latePedestalHasBlockEntity(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block("smaragdant_crystal_pedestal"));
        helper.assertTrue(
                helper.getLevel().getBlockEntity(helper.absolutePos(pos)) != null,
                "Smaragdant Crystal Pedestal did not create its block entity"
        );
        helper.succeed();
    }

    public static void loneEternalPedestalDoesNotCreateBrokenRitual(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, EndBlocks.ETERNAL_PEDESTAL);

        EternalRitual ritual = new EternalRitual(helper.getLevel(), helper.absolutePos(pos));
        helper.assertTrue(ritual.getCenter() == null, "A lone pedestal unexpectedly found a ritual center");
        ritual.checkStructure(helper.makeMockPlayer(net.minecraft.world.level.GameType.CREATIVE));
        helper.succeed();
    }

    public static void structurePlacedWaterloggableBlocksStartDry(GameTestHelper helper) {
        for (String id : new String[]{"sulphur_crystal", "smaragdant_crystal_shard", "hydrothermal_vent"}) {
            BlockState state = block(id).defaultBlockState();
            helper.assertTrue(
                    !state.hasProperty(BlockStateProperties.WATERLOGGED)
                            || !state.getValue(BlockStateProperties.WATERLOGGED),
                    id + " defaults to waterlogged"
            );
        }
        helper.succeed();
    }

    public static void dryCrystalsLeaveNoWaterAndNaturalStateTracksFluid(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos.below(), EndBlocks.BRIMSTONE);
        helper.setBlock(pos, EndBlocks.SULPHUR_CRYSTAL.defaultBlockState());
        helper.getLevel().destroyBlock(helper.absolutePos(pos), false);
        helper.assertTrue(helper.getBlockState(pos).isAir() && helper.getBlockState(pos).getFluidState().isEmpty(),
                "Breaking a dry sulphur crystal left a water source");

        BlockState crystal = EndBlocks.SULPHUR_CRYSTAL.defaultBlockState();
        BlockState wet = SulphurCrystalBlock.naturalState(
                crystal, Blocks.WATER.defaultBlockState(), Direction.UP, SulphurCrystalBlock.MAX_AGE);
        BlockState dry = SulphurCrystalBlock.naturalState(
                crystal, Blocks.AIR.defaultBlockState(), Direction.UP, SulphurCrystalBlock.MAX_AGE);
        helper.assertTrue(wet.getValue(SulphurCrystalBlock.WATERLOGGED), "Natural crystal ignored water");
        helper.assertTrue(!dry.getValue(SulphurCrystalBlock.WATERLOGGED), "Natural crystal became wet in air");
        helper.succeed();
    }

    public static void sulphurCrystalLootWorksAtEveryAge(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        for (int age = 0; age <= SulphurCrystalBlock.MAX_AGE; age++) {
            BlockState state = EndBlocks.SULPHUR_CRYSTAL.defaultBlockState()
                    .setValue(SulphurCrystalBlock.FACING, Direction.UP)
                    .setValue(SulphurCrystalBlock.AGE, age);
            helper.setBlock(pos.below(), EndBlocks.BRIMSTONE);
            helper.setBlock(pos, state);
            List<ItemStack> drops = Block.getDrops(
                    state, helper.getLevel(), helper.absolutePos(pos), null, null, new ItemStack(Items.IRON_PICKAXE));
            if (age < SulphurCrystalBlock.MAX_AGE) {
                helper.assertTrue(drops.size() == 1
                                && drops.get(0).is(EndBlocks.SULPHUR_CRYSTAL.asItem())
                                && drops.get(0).getCount() == 1,
                        "Young sulphur crystal did not drop exactly itself at age " + age + ": " + drops);
            } else {
                helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(EndItems.CRYSTALLINE_SULPHUR)),
                        "Fully grown sulphur crystal dropped no crystalline sulphur: " + drops);
            }
        }
        helper.succeed();
    }

    public static void naturalUmbrellaClusterRefills(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockState empty = EndBlocks.UMBRELLA_TREE_CLUSTER_EMPTY.defaultBlockState()
                .setValue(UmbrellaTreeClusterEmptyBlock.NATURAL, true);
        helper.setBlock(pos, empty);
        helper.assertTrue(empty.isRandomlyTicking(), "Natural empty umbrella cluster is not random ticking");
        for (int i = 0; i < 1000 && helper.getBlockState(pos).is(EndBlocks.UMBRELLA_TREE_CLUSTER_EMPTY); i++) {
            BlockState state = helper.getBlockState(pos);
            state.randomTick(helper.getLevel(), helper.absolutePos(pos), helper.getLevel().getRandom());
        }
        BlockState filled = helper.getBlockState(pos);
        helper.assertTrue(filled.is(EndBlocks.UMBRELLA_TREE_CLUSTER), "Natural umbrella cluster never refilled");
        helper.assertTrue(filled.getValue(UmbrellaTreeClusterBlock.NATURAL), "Refilled cluster lost its natural flag");
        helper.succeed();
    }

    public static void invalidPortalIdsUseSafeFallbacks(GameTestHelper helper) {
        int expected = EndPortals.getColor(0);
        helper.assertTrue(EndPortals.getColor(-1) == expected, "Negative portal ID has no safe color fallback");
        helper.assertTrue(EndPortals.getColor(Integer.MAX_VALUE) == expected,
                "Oversized portal ID has no safe color fallback");
        helper.assertTrue(EndPortals.getWorld(helper.getLevel().getServer(), Integer.MAX_VALUE)
                        == helper.getLevel().getServer().overworld(),
                "Oversized portal ID has no safe world fallback");
        helper.succeed();
    }

    public static void furnaceRecipesAreLoaded(GameTestHelper helper) {
        for (String id : new String[]{
                "end_fish_smelting",
                "end_berry_smelting",
                "chorus_mushroom_smelting",
                "bolux_mushroom_smelting"
        }) {
            helper.assertTrue(
                    helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, id(id))).isPresent(),
                    "Missing furnace recipe betterend:" + id
            );
        }
        helper.succeed();
    }

    public static void lacugroveSaplingSurvivesOnEndstoneDust(GameTestHelper helper) {
        assertSurvivesOn(helper, "lacugrove_sapling", "endstone_dust", new BlockPos(1, 2, 1));
        helper.succeed();
    }

    public static void mengerSpongeHasRealBlockProperties(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockState state = EndBlocks.MENGER_SPONGE.defaultBlockState();
        helper.setBlock(pos, state);
        helper.assertTrue(
                state.getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) > 0.0F,
                "Menger Sponge still breaks instantly"
        );
        helper.assertTrue(
                state.getSounds().equals(Blocks.SPONGE.defaultBlockState().getSounds()),
                "Menger Sponge does not use sponge sounds"
        );
        helper.succeed();
    }

    private static void assertMaxDamage(GameTestHelper helper, Item item, int expected) {
        int actual = new ItemStack(item).getMaxDamage();
        helper.assertTrue(
                actual == expected,
                BuiltInRegistries.ITEM.getKey(item) + " has max damage " + actual + ", expected " + expected
        );
    }

    public static void compatibilityTagsContainAllBiomesAndFurnaces(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        assertAllEndBiomesTagged(helper, biomes);
        for (Block furnace : List.of(
                EndBlocks.END_STONE_FURNACE,
                EndBlocks.FLAVOLITE.furnace,
                EndBlocks.VIOLECITE.furnace,
                EndBlocks.SULPHURIC_ROCK.furnace,
                EndBlocks.VIRID_JADESTONE.furnace,
                EndBlocks.AZURE_JADESTONE.furnace,
                EndBlocks.SANDY_JADESTONE.furnace,
                EndBlocks.UMBRALITH.furnace
        )) {
            helper.assertTrue(
                    furnace.defaultBlockState().is(EndTags.FURNACES),
                    "Furnace is missing from common workstation tag: " + furnace
            );
        }
        helper.succeed();
    }

    private static void assertAllEndBiomesTagged(GameTestHelper helper, net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.level.biome.Biome> biomes) {
        try {
            for (var field : EndBiomes.class.getFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                        && org.betterx.betterend.world.biome.EndBiomeKey.class.isAssignableFrom(field.getType())) {
                    var key = (org.betterx.betterend.world.biome.EndBiomeKey<?, ?>) field.get(null);
                    var biome = biomes.getOrThrow(key.key);
                    if (biome.is(EndTags.IS_END_CAVE)) {
                        helper.assertFalse(biome.is(BiomeTags.IS_END),
                                "BetterEnd cave biome leaked into the surface minecraft:is_end tag: " + key.key);
                    } else {
                        helper.assertTrue(biome.is(BiomeTags.IS_END),
                                "BetterEnd surface biome is missing from minecraft:is_end: " + key.key);
                    }
                }
            }
        } catch (IllegalAccessException exception) {
            helper.fail("Could not inspect BetterEnd biome keys: " + exception);
        }
    }

    private static void assertCrystalMountainTuning(GameTestHelper helper) {
        try {
            Class<?> type = org.betterx.betterend.world.structures.piece.CrystalMountainPiece.class;
            helper.assertTrue(intConstant(type, "CRYSTAL_BIG_MAX_COUNT") == 6,
                    "Crystal Mountain large-crystal budget differs from upstream");
            helper.assertTrue(intConstant(type, "CROWN_MIN_COUNT") == 3,
                    "Crystal Mountain crown minimum differs from upstream");
            helper.assertTrue(intConstant(type, "CROWN_MAX_COUNT") == 5,
                    "Crystal Mountain crown maximum differs from upstream");
            helper.assertTrue(Math.abs(floatConstant(type, "CRYSTAL_END_STONE_CRYSTAL_CHANCE") - 0.03F) < 0.0001F,
                    "Crystal Mountain end-stone crystal density differs from upstream");
            helper.assertTrue(Math.abs(floatConstant(type, "CRYSTAL_MOSS_CRYSTAL_CHANCE") - 0.02F) < 0.0001F,
                    "Crystal Mountain moss crystal density differs from upstream");
        } catch (ReflectiveOperationException exception) {
            helper.fail("Could not verify Crystal Mountain tuning: " + exception);
        }
    }

    private static int intConstant(Class<?> type, String name) throws ReflectiveOperationException {
        var field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(null);
    }

    private static float floatConstant(Class<?> type, String name) throws ReflectiveOperationException {
        var field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getFloat(null);
    }

    private static void assertCrashedShipLoot(GameTestHelper helper) {
        String resource = "data/betterend/structure/crashed_ship.nbt";
        try (var input = BetterEndGameTests.class.getClassLoader().getResourceAsStream(resource)) {
            helper.assertTrue(input != null, "Missing crashed ship structure template");
            if (input == null) return;
            try (var gzip = new java.util.zip.GZIPInputStream(input)) {
                String nbt = new String(gzip.readAllBytes(), java.nio.charset.StandardCharsets.ISO_8859_1);
                String lootTable = "minecraft:chests/end_city_treasure";
                int first = nbt.indexOf(lootTable);
                int second = first < 0 ? -1 : nbt.indexOf(lootTable, first + lootTable.length());
                helper.assertTrue(first >= 0 && second >= 0,
                        "Both crashed ship containers must use End City treasure");
                helper.assertTrue(nbt.indexOf(lootTable, second + lootTable.length()) < 0,
                        "Crashed ship has an unexpected third loot container");
                helper.assertTrue(!nbt.contains("LootTableSeed"),
                        "Crashed ship loot must use an independent random seed when opened");
            }
        } catch (java.io.IOException exception) {
            helper.fail("Could not inspect crashed ship loot: " + exception);
        }
    }

    private static void assertSurvivesOn(GameTestHelper helper, String saplingId, String soilId, BlockPos pos) {
        Block sapling = block(saplingId);
        helper.setBlock(pos.below(), block(soilId));
        helper.setBlock(pos, sapling);
        helper.assertTrue(
                sapling.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(pos)),
                saplingId + " does not survive on " + soilId
        );
    }

    private static Block block(String path) {
        Block block = BuiltInRegistries.BLOCK.getValue(id(path));
        if (block == Blocks.AIR) {
            throw new IllegalStateException("Missing BetterEnd block: " + path);
        }
        return block;
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("betterend", path);
    }

    public static void woodenContentConfigurationAppliesToLoadedRecipes(GameTestHelper helper) {
        var config = Configs.MAIN_CONFIG;
        var recipes = helper.getLevel().getServer().getRecipeManager();
        var checks = java.util.Map.of(
                "dragon_tree_chair", config.woodenFurniture(),
                "dragon_tree_chest", config.woodenUtilityBlocks(),
                "dragon_tree_planks", true
        );
        checks.forEach((name, enabled) -> {
            var id = Identifier.tryParse("betterend:" + name);
            var item = BuiltInRegistries.ITEM.getOptional(id).orElseThrow();
            helper.assertTrue(item instanceof BlockItem, "Saved block item was unregistered: " + id);
            helper.assertTrue(WoodenContent.visibleInCreative(item) == enabled, "Wrong creative visibility: " + id);
            helper.assertTrue(recipes.byKey(ResourceKey.create(Registries.RECIPE, id)).isPresent() == enabled,
                    "Wrong availability in the live recipe manager: " + id);
        });
        helper.succeed();
    }

    public static void woodenChestsTransferItemsThroughHoppers(GameTestHelper helper) {
        var chest = BuiltInRegistries.BLOCK.stream()
                .filter(block -> BuiltInRegistries.BLOCK.getKey(block).toString().equals("betterend:dragon_tree_chest"))
                .findFirst().orElseThrow(() -> new AssertionError("Missing dragon_tree_chest"));
        var hopperPos = new BlockPos(1, 1, 1);
        var sourcePos = hopperPos.above();
        var destinationPos = hopperPos.below();
        helper.setBlock(destinationPos, chest);
        helper.setBlock(hopperPos, Blocks.HOPPER);
        helper.setBlock(sourcePos, chest);
        var level = helper.getLevel();
        var source = level.getBlockEntity(helper.absolutePos(sourcePos));
        var destination = level.getBlockEntity(helper.absolutePos(destinationPos));
        helper.assertTrue(source instanceof Container && destination instanceof Container,
                "Both wooden chests must have a container block entity");
        var input = (Container) source;
        var output = (Container) destination;
        input.setItem(0, new ItemStack(Items.STICK, 3));
        helper.succeedWhen(() -> {
            helper.assertTrue(input.isEmpty(), "Hopper did not extract all items from the wooden chest");
            var stack = output.getItem(0);
            helper.assertTrue(stack.is(Items.STICK) && stack.getCount() == 3,
                    "Hopper did not insert exactly three sticks into the wooden chest");
            var pos = helper.absolutePos(destinationPos);
            var restored = BlockEntity.loadStatic(pos, level.getBlockState(pos),
                    destination.saveWithFullMetadata(level.registryAccess()), level.registryAccess());
            helper.assertTrue(restored instanceof Container, "Saved wooden chest did not load as a container");
            var savedStack = ((Container) restored).getItem(0);
            helper.assertTrue(savedStack.is(Items.STICK) && savedStack.getCount() == 3,
                    "Wooden chest lost its inventory after saving and loading");
        });
    }

    public static void endFishKeepsAppearanceWhenCaughtAndReleased(GameTestHelper helper) {
        var level = helper.getLevel();
        var type = EndEntities.END_FISH.type();
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.WATER);
        var fish = helper.spawn(type, pos);
        var appearance = new CompoundTag();
        appearance.putInt("Variant", 6);
        appearance.putInt("Scale", 12);
        fish.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), appearance));
        fish.setPos(Vec3.atCenterOf(helper.absolutePos(pos)));
        helper.assertTrue(fish.getVariant() == 6 && fish.getFishScale() == 1.125F, "Invalid End Fish test fixture");

        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.assertTrue(fish.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction(),
                "The water bucket did not catch the End Fish");
        var filledBucket = player.getMainHandItem();
        helper.assertTrue(filledBucket.is(EndItems.BUCKET_END_FISH) && fish.isRemoved(),
                "Catching must replace the bucket and remove the fish from the world");

        var releasePos = helper.absolutePos(pos);
        var bucket = (MobBucketItem) filledBucket.getItem();
        helper.assertTrue(bucket.emptyContents(player, level, releasePos, null), "Could not empty the End Fish bucket");
        bucket.checkExtraContent(player, level, filledBucket, releasePos);
        var released = level.getEntities(type, new AABB(releasePos).inflate(1), entity -> !entity.isRemoved());
        helper.assertTrue(released.size() == 1, "The bucket must release exactly one End Fish");
        var releasedFish = released.getFirst();
        helper.assertTrue(releasedFish.fromBucket() && releasedFish.getVariant() == 6
                        && releasedFish.getFishScale() == 1.125F,
                "The released End Fish must retain its original variant and scale");
        helper.succeed();
    }

    public static void hydrothermalVentBuildsAndLosesItsBubbleColumn(GameTestHelper helper) {
        var vent = new BlockPos(1, 1, 1);
        var water = vent.above();
        helper.setBlock(vent.below(), EndBlocks.SULPHURIC_ROCK.stone);
        helper.setBlock(vent, EndBlocks.HYDROTHERMAL_VENT.defaultBlockState()
                .setValue(HydrothermalVentBlock.WATERLOGGED, true));
        helper.setBlock(water, Blocks.WATER);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(helper.getBlockState(water).is(EndBlocks.VENT_BUBBLE_COLUMN),
                        "A submerged hydrothermal vent must create a bubble column"))
                .thenExecute(() -> helper.setBlock(vent.below(), Blocks.STONE))
                .thenWaitUntil(() -> helper.assertTrue(helper.getBlockState(vent).is(Blocks.WATER)
                        && helper.getBlockState(water).is(Blocks.WATER),
                        "The vent and its column must turn back into water when the sulphuric rock is removed"))
                .thenSucceed();
    }

    public static void tallUmbrellaMossDropsOnce(GameTestHelper helper) {
        var lower = new BlockPos(1, 2, 1);
        var upper = lower.above();
        helper.setBlock(lower.below(), EndBlocks.END_MOSS);
        var level = helper.getLevel();
        var area = new net.minecraft.world.phys.AABB(helper.absolutePos(lower)).inflate(2);
        for (var moss : java.util.List.of(EndBlocks.UMBRELLA_MOSS_TALL, EndBlocks.TWISTED_UMBRELLA_MOSS_TALL)) {
            for (var broken : java.util.List.of(lower, upper)) {
                var state = moss.defaultBlockState();
                helper.setBlock(lower, state.setValue(org.betterx.bclib.blocks.BaseDoublePlantBlock.TOP, false));
                helper.setBlock(upper, state.setValue(org.betterx.bclib.blocks.BaseDoublePlantBlock.TOP, true));
                helper.assertTrue(level.destroyBlock(helper.absolutePos(broken), true), "Expected to break tall moss");
                helper.assertTrue(helper.getBlockState(lower).isAir() && helper.getBlockState(upper).isAir(),
                        "Breaking either half must remove the whole plant");
                var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area,
                        entity -> entity.getItem().is(moss.asItem()));
                int count = drops.stream().mapToInt(entity -> entity.getItem().getCount()).sum();
                helper.assertTrue(count == 1, "Expected one tall moss from " + moss + " at " + broken + ", got " + count);
                drops.forEach(net.minecraft.world.entity.item.ItemEntity::discard);
            }
        }
        helper.succeed();
    }

    public static void shearingSilkMothHiveHarvestsOnce(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, EndBlocks.SILK_MOTH_HIVE.defaultBlockState()
                .setValue(org.betterx.betterend.blocks.SilkMothHiveBlock.FACING, net.minecraft.core.Direction.EAST).setValue(org.betterx.betterend.blocks.SilkMothHiveBlock.FULLNESS, 3));
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var shears = new ItemStack(Items.SHEARS);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, shears);
        helper.useBlock(pos, player);
        helper.useBlock(pos, player);
        var drops = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(helper.absolutePos(pos)).inflate(2), entity -> entity.getItem().is(EndItems.SILK_FIBER));
        helper.assertTrue(drops.size() == 1, "Only the full hive should drop a stack of silk fibre");
        int count = drops.getFirst().getItem().getCount();
        helper.assertTrue(count >= 8 && count <= 16, "Expected 8–16 silk fibre, got " + count);
        helper.assertTrue(helper.getBlockState(pos).getValue(org.betterx.betterend.blocks.SilkMothHiveBlock.FULLNESS) == 0
                        && shears.getDamageValue() == 1,
                "One harvest must empty the hive and use one point of shears durability");
        helper.succeed();
    }

    public static void endSlimeChildrenKeepTheParentVariant(GameTestHelper helper) {
        var type = org.betterx.betterend.registry.EndEntities.END_SLIME.type();
        var spawn = new BlockPos(1, 1, 1);
        var parent = helper.spawn(type, spawn);
        parent.setNoAi(true);
        parent.setSlimeType(3);
        parent.setSize(4, true);
        helper.hurt(parent, helper.getLevel().damageSources().genericKill(), 1000);
        helper.succeedWhen(() -> {
            var area = new net.minecraft.world.phys.AABB(helper.absolutePos(spawn)).inflate(3);
            var children = helper.getLevel().getEntitiesOfClass(org.betterx.betterend.entity.EndSlimeEntity.class,
                    area, slime -> slime != parent);
            helper.assertTrue(children.size() >= 2 && children.size() <= 4,
                    "Expected two to four End Slime children, got " + children.size());
            helper.assertTrue(children.stream().allMatch(slime -> slime.getSlimeType() == 3 && slime.getSize() == 2),
                    "End Slime children must retain the parent variant and half its size");
        });
    }

    public static void dimensionSelectsAllModBiomes(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.END);
        helper.assertTrue(level != null, "Missing End dimension");
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var resolver = source.createUncachedResolver(level.getChunkSource().randomState());
        var expected = new java.util.TreeSet<Identifier>();
        level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME).listElements()
                .filter(biome -> !biome.is(EndTags.IS_END_CAVE))
                .map(biome -> biome.key().identifier())
                .filter(id -> id.getNamespace().equals("betterend")).forEach(expected::add);
        var remaining = new java.util.TreeSet<>(expected);
        var samples = new java.util.TreeMap<Identifier, BlockPos>();
        var caves = new java.util.TreeSet<Identifier>();
        level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME).get(EndTags.IS_END_CAVE)
                .orElseThrow().forEach(biome -> biome.unwrapKey().map(ResourceKey::identifier)
                        .filter(id -> id.getNamespace().equals("betterend")).ifPresent(caves::add));
        helper.assertTrue(caves.size() == 6, "Expected six BetterEnd cave biomes, got " + caves);
        var remainingCaves = new java.util.TreeSet<>(caves);
        for (int radius = 512; radius <= 4096 && (!remaining.isEmpty() || !remainingCaves.isEmpty()); radius *= 2) {
            for (int quartX = -radius + 7; quartX <= radius; quartX += 37) {
                for (int quartZ = -radius + 11; quartZ <= radius; quartZ += 39) {
                    var sampled = resolver.getNoiseBiome(quartX, 24, quartZ).unwrapKey()
                            .map(ResourceKey::identifier).orElseThrow();
                    if (remaining.remove(sampled)) samples.put(sampled, new BlockPos(quartX, 24, quartZ));
                    EndBiomes.getCaveBiome(quartX * 4, quartZ * 4).biome.unwrapKey().map(ResourceKey::identifier)
                            .ifPresent(remainingCaves::remove);
                }
            }
        }
        helper.assertTrue(expected.size() >= 21, "Incomplete End biome pool: " + expected);
        helper.assertTrue(remaining.isEmpty(), "Active End biome resolver never selected " + remaining);
        samples.forEach((id, pos) -> {
            var chunk = level.getChunk(pos.getX() >> 2, pos.getZ() >> 2,
                    net.minecraft.world.level.chunk.status.ChunkStatus.BIOMES, true);
            var generated = chunk.getBiome(pos.getX() * 4, pos.getY() * 4, pos.getZ() * 4).unwrapKey()
                    .map(ResourceKey::identifier).orElseThrow();
            helper.assertTrue(id.equals(generated), "Expected " + id + " in generated chunk at " + pos + ", got " + generated);
        });
        org.slf4j.LoggerFactory.getLogger(BetterEndGameTests.class).info("Active End generation verified all {} mod biomes: {}",
                expected.size(), expected);
        helper.assertTrue(remainingCaves.isEmpty(), "End cave picker never selected " + remainingCaves);
        org.slf4j.LoggerFactory.getLogger(BetterEndGameTests.class).info("End cave picker selected all six cave biomes: {}", caves);
        helper.succeed();
    }

    public static void packagedRecipesAndLootTablesLoad(GameTestHelper helper) {
        if (org.betterx.bclib.BCLib.isDevEnvironment()) {
            helper.assertTrue(BuiltInRegistries.ITEM.getOptional(id("debug/village_loot")).orElse(null)
                            instanceof org.betterx.bclib.items.DebugDataItem,
                    "Debug loot item must be registered before the item registry freezes");
        }
        var server = helper.getLevel().getServer();
        var recipes = net.minecraft.resources.FileToIdConverter.json("recipe");
        var recipeIds = recipes.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betterend"))
                .map(recipes::fileToId)
                .filter(WoodenContent::generatedRecipeEnabled)
                .sorted()
                .toList();
        var lootTables = net.minecraft.resources.FileToIdConverter.registry(net.minecraft.core.registries.Registries.LOOT_TABLE);
        var lootIds = lootTables.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betterend"))
                .map(lootTables::fileToId)
                .sorted()
                .toList();
        if (recipeIds.isEmpty() || lootIds.isEmpty()) {
            throw new AssertionError("Expected the mod's recipes and loot tables in the active data packs");
        }
        var loadedLoot = server.reloadableRegistries().lookup().lookupOrThrow(net.minecraft.core.registries.Registries.LOOT_TABLE);
        var missingRecipes = recipeIds.stream().filter(id -> server.getRecipeManager().byKey(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, id)).isEmpty()).toList();
        var missingLoot = lootIds.stream().filter(id -> loadedLoot.get(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, id)).isEmpty()).toList();
        if (!missingRecipes.isEmpty() || !missingLoot.isEmpty()) {
            throw new AssertionError("Packaged data failed to load. Recipes: " + missingRecipes + ", loot tables: " + missingLoot);
        }
        org.slf4j.LoggerFactory.getLogger(BetterEndGameTests.class).info("Loaded all {} mod recipes and {} loot tables", recipeIds.size(), lootIds.size());
        helper.succeed();
    }

    public static void biomeConfigKeepsDisabledBiomes(GameTestHelper helper) {
        try {
            org.betterx.betterend.config.BiomeConfigMigrationTest.run();
        } catch (java.io.IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
        helper.succeed();
    }

    public static void farmersDelightCabinetsAndKnivesLoadInGame(GameTestHelper helper) {
        var level = helper.getLevel();
        var cabinetId = Identifier.tryParse("betterend:dragon_tree_cabinet");
        var knifeId = Identifier.tryParse("betterend:thallasium_knife");
        boolean installed = (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight"));
        var cabinet = BuiltInRegistries.BLOCK.getOptional(cabinetId);
        var knife = BuiltInRegistries.ITEM.getOptional(knifeId);
        helper.assertTrue(cabinet.isPresent() == installed && knife.isPresent() == installed,
                "Farmer's Delight entries must follow the installed mod");
        for (var itemId : java.util.List.of(cabinetId, knifeId)) {
            var recipeId = itemId.withPath("compat/farmersdelight/" + itemId.getPath());
            helper.assertTrue(level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, recipeId)).isPresent() == installed,
                    "Wrong availability of " + recipeId);
        }
        if (installed) {
            var pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, cabinet.orElseThrow());
            helper.assertTrue(level.getBlockState(helper.absolutePos(pos)).is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE),
                    "The Farmer's Delight cabinet must be mineable with an axe");
            var blockEntity = level.getBlockEntity(helper.absolutePos(pos));
            helper.assertTrue(blockEntity instanceof Container && blockEntity.getType().isValid(level.getBlockState(helper.absolutePos(pos))),
                    "The Farmer's Delight cabinet block entity must support the new block");
            var storage = (Container) blockEntity;
            storage.setItem(0, new ItemStack(net.minecraft.world.item.Items.STICK, 3));
            helper.assertTrue(storage.getItem(0).getCount() == 3, "Cabinet must store its inventory");
            var stoveId = Identifier.tryParse("farmersdelight:stove");
            var stove = BuiltInRegistries.ITEM.getOptional(stoveId).orElseThrow().getDefaultInstance();
            helper.assertTrue(stoveId.equals(stove.get(DataComponents.ITEM_MODEL)),
                    "Farmer's Delight stove must keep its own item model when knives are registered");
            var stack = new ItemStack(knife.orElseThrow());
            helper.assertTrue(knifeId.equals(stack.get(DataComponents.ITEM_MODEL)),
                    "The knife must keep its own item model");
            var attributes = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
            helper.assertTrue(attributes != null && !attributes.modifiers().isEmpty(),
                    "The knife must keep its attack attributes");
            var knives = TagKey.create(Registries.ITEM, Identifier.tryParse("c:tools/knife"));
            helper.assertTrue(stack.is(knives) && stack.isDamageableItem(), "The knife must support durability and cutting recipes");
            var ironKnife = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse("farmersdelight:iron_knife")).orElseThrow();
            helper.assertTrue(stack.getItem().getClass() == ironKnife.getClass(),
                    "The knife must use the installed Farmer's Delight implementation");
            helper.assertTrue(stack.getMaxDamage() == org.betterx.betterend.item.material.EndToolMaterial.THALLASIUM.toolMaterial().durability(),
                    "The knife must keep the durability of its BetterX material");
            var referenceWeapon = ironKnife.getDefaultInstance().get(DataComponents.WEAPON);
            helper.assertTrue(referenceWeapon != null && referenceWeapon.equals(stack.get(DataComponents.WEAPON)),
                    "The knife must take the same durability loss on attack as Farmer's Delight knives");
            cutBeefOnFarmersDelightBoard(helper, stack);
        }
        helper.succeed();
    }

    private static void cutBeefOnFarmersDelightBoard(GameTestHelper helper, ItemStack knife) {
        var level = helper.getLevel();
        var boardId = Identifier.fromNamespaceAndPath("farmersdelight", "cutting_board");
        var boardBlock = BuiltInRegistries.BLOCK.getOptional(boardId).orElseThrow();
        var boardPos = new BlockPos(2, 1, 1);
        helper.setBlock(boardPos.below(), net.minecraft.world.level.block.Blocks.STONE);
        helper.setBlock(boardPos, boardBlock);
        var board = (vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity)
                level.getBlockEntity(helper.absolutePos(boardPos));
        helper.assertTrue(board != null, "Missing Farmer's Delight cutting board entity");
        var leftover = board.addItem(new ItemStack(net.minecraft.world.item.Items.BEEF));
        helper.assertTrue(leftover.isEmpty(), "The cutting board must accept the test ingredient");
        helper.assertTrue(board.processStoredItemUsingTool(knife, null), "The cutting board rejected the mod's knife");
        helper.assertTrue(board.isEmpty() && knife.getDamageValue() == 1,
                "A cut must consume the ingredient and use one point of durability");
        var mincedBeef = BuiltInRegistries.ITEM.getOptional(
                Identifier.fromNamespaceAndPath("farmersdelight", "minced_beef")).orElseThrow();
        var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(helper.absolutePos(boardPos)).inflate(1.0),
                item -> item.getItem().is(mincedBeef));
        helper.assertTrue(drops.stream().mapToInt(drop -> drop.getItem().getCount()).sum() == 2,
                "The actual Farmer's Delight recipe must drop two pieces of minced beef");
    }
}
