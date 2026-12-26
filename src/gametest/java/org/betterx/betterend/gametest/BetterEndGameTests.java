package org.betterx.betterend.gametest;

import net.minecraft.world.item.TieredItem;
import org.betterx.bclib.config.WoodenContent;
import net.minecraft.world.item.BlockItem;
import org.betterx.bclib.config.Configs;
import net.minecraft.tags.TagKey;
import net.neoforged.fml.ModList;
import org.betterx.betterend.blocks.HydrothermalVentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.betterx.betterend.config.FarmersDelightConfig;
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
import org.betterx.datagen.betterend.worldgen.EndBiomesProvider;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import java.util.Optional;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.capabilities.Capabilities;

import java.util.List;

import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("betterend")
@PrefixGameTestTemplate(false)
public final class BetterEndGameTests {
    private static final String TEMPLATE = "biome/lantern_woods/stump_1";

    private BetterEndGameTests() {
    }

    @GameTest(template = TEMPLATE)
    public static void farmersDelightCabinetsAndKnivesLoadInGame(GameTestHelper helper) {
        var level = helper.getLevel();
        var cabinetId = ResourceLocation.tryParse("betterend:dragon_tree_cabinet");
        var knifeId = ResourceLocation.tryParse("betterend:thallasium_knife");
        boolean installed = (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight"));
        var cabinet = BuiltInRegistries.BLOCK.getOptional(cabinetId);
        var knife = BuiltInRegistries.ITEM.getOptional(knifeId);
        helper.assertTrue(cabinet.isPresent() == installed && knife.isPresent() == installed,
                "Farmer's Delight entries must follow the installed mod");
        for (var itemId : java.util.List.of(cabinetId, knifeId)) {
            var recipeId = itemId.withPath("compat/farmersdelight/" + itemId.getPath());
            helper.assertTrue(level.getServer().getRecipeManager().byKey(recipeId).isPresent() == installed,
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
            var stack = new ItemStack(knife.orElseThrow());
            var knives = TagKey.create(Registries.ITEM, ResourceLocation.tryParse("c:tools/knife"));
            helper.assertTrue(stack.is(knives) && stack.isDamageableItem(), "The knife must support durability and cutting recipes");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void vanillaBackportSpearsAreOptional(GameTestHelper helper) {
        var level = helper.getLevel();
        var id = ResourceLocation.tryParse("betterend:thallasium_spear");
        boolean installed = ModList.get().isLoaded("vanillabackport");
        var spear = BuiltInRegistries.ITEM.getOptional(id);
        var recipeId = ResourceLocation.tryParse("betterend:compat/vanillabackport/thallasium_spear");
        var recipe = level.getRecipeManager().byKey(recipeId);
        helper.assertTrue(spear.isPresent() == installed, "Spear must be registered only with Vanilla Backport");
        helper.assertTrue(recipe.isPresent() == installed, "Spear recipe must load only with Vanilla Backport");
        if (installed) {
            var stack = new ItemStack(spear.orElseThrow());
            var spearTag = TagKey.create(Registries.ITEM, ResourceLocation.tryParse("minecraft:spears"));
            helper.assertTrue(stack.is(spearTag) && stack.getItem() instanceof TieredItem,
                    "The new item must be a tiered spear");
            var stockSpear = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse("minecraft:iron_spear"));
            helper.assertTrue(stockSpear.isPresent() && stack.getUseAnimation() == new ItemStack(stockSpear.orElseThrow()).getUseAnimation(),
                    "The new item must use the same charging animation as Vanilla Backport's iron spear");
            var result = recipe.orElseThrow().value().getResultItem(level.registryAccess());
            helper.assertTrue(result.is(stack.getItem()), "The recipe must produce the new spear");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void woodenLaddersIntegrateWithWoodworksAndQuark(GameTestHelper helper) {
        var level = helper.getLevel();
        var ladderId = ResourceLocation.tryParse("betterend:dragon_tree_ladder");
        var ladder = BuiltInRegistries.ITEM.get(ladderId);
        var quarkLadders = ResourceLocation.tryParse("quark:ladders");
        helper.assertTrue(new ItemStack(ladder).is(TagKey.create(Registries.ITEM, quarkLadders)),
                "Quark's item tag must include the wooden ladder");
        helper.assertTrue(BuiltInRegistries.BLOCK.get(ladderId).defaultBlockState().is(TagKey.create(Registries.BLOCK, quarkLadders)),
                "Quark's block tag must include the wooden ladder");

        var recipeId = ResourceLocation.tryParse("betterend:compat/woodworks/dragon_tree_ladder");
        var recipe = level.getRecipeManager().byKey(recipeId);
        var shouldBeLoaded = ModList.get().isLoaded("woodworks") && Configs.MAIN_CONFIG.woodenUtilityBlocks();
        helper.assertTrue(recipe.isPresent() == shouldBeLoaded, "Wrong presence of the optional Woodworks recipe");
        if (shouldBeLoaded) {
            var sawmillRecipe = recipe.orElseThrow().value();
            var serializer = BuiltInRegistries.RECIPE_SERIALIZER.getKey(sawmillRecipe.getSerializer());
            helper.assertTrue(ResourceLocation.tryParse("woodworks:sawmill").equals(serializer),
                    "The ladder recipe must use the Woodworks sawmill");
            var planks = BuiltInRegistries.ITEM.get(ResourceLocation.tryParse("betterend:dragon_tree_planks"));
            helper.assertTrue(sawmillRecipe.getIngredients().size() == 1
                            && sawmillRecipe.getIngredients().get(0).test(new ItemStack(planks)),
                    "The sawmill must accept planks of the matching wood");
            helper.assertTrue(sawmillRecipe.getResultItem(level.registryAccess()).is(ladder),
                    "The sawmill must produce the wooden ladder");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void novemberStructuresAndWorldgenTuningAreLoaded(GameTestHelper helper) {
        var structures = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        var structureSets = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        for (String path : List.of(
                "crashed_ship", "blossoming_spires_house", "blossoming_spires_ruins",
                "chorus_forest_fallen_tree", "chorus_forest_ruins", "chorus_forest_stump",
                "foggy_mushroomland_tree_house", "lantern_woods_cabin",
                "shadow_forest_small_mansion", "umbrella_jungle_house_1"
        )) {
            ResourceLocation id = id(path);
            helper.assertTrue(structures.containsKey(id), "Missing runtime structure betterend:" + path);
            helper.assertTrue(structureSets.containsKey(id), "Missing runtime structure set betterend:" + path);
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

    @GameTest(template = TEMPLATE)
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

    @GameTest(template = TEMPLATE)
    public static void latePedestalHasBlockEntity(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block("smaragdant_crystal_pedestal"));
        helper.assertTrue(
                helper.getLevel().getBlockEntity(helper.absolutePos(pos)) != null,
                "Smaragdant Crystal Pedestal did not create its block entity"
        );
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void loneEternalPedestalDoesNotCreateBrokenRitual(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, EndBlocks.ETERNAL_PEDESTAL);

        EternalRitual ritual = new EternalRitual(helper.getLevel(), helper.absolutePos(pos));
        helper.assertTrue(ritual.getCenter() == null, "A lone pedestal unexpectedly found a ritual center");
        ritual.checkStructure(helper.makeMockPlayer(net.minecraft.world.level.GameType.CREATIVE));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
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

    @GameTest(template = TEMPLATE)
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

    @GameTest(template = TEMPLATE)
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

    @GameTest(template = TEMPLATE)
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

    @GameTest(template = TEMPLATE)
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

    @GameTest(template = TEMPLATE)
    public static void furnaceRecipesAreLoaded(GameTestHelper helper) {
        for (String id : new String[]{
                "end_fish_smelting",
                "end_berry_smelting",
                "chorus_mushroom_smelting",
                "bolux_mushroom_smelting"
        }) {
            helper.assertTrue(
                    helper.getLevel().getRecipeManager().byKey(BetterEndGameTests.id(id)).isPresent(),
                    "Missing furnace recipe betterend:" + id
            );
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void lacugroveSaplingSurvivesOnEndstoneDust(GameTestHelper helper) {
        assertSurvivesOn(helper, "lacugrove_sapling", "endstone_dust", new BlockPos(1, 2, 1));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void mengerSpongeHasRealBlockProperties(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockState state = EndBlocks.MENGER_SPONGE.defaultBlockState();
        helper.setBlock(pos, state);
        helper.assertTrue(
                state.getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) > 0.0F,
                "Menger Sponge still breaks instantly"
        );
        helper.assertTrue(
                state.getSoundType() == Blocks.SPONGE.defaultBlockState().getSoundType(),
                "Menger Sponge does not use sponge sounds"
        );
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void compatibilityTagsContainAllBiomesAndFurnaces(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        EndBiomesProvider.BIOMES.forEach((key, info) -> {
            var biome = biomes.getHolderOrThrow(key.key);
            if (info.tag().equals(EndTags.IS_END_CAVE)) {
                helper.assertTrue(biome.is(EndTags.IS_END_CAVE),
                        "BetterEnd cave biome is missing from betterend:is_end_cave: " + key.key);
                helper.assertFalse(biome.is(BiomeTags.IS_END),
                        "BetterEnd cave biome leaked into the surface minecraft:is_end tag: " + key.key);
            } else {
                helper.assertTrue(biome.is(BiomeTags.IS_END),
                        "BetterEnd surface biome is missing from minecraft:is_end: " + key.key);
            }
        });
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

    @GameTest(template = TEMPLATE)
    public static void woodenChestsCraftDropAndExposeAutomation(GameTestHelper helper) {
        Block planks = block("pythadendron_planks");
        Block chest = block("pythadendron_chest");
        List<ItemStack> ingredients = java.util.stream.IntStream.range(0, 9)
                .mapToObj(index -> index == 4 ? ItemStack.EMPTY : new ItemStack(planks))
                .toList();
        CraftingInput input = CraftingInput.of(3, 3, ingredients);
        var level = helper.getLevel();
        var recipes = level.getRecipeManager();
        var woodenRecipe = recipes.getRecipeFor(RecipeType.CRAFTING, input, level);
        helper.assertTrue(woodenRecipe.isPresent(), "No recipe matched Pythadendron planks");
        ItemStack result = woodenRecipe.orElseThrow().value().assemble(input, level.registryAccess());
        helper.assertTrue(result.is(chest.asItem()), "Pythadendron planks crafted the wrong chest: " + result);

        var oakInput = CraftingInput.of(3, 3, ingredients.stream()
                .map(stack -> stack.isEmpty() ? ItemStack.EMPTY : new ItemStack(Blocks.OAK_PLANKS))
                .toList());
        var oakRecipe = recipes.getRecipeFor(RecipeType.CRAFTING, oakInput, level);
        helper.assertTrue(oakRecipe.isPresent(), "No recipe matched oak planks");
        var oakChest = oakRecipe.orElseThrow().value().assemble(oakInput, level.registryAccess());
        var woodworksChest = recipes.byKey(ResourceLocation.tryParse("woodworks:oak_chest"));
        var quarkChest = recipes.byKey(ResourceLocation.tryParse("quark:building/crafting/chests/oak_chest"));
        var expectedOakChests = java.util.stream.Stream.of(woodworksChest, quarkChest)
                .flatMap(java.util.Optional::stream)
                .map(recipe -> recipe.value().getResultItem(level.registryAccess()).getItem())
                .toList();
        helper.assertTrue(expectedOakChests.isEmpty() ? oakChest.is(Items.CHEST) : expectedOakChests.contains(oakChest.getItem()),
                "Oak chest crafting must keep the active vanilla or compatibility recipe: " + oakChest);

        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, chest);
        var absolutePos = helper.absolutePos(pos);
        BlockState state = helper.getLevel().getBlockState(absolutePos);
        var blockEntity = helper.getLevel().getBlockEntity(absolutePos);
        var handler = Capabilities.ItemHandler.BLOCK.getCapability(
                helper.getLevel(), absolutePos, state, blockEntity, Direction.UP);
        helper.assertTrue(handler != null && handler.getSlots() == 27,
                "BetterEnd chest exposes no 27-slot NeoForge item handler");

        List<ItemStack> drops = Block.getDrops(state, helper.getLevel(), absolutePos, blockEntity);
        helper.assertTrue(drops.size() == 1
                        && ItemStack.isSameItemSameComponents(drops.get(0), new ItemStack(chest)),
                "An empty placed chest no longer stacks with a fresh chest: " + drops);
        helper.succeed();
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
        Block block = BuiltInRegistries.BLOCK.get(id(path));
        if (block == Blocks.AIR) {
            throw new IllegalStateException("Missing BetterEnd block: " + path);
        }
        return block;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("betterend", path);
    }

    @GameTest(template = TEMPLATE)
    public static void woodenContentConfigurationAppliesToLoadedRecipes(GameTestHelper helper) {
        var config = Configs.MAIN_CONFIG;
        var recipes = helper.getLevel().getServer().getRecipeManager();
        var checks = java.util.Map.of(
                "dragon_tree_chair", config.woodenFurniture(),
                "dragon_tree_chest", config.woodenUtilityBlocks(),
                "dragon_tree_planks", true
        );
        checks.forEach((name, enabled) -> {
            var id = ResourceLocation.tryParse("betterend:" + name);
            var item = BuiltInRegistries.ITEM.getOptional(id).orElseThrow();
            helper.assertTrue(item instanceof BlockItem, "Saved block item was unregistered: " + id);
            helper.assertTrue(WoodenContent.visibleInCreative(item) == enabled, "Wrong creative visibility: " + id);
            helper.assertTrue(recipes.byKey(id).isPresent() == enabled,
                    "Wrong availability in the live recipe manager: " + id);
        });
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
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

    @GameTest(template = TEMPLATE)
    public static void endFishKeepsAppearanceWhenCaughtAndReleased(GameTestHelper helper) {
        var level = helper.getLevel();
        var type = EndEntities.END_FISH.type();
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.WATER);
        var fish = helper.spawn(type, pos);
        var appearance = new CompoundTag();
        appearance.putInt("Variant", 6);
        appearance.putInt("Scale", 12);
        fish.readAdditionalSaveData(appearance);
        fish.setPos(Vec3.atCenterOf(helper.absolutePos(pos)));
        helper.assertTrue(fish.getVariant() == 6 && fish.getScale() == 1.125F, "Invalid End Fish test fixture");

        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setGameMode(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
            helper.assertTrue(fish.interact(player, InteractionHand.MAIN_HAND).consumesAction(),
                    "The water bucket did not catch the End Fish");
            var filledBucket = player.getMainHandItem();
            helper.assertTrue(filledBucket.is(EndItems.BUCKET_END_FISH) && fish.isRemoved(),
                    "Catching must replace the bucket and remove the fish from the world");

            var releasePos = helper.absolutePos(pos);
            var bucket = (MobBucketItem) filledBucket.getItem();
            bucket.checkExtraContent(player, level, filledBucket, releasePos);
            var released = level.getEntities(type, new AABB(releasePos).inflate(1), entity -> !entity.isRemoved());
            helper.assertTrue(released.size() == 1, "The bucket must release exactly one End Fish");
            var releasedFish = released.getFirst();
            helper.assertTrue(releasedFish.fromBucket() && releasedFish.getVariant() == 6
                            && releasedFish.getScale() == 1.125F,
                    "The released End Fish must retain its original variant and scale");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 120)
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

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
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

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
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

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void endSlimeChildrenKeepTheParentVariant(GameTestHelper helper) {
        var type = org.betterx.betterend.registry.EndEntities.END_SLIME.type();
        var spawn = new BlockPos(1, 1, 1);
        var parent = helper.spawn(type, spawn);
        parent.setNoAi(true);
        parent.setSlimeType(3);
        parent.setSize(4, true);
        parent.hurt(helper.getLevel().damageSources().genericKill(), 1000);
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

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void theBeyondEndKeepsItsGeneratorAndPicksBetterEndBiomes(GameTestHelper helper) {
        if (!ModList.get().isLoaded("the_beyond")) {
            helper.succeed();
            return;
        }
        var end = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.END);
        helper.assertTrue(end != null, "Missing End dimension");
        var source = end.getChunkSource().getGenerator().getBiomeSource();
        helper.assertTrue(source.getClass().getName().equals("com.thebeyond.common.worldgen.BeyondEndBiomeSource"),
                "Activate The Beyond's terrain pack for this test; the End must retain its biome source");
        dimensionUsesMultipleModBiomes(helper);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void dimensionUsesMultipleModBiomes(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.END);
        helper.assertTrue(level != null, "Missing End dimension");
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var sampler = level.getChunkSource().randomState().sampler();
        var observed = new java.util.TreeSet<net.minecraft.resources.ResourceLocation>();
        for (int quartX = -512; quartX <= 512; quartX += 32) {
            for (int quartZ = -512; quartZ <= 512; quartZ += 32) {
                source.getNoiseBiome(quartX, 24, quartZ, sampler).unwrapKey().map(net.minecraft.resources.ResourceKey::location)
                        .filter(id -> id.getNamespace().equals("betterend")).ifPresent(observed::add);
            }
        }
        helper.assertTrue(observed.size() >= 3, "Expected distinct BetterEnd biomes from the active generator, got " + observed);
        org.slf4j.LoggerFactory.getLogger(BetterEndGameTests.class).info("Active End biome resolver selected {} mod biomes", observed.size());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void packagedRecipesAndLootTablesLoad(GameTestHelper helper) {
        if (org.betterx.bclib.BCLib.isDevEnvironment()) {
            helper.assertTrue(BuiltInRegistries.ITEM.get(id("debug/village_loot")) instanceof org.betterx.bclib.items.DebugDataItem,
                    "Debug loot item must be registered before the item registry freezes");
        }
        var server = helper.getLevel().getServer();
        var recipes = net.minecraft.resources.FileToIdConverter.json("recipe");
        var recipeIds = recipes.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betterend"))
                .map(recipes::fileToId)
                .filter(id -> (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight")) || !id.getPath().startsWith("compat/farmersdelight/"))
                .filter(id -> ModList.get().isLoaded("vanillabackport") || !id.getPath().startsWith("compat/vanillabackport/"))
                .filter(WoodenContent::generatedRecipeEnabled)
                .filter(id -> ModList.get().isLoaded("woodworks") || !id.getPath().startsWith("compat/woodworks/"))
                .sorted()
                .toList();
        var lootTables = net.minecraft.resources.FileToIdConverter.json("loot_table");
        var lootIds = lootTables.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betterend"))
                .map(lootTables::fileToId)
                .filter(id -> (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight")) || !id.getPath().endsWith("_cabinet"))
                .sorted()
                .toList();
        if (recipeIds.isEmpty() || lootIds.isEmpty()) {
            throw new AssertionError("Expected the mod's recipes and loot tables in the active data packs");
        }
        var loadedLoot = server.reloadableRegistries().lookup().lookupOrThrow(net.minecraft.core.registries.Registries.LOOT_TABLE);
        var missingRecipes = recipeIds.stream().filter(id -> server.getRecipeManager().byKey(id).isEmpty()).toList();
        var missingLoot = lootIds.stream().filter(id -> loadedLoot.get(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, id)).isEmpty()).toList();
        if (!missingRecipes.isEmpty() || !missingLoot.isEmpty()) {
            throw new AssertionError("Packaged data failed to load. Recipes: " + missingRecipes + ", loot tables: " + missingLoot);
        }
        org.slf4j.LoggerFactory.getLogger(BetterEndGameTests.class).info("Loaded all {} mod recipes and {} loot tables", recipeIds.size(), lootIds.size());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void dragonTreeFoliageCompostsInBothComposterTypes(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(1, 2, 1));
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var endComposter = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.tryParse("betterend:dragon_tree_composter"))
                .orElseThrow();
        for (var composter : new Block[]{Blocks.COMPOSTER, endComposter}) {
            for (var foliage : new Block[]{EndBlocks.DRAGON_TREE_SAPLING, EndBlocks.DRAGON_TREE_LEAVES}) {
                level.setBlockAndUpdate(pos, composter.defaultBlockState());
                var stack = new ItemStack(foliage);
                var state = ComposterBlock.insertItem(player, level.getBlockState(pos), level, stack, pos);
                helper.assertTrue(state.getValue(ComposterBlock.LEVEL) == 1 && stack.isEmpty(),
                        foliage + " must compost in " + composter);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void iceStarfieldDoesNotAccumulateSnowDuringRain(GameTestHelper helper) {
        var end = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.END);
        helper.assertTrue(end != null, "The test server must have an End dimension");
        var pos = new BlockPos(56, 200, 56);
        var chunk = end.getChunkAt(pos);
        var iceStarfield = end.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(org.betterx.betterend.registry.EndBiomes.ICE_STARFIELD.key);
        var sampler = end.getChunkSource().randomState().sampler();
        chunk.fillBiomesFromNoise((x, y, z, noise) -> iceStarfield, sampler);
        end.setBlockAndUpdate(pos.below(), Blocks.END_STONE.defaultBlockState());
        helper.assertTrue(end.getBiome(pos).is(iceStarfield.unwrapKey().orElseThrow()),
                "The precipitation column must be in Ice Starfield");
        float previousRain = end.getRainLevel(1.0F);
        try {
            end.setRainLevel(1.0F);
            end.tickPrecipitation(pos);
            helper.assertTrue(end.getBlockState(pos).isAir(), "A dry End biome must not accumulate snow");
        } finally {
            end.setRainLevel(previousRain);
            end.removeBlock(pos, false);
            end.removeBlock(pos.below(), false);
            chunk.fillBiomesFromNoise(end.getChunkSource().getGenerator().getBiomeSource(), sampler);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void groundedShipRejectsAnEmptyGenerationColumn(GameTestHelper helper) {
        var level = helper.getLevel();
        var registries = level.registryAccess();
        var ship = (JigsawStructure) registries.registryOrThrow(Registries.STRUCTURE)
                .getOptional(ResourceLocation.tryParse("betterend:crashed_ship")).orElseThrow();
        var biome = level.getBiome(helper.absolutePos(BlockPos.ZERO));
        var settings = new FlatLevelGeneratorSettings(Optional.empty(), biome, List.of());
        var random = level.getChunkSource().randomState();
        var chunk = new ChunkPos(20, 20);
        for (boolean hasGround : new boolean[]{false, true}) {
            if (hasGround) {
                settings.getLayersInfo().add(new FlatLayerInfo(80, Blocks.END_STONE));
                settings.updateLayers();
            }
            var generator = new FlatLevelSource(settings);
            var context = new Structure.GenerationContext(registries, generator, generator.getBiomeSource(),
                    random, level.getStructureManager(), 42L, chunk, level, ignored -> true);
            helper.assertTrue(ship.findGenerationPoint(context).isPresent() == hasGround,
                    "Crashed Ships require an actual surface at the projected starting piece");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void biomeConfigKeepsDisabledBiomes(GameTestHelper helper) {
        try {
            org.betterx.betterend.config.BiomeConfigMigrationTest.run();
        } catch (java.io.IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
        helper.succeed();
    }
}
