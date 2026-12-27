package net.nsm_se.restriction;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum HandRequirement implements StringIdentifiable {
    MAIN_HAND("main_hand"),
    OFF_HAND("off_hand"),
    EITHER("either"),
    BOTH("both");

    public static final Codec<HandRequirement> CODEC = StringIdentifiable.createCodec(HandRequirement::values);

    private final String name;

    HandRequirement(String name) {
        this.name = name;
    }

    @Override
    public String asString() {
        return name;
    }
}
