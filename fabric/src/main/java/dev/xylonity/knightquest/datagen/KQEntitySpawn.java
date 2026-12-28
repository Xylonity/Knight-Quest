package dev.xylonity.knightquest.datagen;

import dev.xylonity.knightquest.KnightQuest;
import dev.xylonity.knightquest.common.entity.entities.LizzyEntity;
import dev.xylonity.knightquest.registry.KnightQuestEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

public class KQEntitySpawn {

    public static void init() {
        addSpawn("ratman", KnightQuestEntities.RATMAN, MobCategory.MONSTER, 40, 1, 2);
        addSpawn("gremlin", KnightQuestEntities.GREMLIN, MobCategory.MONSTER, 15, 1, 1);
        addSpawn("swampman", KnightQuestEntities.SWAMPMAN, MobCategory.MONSTER, 15, 1, 1);
        addSpawn("eldbomb", KnightQuestEntities.ELDBOMB, MobCategory.MONSTER, 25, 1, 2);
        addSpawn("eldknight", KnightQuestEntities.ELDKNIGHT, MobCategory.MONSTER, 20, 1, 1);
        addSpawn("fallen_knight", KnightQuestEntities.FALLEN_KNIGHT, MobCategory.MONSTER, 2, 1, 1);
        addSpawn("lizzy", KnightQuestEntities.LIZZY, MobCategory.CREATURE, 5, 1, 2);
        addSpawn("ghosty", KnightQuestEntities.GHOSTY, MobCategory.MONSTER, 18, 1, 1);
        addSpawn("bad_patch", KnightQuestEntities.BADPATCH, MobCategory.MONSTER, 10, 1, 2);

        SpawnPlacements.register(KnightQuestEntities.RATMAN, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.GHOSTY, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.GREMLIN, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.SWAMPMAN, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.ELDBOMB, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.ELDKNIGHT, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.FALLEN_KNIGHT, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.LIZZY, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, LizzyEntity::checkMobSpawnRules);
        SpawnPlacements.register(KnightQuestEntities.BADPATCH, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
    }

    private static void addSpawn(String name, EntityType<?> entity, MobCategory category, int weight, int minCount, int maxCount) {
        TagKey<Biome> biomes = TagKey.create(Registries.BIOME, new ResourceLocation(KnightQuest.MOD_ID, "spawns/" + name));
        BiomeModifications.addSpawn(BiomeSelectors.tag(biomes), category, entity, weight, minCount, maxCount);
    }

}
