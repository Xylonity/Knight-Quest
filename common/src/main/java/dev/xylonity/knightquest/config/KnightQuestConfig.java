package dev.xylonity.knightquest.config;

import dev.xylonity.knightlib.api.config.AutoConfig;
import dev.xylonity.knightlib.api.config.ConfigEntry;

@AutoConfig(
        file = "knightquest",
        title = "Knight Quest Common Config",
        description = "Core config of the Knight Quest mod",
        accentColor = 0xFFE0562B
)
public final class KnightQuestConfig {

    @ConfigEntry(
            category = "General",
            comment = "Required armor pieces to apply a full-set bonus effect",
            note = "If set to 1, you can equip 4 armor pieces of different sets and receive the passive effect of each set",
            min = 1, max = 4
    )
    public static int REQUIRED_ARMOR_PIECES = 4;

    @ConfigEntry(
            category = "Weapons",
            comment = "Cooldown of the Cleaver weapon when using its active ability",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 20000
    )
    public static int COOLDOWN_CLEAVER = 1800;

    @ConfigEntry(
            category = "Weapons",
            comment = "Cooldown of the Khopesh weapon when using its active ability",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 20000
    )
    public static int COOLDOWN_KHOPESH = 500;

    @ConfigEntry(
            category = "Weapons",
            comment = "Cooldown of the Kukri weapon when using its active ability",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 20000
    )
    public static int COOLDOWN_KUKRI = 300;

    @ConfigEntry(
            category = "Weapons",
            comment = "Cooldown of the Nail weapon when using its active ability",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 20000
    )
    public static int COOLDOWN_NAIL = 100;

    @ConfigEntry(
            category = "Weapons",
            comment = "Cooldown of the Paladin weapon when using its active ability",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 20000
    )
    public static int COOLDOWN_PALADIN = 500;

    @ConfigEntry(
            category = "Weapons",
            comment = "Cooldown of the Uchigatana weapon when using its active ability",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 20000
    )
    public static int COOLDOWN_UCHIGATANA = 400;

    @ConfigEntry(
            category = "Weapons",
            comment = "Duration of the speed boost from the Kukri's active ability",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 6000
    )
    public static int SPEED_TICKS_KUKRI = 120;

    @ConfigEntry(
            category = "Weapons",
            comment = "Number of freeze ticks applied by the Kukri per hit",
            min = 0, max = 10000
    )
    public static int FREEZE_TICKS_KUKRI = 125;

    @ConfigEntry(
            category = "Weapons",
            comment = "Duration of invulnerability from the Paladin's active ability",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 600
    )
    public static int INV_TICKS_PALADIN = 100;

    @ConfigEntry(
            category = "Weapons",
            comment = "Dash power of the nail (this should stay low unless you wanna go to the moon)",
            min = 0, max = 50
    )
    public static double DASH_POWER_NAIL = 1.5;

    @ConfigEntry(
            category = "Weapons",
            comment = "Extra damage dealt by the Uchigatana when using its active ability",
            note = "0 means no extra damage and 1 means +100% damage (200% in total)",
            min = 0, max = 4
    )
    public static double EXTRA_DAMAGE_UCHIGATANA = 0.6;

    @ConfigEntry(
            category = "Weapons",
            comment = "Extra damage dealt by the Uchigatana through its passive ability",
            note = "0 means no extra damage and 1 means +100% damage (200% in total)",
            min = 0, max = 4
    )
    public static double EXTRA_DAMAGE_PASSIVE_UCHIGATANA = 0.2;

    @ConfigEntry(
            category = "Weapons",
            comment = "Maximum health the opponent can have for the Uchigatana's passive ability to take effect",
            note = "Fraction of the opponent's max health (0.5 = 50%)",
            min = 0, max = 1,
            slider = true
    )
    public static double ENEMY_HEALTH_PASSIVE_UCHIGATANA = 0.5;

    @ConfigEntry(
            category = "Weapons",
            comment = "Duration of the Khopesh's active ability (reflection)",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 1000
    )
    public static int REFLECTION_TIME_KHOPESH = 160;

