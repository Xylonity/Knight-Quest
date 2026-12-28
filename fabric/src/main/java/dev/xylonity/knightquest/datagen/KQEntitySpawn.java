package dev.xylonity.knightquest.datagen;

import dev.xylonity.knightquest.KnightQuestCommon;
import dev.xylonity.knightquest.registry.KnightQuestEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

public class KQEntitySpawn {

    public static void register() {
        addSpawn("ratman", KnightQuestEntities.RATMAN.get(), MobCategory.MONSTER, 30, 1, 2);
        addSpawn("gremlin", KnightQuestEntities.GREMLIN.get(), MobCategory.MONSTER, 15, 1, 1);
        addSpawn("swampman", KnightQuestEntities.SWAMPMAN.get(), MobCategory.MONSTER, 15, 1, 1);
        addSpawn("eldbomb", KnightQuestEntities.ELDBOMB.get(), MobCategory.MONSTER, 25, 1, 2);
        addSpawn("eldknight", KnightQuestEntities.ELDKNIGHT.get(), MobCategory.MONSTER, 20, 1, 1);
        addSpawn("fallen_knight", KnightQuestEntities.FALLEN_KNIGHT.get(), MobCategory.MONSTER, 2, 1, 1);
        addSpawn("lizzy", KnightQuestEntities.LIZZY.get(), MobCategory.CREATURE, 5, 1, 2);
        addSpawn("ghosty", KnightQuestEntities.GHOSTY.get(), MobCategory.MONSTER, 18, 1, 1);
        addSpawn("bad_patch", KnightQuestEntities.BADPATCH.get(), MobCategory.MONSTER, 10, 1, 2);

        SpawnPlacements.register(KnightQuestEntities.RATMAN.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.GHOSTY.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.GREMLIN.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.SWAMPMAN.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.ELDBOMB.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.ELDKNIGHT.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.LIZZY.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkMobSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.BADPATCH.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.FALLEN_KNIGHT.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
    }

    private static void addSpawn(String name, EntityType<?> entity, MobCategory category, int weight, int minCount, int maxCount) {
        TagKey<Biome> biomes = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(KnightQuestCommon.MOD_ID, "spawns/" + name));
        BiomeModifications.addSpawn(BiomeSelectors.tag(biomes), category, entity, weight, minCount, maxCount);
    }

}
