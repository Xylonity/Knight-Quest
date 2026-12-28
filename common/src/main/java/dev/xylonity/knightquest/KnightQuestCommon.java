package dev.xylonity.knightquest;

import dev.xylonity.knightlib.KnightLib;
import dev.xylonity.knightquest.platform.KnightQuestPlatform;
import dev.xylonity.knightquest.registry.KnightQuestCreativeModeTabs;
import dev.xylonity.knightquest.registry.KnightQuestItems;
import dev.xylonity.knightquest.registry.KnightQuestParticles;
import dev.xylonity.knightquest.registry.KnightQuestSounds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ServiceLoader;

public class KnightQuestCommon {

    public static final String MOD_ID = "knightquest";
    public static final Logger LOGGER = LoggerFactory.getLogger("Knight Quest");

    public static final KnightQuestPlatform COMMON_PLATFORM = ServiceLoader.load(KnightQuestPlatform.class).findFirst().orElseThrow();

    public static void init() {
        KnightQuestItems.init();
        KnightQuestCreativeModeTabs.init();
        KnightQuestSounds.init();
        KnightQuestParticles.init();

        KnightLib.initialize(
                KnightLib.Usage.COPPER_GRAILS,
                KnightLib.Usage.GREAT_CHALICE,
                KnightLib.Usage.GREEN_ESSENCES
        );
    }

    public static void retireLegacyConfig(Path configDir) {
        final Path file = configDir.resolve(MOD_ID + ".toml");

        try {
            if (Files.exists(file) && Files.readString(file).contains("Configuration\"]")) {
                Files.move(file, file.resolveSibling(MOD_ID + ".toml.old"), StandardCopyOption.REPLACE_EXISTING);
                LOGGER.warn("{}.toml used an old format and was renamed to {}.toml.old, a new one will be created with the default values", MOD_ID, MOD_ID);
            }

        }
        catch (IOException exception) {
            LOGGER.warn("Could not rename the old {}.toml: {}", MOD_ID, exception.getMessage());
        }

    }

}