    @ConfigEntry(
            category = "Weapons",
            comment = "Chance to burn the opponent with the Khopesh's passive ability",
            min = 0, max = 1,
            slider = true
    )
    public static double CHANCE_BURN_KHOPESH = 0.15;

    @ConfigEntry(
            category = "Weapons",
            comment = "Interval (in ticks) at which the Paladin's passive ability regenerates health",
            min = 0, max = 400
    )
    public static int REGEN_TICKS_PALADIN = 30;

    @ConfigEntry(
            category = "Weapons",
            comment = "Maximum percentage of health that the Paladin's passive ability can regenerate",
            note = "Fraction of the wielder's max health (0.5 = 50%)",
            min = 0, max = 1,
            slider = true
    )
    public static double REGEN_MAX_PALADIN = 0.5;

    @ConfigEntry(
            category = "Weapons",
            comment = "Amount of health restored by the Paladin's passive ability",
            min = 0, max = 100
    )
    public static int REGEN_HP_PALADIN = 1;

    @ConfigEntry(
            category = "Weapons",
            comment = "Duration of the Cleaver's active ability",
            note = "Measured in ticks (20 ticks = 1 second)",
            min = 0, max = 4000
    )
    public static int TICKS_CLEAVER = 600;

    @ConfigEntry(
            category = "Weapons",
            comment = "Extra damage dealt by the Cleaver through its passive ability",
            note = "0 means no extra damage and 1 means +100% damage (200% in total)",
            min = 0, max = 4
    )
    public static double EXTRA_DAMAGE_PASSIVE_CLEAVER = 0.2;

    @ConfigEntry(
            category = "Weapons",
            comment = "Minimum health the opponent must have for the Cleaver's passive ability to take effect",
            note = "Fraction of the opponent's max health (0.5 = 50%)",
            min = 0, max = 1,
            slider = true
    )
    public static double ENEMY_HEALTH_PASSIVE_CLEAVER = 0.5;

    @ConfigEntry(
            category = "Eld Knight",
            comment = "Should do the poison passive attack"
    )
    public static boolean POISON_ELDKNIGHT = true;

    @ConfigEntry(
            category = "Eld Knight",
            comment = "Number of Eld Bombs generated at half hp",
            min = 0, max = 6
    )
    public static int NUM_ELDBOMB_ELDKNIGHT = 3;

    @ConfigEntry(
            category = "Eld Knight",
            comment = "Quantity of healing each 4 seconds",
            min = 0, max = 20
    )
    public static double HEAL_ELDKNIGHT = 3.0;

    @ConfigEntry(
            category = "Eld Knight",
            comment = "Max health for Eld Knight",
            min = 1, max = 500
    )
    public static double ELDKNIGHT_MAX_HEALTH = 90.0;

    @ConfigEntry(
            category = "Ratman",
            comment = "Max health for Ratman",
            min = 1, max = 500
    )
    public static double RATMAN_MAX_HEALTH = 22.0;

    @ConfigEntry(
            category = "Bad Patch",
            comment = "Max health for Bad Patch",
            min = 1, max = 500
    )
    public static double BADPATCH_MAX_HEALTH = 7.0;

    @ConfigEntry(
            category = "Eld Bomb",
            comment = "Max health for Eld Bomb",
            min = 1, max = 500
    )
    public static double ELDBOMB_MAX_HEALTH = 7.0;

    @ConfigEntry(
            category = "Fallen Knight",
            comment = "Max health for Fallen Knight",
            min = 1, max = 500
    )
    public static double FALLENKNIGHT_MAX_HEALTH = 35.0;

    @ConfigEntry(
            category = "Ghosty",
            comment = "Ghosty invulnerability radius",
            min = 0, max = 25
    )
    public static double INVULNERABILITY_RADIUS_GHOSTY = 7.0;

    @ConfigEntry(
            category = "Lizzy",
            comment = "Max health for Lizzy",
            min = 1, max = 500
    )
    public static double LIZZY_MAX_HEALTH = 10.0;

    @ConfigEntry(
            category = "Gremlin",
            comment = "Can take gold from a player"
    )
    public static boolean CAN_TAKE_GOLD_GREMLIN = true;

