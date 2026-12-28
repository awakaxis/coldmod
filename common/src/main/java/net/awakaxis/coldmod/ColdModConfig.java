package net.awakaxis.coldmod;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class ColdModConfig {
    public static final ColdModConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    public final ModConfigSpec.ConfigValue<Integer> WATER_COLD_TICKS;
    public final ModConfigSpec.ConfigValue<Integer> POWDER_SNOW_COLD_TICKS;
    public final ModConfigSpec.ConfigValue<Integer> TOASTY_FOOD_TICKS;
    public final ModConfigSpec.ConfigValue<Integer> WARM_MEAL_TICKS;
    public final ModConfigSpec.ConfigValue<Integer> OUTSIDE_LIGHT_LEVEL;
    public final ModConfigSpec.ConfigValue<Float> HEAT_SOURCE_FALLOFF;

    // heat providers
    public final ModConfigSpec.ConfigValue<Integer> VERY_COLD_HEAT;
    public final ModConfigSpec.ConfigValue<Integer> COLD_HEAT;
    public final ModConfigSpec.ConfigValue<Integer> WARM_HEAT;
    public final ModConfigSpec.ConfigValue<Integer> VERY_WARM_HEAT;
    public final ModConfigSpec.ConfigValue<Integer> HOT_HEAT;
    public final ModConfigSpec.ConfigValue<Integer> VERY_HOT_HEAT;

    // environment
    public final ModConfigSpec.ConfigValue<Integer> SUPER_COLD_HEAT;
    public final ModConfigSpec.ConfigValue<Integer> THUNDERING_HEAT;
    public final ModConfigSpec.ConfigValue<Integer> RAINING_HEAT;
    public final ModConfigSpec.ConfigValue<Integer> WARM_WATER_HEAT;
    public final ModConfigSpec.ConfigValue<Integer> PASSIVE_HEAT;

    // multipliers
    public final ModConfigSpec.ConfigValue<Float> SUPER_COLD_MULTIPLIER;
    public final ModConfigSpec.ConfigValue<Float> THUNDERING_MULTIPLIER;
    public final ModConfigSpec.ConfigValue<Float> RAINING_MULTIPLIER;

    private ColdModConfig(ModConfigSpec.Builder builder) {
        WATER_COLD_TICKS = builder.comment("For how many ticks after exiting water in snowy weather the player is \"super cold\" for.").define("water_cold_ticks", 40);
        POWDER_SNOW_COLD_TICKS = builder.comment("For how many ticks after exiting powder snow the player is \"super cold\" for.").define("powder_snow_cold_ticks", 10);
        TOASTY_FOOD_TICKS = builder.comment("For how many ticks after consuming a \"toasty food\" item the player's temperature will be set to \"toasty\" for.").define("toasty_food_ticks", 600);
        WARM_MEAL_TICKS = builder.comment("For how many ticks after consuming a \"warm food\" item the player will receive the \"warm meal\" effect for.").define("warm_meal_ticks", 8_400);
        OUTSIDE_LIGHT_LEVEL = builder.comment("The SKY light level at and above which will be considered \"uncovered outdoors\" for the purpose of applying environmental heat loss.").define("outside_light_level", 10);
        HEAT_SOURCE_FALLOFF = builder.comment("The coefficient determining how diminishing of returns multiple heat sources being applied to the player in the same tick have, in the form of (1 + i * falloff). Higher values falloff quicker.").define("heat_source_falloff", 0.65f);

        builder.push("heat providers");
        VERY_COLD_HEAT = builder.comment("How much temperature per tick \"very cold\" blocks add to the player's temperature.").define("very_cold_heat_value", -40);
        COLD_HEAT = builder.comment("How much temperature per tick \"cold\" blocks add to the player's temperature.").define("cold_heat_value", -20);
        WARM_HEAT = builder.comment("How much temperature per tick \"warm\" blocks add to the player's temperature.").define("warm_heat_value", 20);
        VERY_WARM_HEAT = builder.comment("How much temperature per tick \"very warm\" blocks add to the player's temperature.").define("very_warm_heat_value", 40);
        HOT_HEAT = builder.comment("How much temperature per tick \"hot\" blocks add to the player's temperature.").define("hot_heat_value", 50);
        VERY_HOT_HEAT = builder.comment("How much temperature per tick \"very hot\" blocks add to the player's temperature.").define("very_hot_heat_value", 65);
        builder.pop();

        builder.push("environment");
        SUPER_COLD_HEAT = builder.comment("How much temperature per tick to remove from the player's temperature while super cold.").define("super_cold_heat_value", 80);
        THUNDERING_HEAT = builder.comment("How much temperature per tick to remove from the player's temperature during a blizzard.").define("thundering_heat_value", 10);
        RAINING_HEAT = builder.comment("How much temperature per tick to remove from the player's temperature while snowing or while in water.").define("raining_heat_value", 5);
        WARM_WATER_HEAT = builder.comment("How much temperature per tick to add to the player's temperature while in warm water.").define("warm_water_heat_value", 7);
        PASSIVE_HEAT = builder.comment("How much temperature per tick to remove from the player's temperature always.").define("passive_heat_value", 2);


        builder.push("multipliers");
        SUPER_COLD_MULTIPLIER = builder.comment("Multiplier applied to \"heat bonus\" while super cold.").define("super_cold_multiplier", 0.18f);
        THUNDERING_MULTIPLIER = builder.comment("Multiplier applied to \"heat bonus\" during a blizzard.").define("thunder_multiplier", 0.5f);
        RAINING_MULTIPLIER = builder.comment("Multiplier applied to \"heat bonus\" while it's snowing.").define("raining_multiplier", 0.75f);
        builder.pop();
        builder.pop();
    }

    public static int getOrDefault(ModConfigSpec.ConfigValue<Integer> value) {
        return CONFIG_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    static {
        final Pair<ColdModConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(ColdModConfig::new);
        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();
    }
}
