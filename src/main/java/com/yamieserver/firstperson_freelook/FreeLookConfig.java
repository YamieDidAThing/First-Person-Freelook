package com.yamieserver.firstperson_freelook;

import net.neoforged.neoforge.common.ModConfigSpec;

public class FreeLookConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Enable or disable the mod.")
            .define("enabled", true);

    public static final ModConfigSpec.DoubleValue RETURN_TIME = BUILDER
            .comment("Seconds the camera takes to return to centre.")
            .comment(" Instant: 0.0")
            .defineInRange("returnTime", 0.25, 0.0, 3.0);

    public static final ModConfigSpec.DoubleValue MAX_LEFT = BUILDER.defineInRange("maxLeft", 90.0, 0.0, 180.0);
    public static final ModConfigSpec.DoubleValue MAX_RIGHT = BUILDER.defineInRange("maxRight", 90.0, 0.0, 180.0);
    public static final ModConfigSpec.DoubleValue MAX_UP = BUILDER.defineInRange("maxUp", 50.0, 0.0, 90.0);
    public static final ModConfigSpec.DoubleValue MAX_DOWN = BUILDER.defineInRange("maxDown", 50.0, 0.0, 90.0);

    public static final ModConfigSpec.BooleanValue OMNI_LOOK = BUILDER
            .comment("Ignores the max offsets so you can look in any direction.")
            .define("omniLook", false);

    public static final ModConfigSpec.BooleanValue THIRD_PERSON_OMNI_LOOK = BUILDER
            .comment("Allows omni-look in the behind third-person view.")
            .define("thirdPersonOmniLook", false);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FreeLookConfig() {}
}