    @ConfigEntry(
            category = "Gremlin",
            comment = "Second phase movement speed multipler",
            min = 1, max = 10
    )
    public static double MULTIPLIER_GREMLIN_MOVEMENT_SPEED = 1.1;

    @ConfigEntry(
            category = "Gremlin",
            comment = "Second phase attack speed multipler",
            min = 1, max = 10
    )
    public static double MULTIPLIER_GREMLIN_ATTACK_SPEED = 1.15;

    @ConfigEntry(
            category = "Gremlin",
            comment = "Second phase attack damage multipler",
            min = 1, max = 10
    )
    public static double MULTIPLIER_GREMLIN_ATTACK_DAMAGE = 1.2;

    @ConfigEntry(
            category = "Gremlin",
            comment = "Max health for Gremlin",
            min = 1, max = 500
    )
    public static double GREMLIN_MAX_HEALTH = 35.0;

    @ConfigEntry(
            category = "Swampman",
            comment = "Amount of healing per second on second phase",
            min = 0, max = 20
    )
    public static double PHASE_2_HEALING_SWAMPMAN = 0.0;

    @ConfigEntry(
            category = "Swampman",
            comment = "Can change phase"
    )
    public static boolean CAN_CHANGE_PHASE_SWAMPMAN = true;

    @ConfigEntry(
            category = "Swampman",
            comment = "Should axe throwables apply poison effect"
    )
    public static boolean POISON_PHASE_2_SWAMPMAN = false;

    @ConfigEntry(
            category = "Swampman",
            comment = "Max health for Swampman",
            min = 1, max = 500
    )
    public static double SWAMPMAN_MAX_HEALTH = 50.0;

    @ConfigEntry(
            category = "Netherman",
            comment = "How much health should the Netherman spawn with?",
            min = 100, max = 10000
    )
    public static double NETHERMAN_HEALTH = 450.0;

    @ConfigEntry(
            category = "Netherman",
            comment = "Amount of damage dealt per normal hit",
            min = 6, max = 50
    )
    public static double NETHERMAN_DAMAGE = 16.0;

    @ConfigEntry(
            category = "Netherman",
            comment = "Should the Netherman teleport when hit?"
    )
    public static boolean TELEPORT_ON_HIT = true;

    @ConfigEntry(
            category = "Netherman",
            comment = "Minimum time for fire attack (seconds)",
            note = "The attack lasts a random time between the minimum and the maximum",
            min = 0, max = 30
    )
    public static int FIRE_ATTACK_MIN_TIME = 3;

    @ConfigEntry(
            category = "Netherman",
            comment = "Maximum time for fire attack (seconds)",
            note = "The attack lasts a random time between the minimum and the maximum",
            min = 0, max = 60
    )
    public static int FIRE_ATTACK_MAX_TIME = 7;

    @ConfigEntry(
            category = "Netherman",
            comment = "Maximum number of Netherman clones that can spawn per attack",
            min = 0, max = 10
    )
    public static int MAX_NETHERMAN_CLONES = 4;

    @ConfigEntry(
            category = "Netherman",
            comment = "Freeze ticks applied by ice attack",
            min = 0, max = 2000
    )
    public static int ICE_ATTACK_FREEZE_TICKS = 300;

    @ConfigEntry(
            category = "Netherman",
            comment = "Minimum time for darkness attack (seconds)",
            note = "The attack lasts a random time between the minimum and the maximum",
            min = 0, max = 30
    )
    public static int DARKNESS_ATTACK_MIN_TIME = 3;

    @ConfigEntry(
            category = "Netherman",
            comment = "Maximum time for darkness attack (seconds)",
            note = "The attack lasts a random time between the minimum and the maximum",
            min = 0, max = 60
    )
    public static int DARKNESS_ATTACK_MAX_TIME = 7;

    @ConfigEntry(
            category = "Netherman",
            comment = "Ticks of freeze applied by Netherman clone explosions",
            min = 0, max = 2000
    )
    public static int CLONE_EXPLOSION_FREEZE_TICKS = 200;

    @ConfigEntry(
            category = "Netherman",
            comment = "Explosion radius of Netherman projectiles",
            min = 0, max = 10
    )
    public static double NETHERMAN_PROJECTILE_EXPLOSION_RADIUS = 3.0;

    @ConfigEntry(
            category = "Netherman",
            comment = "Should it restore blocks converted to lava back to their original state after dying?"
    )
    public static boolean RESTORE_BLOCKS_POST_DEATH = true;

    @ConfigEntry(
            category = "Netherman",
            comment = "Amount of experience dropped upon death",
            min = 0, max = 3000
    )
    public static int EXPERIENCE_DROP_AMOUNT = 500;

    @ConfigEntry(
            category = "Drop Chances",
            comment = "Drop chance for ratman eye",
            min = 0, max = 1,
            slider = true
    )
    public static double DROP_CHANCE_RATMAN_EYE = 0.4;

    @ConfigEntry(
            category = "Drop Chances",
            comment = "Drop chance for lizzy scale",
            min = 0, max = 1,
            slider = true
    )
    public static double DROP_CHANCE_LIZZY_SCALE = 0.3;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Should Bamboo Set push players?"
    )
    public static boolean ENABLE_BAMBOOSET_PUSH_PLAYERS = false;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Teleport chance for Enderman Set",
            min = 0.1, max = 1,
            slider = true
    )
    public static double CHANCE_ENDERMANSET = 0.4;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Teleport radius for Enderman Set",
            min = 5, max = 30
    )
    public static int TELEPORT_RADIUS_ENDERMANSET = 10;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Chance for Forze Set to deflect",
            min = 0.1, max = 1,
            slider = true
    )
    public static double FORZESET_DEFLECT_CHANCE = 0.3;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Damage multiplier for Forze Set deflection",
            min = 0.1, max = 2
    )
    public static double FORZESET_DEFLECT_DAMAGE = 0.5;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Chance for Silver Set to burn",
            min = 0.1, max = 1,
            slider = true
    )
    public static double SILVERSET_BURN_CHANCE = 0.3;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Healing multiplier per hit for Hollow Set (healing won't be higher than victim's health)",
            min = 0.1, max = 2
    )
    public static double HOLLOWSET_HEALING_MULTIPLIER = 0.25;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Damage multiplier for Dragon Set",
            min = 1, max = 2
    )
    public static double DRAGONSET_DAMAGE_MULTIPLIER = 1.15;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Chance of applying Wither with Wither Set",
            min = 0.1, max = 1,
            slider = true
    )
    public static double WITHERSET_WITHER_CHANCE = 0.3;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Should Warlord Set effect apply to itself?"
    )
    public static boolean SHOULD_WARLORD_SET_EFFECT_APPLY_TO_ITSELF = false;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Effect radius for Warlord Set",
            min = 1, max = 40
    )
    public static int WARLORD_SET_EFFECT_RADIUS = 15;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Healing amount for Zombie Set",
            min = 1, max = 10
    )
    public static double ZOMBIESET_HEALING_AMOUNT = 1.0;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Time in ticks for Zombie Set healing interval",
            min = 1, max = 1000
    )
    public static int ZOMBIESET_HEALING_TICKS = 120;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Fall damage multiplier for Deepslate Set",
            min = 0, max = 1,
            slider = true
    )
    public static double DEEPSLATE_FALL_DAMAGE_MULTIPLIER = 0.2;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Chance to apply Darkness for Evoker Set",
            min = 0, max = 1,
            slider = true
    )
    public static double EVOKER_DARKNESS_CHANCE = 0.25;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Damage received multiplier for Squire Set",
            min = 0, max = 1,
            slider = true
    )
    public static double SQUIRE_DAMAGE_RECEIVED_MULTIPLIER = 0.85;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Chance to apply Fire for Blaze Set",
            min = 0, max = 1,
            slider = true
    )
    public static double BLAZE_FIRE_CHANCE = 0.4;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Minimum seconds on fire for Blaze Set",
            min = 1, max = 100
    )
    public static int BLAZE_FIRE_DURATION_MIN = 2;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Maximum seconds on fire for Blaze Set",
            min = 1, max = 200
    )
    public static int BLAZE_FIRE_DURATION_MAX = 8;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Explosion damage multiplier for Creeper Set",
            min = 0, max = 1,
            slider = true
    )
    public static double CREEPER_EXPLOSION_DAMAGE_MULTIPLIER = 0.1;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Maximum height to apply effect for Silverfish Set",
            min = 0, max = 100
    )
    public static int SILVERFISH_EFFECT_MAX_HEIGHT = 50;

    @ConfigEntry(
            category = "Armor Set Passives",
            comment = "Maximum light level to grant effect for Skulk Set",
            min = 0, max = 15
    )
    public static int SKULK_MAX_LIGHT_LEVEL = 4;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Deepslate Set Passive"
    )
    public static boolean DEEPSLATESET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Evoker Set Passive"
    )
    public static boolean EVOKERSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Squire Set Passive"
    )
    public static boolean SQUIRESET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Blaze Set Passive"
    )
    public static boolean BLAZESET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Dragon Set Passive"
    )
    public static boolean DRAGONSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Bamboo Set Green Passive"
    )
    public static boolean BAMBOOSET_GREEN = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Shinobi Set Passive"
    )
    public static boolean SHINOBI = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Bamboo Set Passive"
    )
    public static boolean BAMBOOSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Path Set Passive"
    )
    public static boolean PATHSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Bow Set Passive"
    )
    public static boolean BOWSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Bat Set Passive"
    )
    public static boolean BATSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Shield Set Passive"
    )
    public static boolean SHIELDSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Phantom Set Passive"
    )
    public static boolean PHANTOMSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Horn Set Passive"
    )
    public static boolean HORNSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Sea Set Passive"
    )
    public static boolean SEASET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Pirate Set Passive"
    )
    public static boolean PIRATESET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Spider Set Passive"
    )
    public static boolean SPIDERSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Nether Set Passive"
    )
    public static boolean NETHERSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Skulk Passive"
    )
    public static boolean SKULK = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Straw Hat Set Passive"
    )
    public static boolean STRAWHATSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Enderman Set Passive"
    )
    public static boolean ENDERMANSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Veteran Set Passive"
    )
    public static boolean VETERANSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Forze Set Passive"
    )
    public static boolean FORZESET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Creeper Set Passive"
    )
    public static boolean CREEPERSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Polar Passive"
    )
    public static boolean POLAR = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Silver Set Passive"
    )
    public static boolean SILVERSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Hollow Set Passive"
    )
    public static boolean HOLLOWSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Wither Set Passive"
    )
    public static boolean WITHERSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Apple Set Passive"
    )
    public static boolean APPLE_SET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Conquistador Set Passive"
    )
    public static boolean CONQUISTADORSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Witch Passive"
    )
    public static boolean WITCH = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Tengu Helmet Passive"
    )
    public static boolean TENGU_HELMET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Husk Set Passive"
    )
    public static boolean HUSKSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Bamboo Set Blue Passive"
    )
    public static boolean BAMBOOSET_BLUE = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Warlord Set Passive"
    )
    public static boolean WARLORDSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Zombie Set Passive"
    )
    public static boolean ZOMBIESET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Silverfish Set Passive"
    )
    public static boolean SILVERFISHSET = true;

    @ConfigEntry(
            category = "Armor Set Toggles",
            comment = "Enable Skeleton Set Passive"
    )
    public static boolean SKELETONSET = true;

    @ConfigEntry(
            category = "Weapon Toggles",
            comment = "Enable Cleaver weapon abilities"
    )
    public static boolean CLEAVER = true;

    @ConfigEntry(
            category = "Weapon Toggles",
            comment = "Enable Khopesh weapon abilities"
    )
    public static boolean KHOPESH = true;

    @ConfigEntry(
            category = "Weapon Toggles",
            comment = "Enable Kukri weapon abilities"
    )
    public static boolean KUKRI = true;

    @ConfigEntry(
            category = "Weapon Toggles",
            comment = "Enable Nail weapon abilities"
    )
    public static boolean NAIL = true;

    @ConfigEntry(
            category = "Weapon Toggles",
            comment = "Enable Paladin weapon abilities"
    )
    public static boolean PALADIN = true;

    @ConfigEntry(
            category = "Weapon Toggles",
            comment = "Enable Uchigatana weapon abilities"
    )
    public static boolean UCHIGATANA = true;

}
