package net.nsm_se.restriction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.nsm_se.config.NsmConfig;

public record SyncedSettings(boolean enabled, boolean hideRestrictedSpells, boolean matchAll, boolean legacyTagPairs,
                             boolean creativeBypass, boolean allowBuiltInWeaponSpells) {

    public static final Codec<SyncedSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("enabled").forGetter(SyncedSettings::enabled),
            Codec.BOOL.fieldOf("hide_restricted_spells").forGetter(SyncedSettings::hideRestrictedSpells),
            Codec.BOOL.fieldOf("match_all").forGetter(SyncedSettings::matchAll),
            Codec.BOOL.fieldOf("legacy_tag_pairs").forGetter(SyncedSettings::legacyTagPairs),
            Codec.BOOL.fieldOf("creative_bypass").forGetter(SyncedSettings::creativeBypass),
            Codec.BOOL.fieldOf("allow_built_in_weapon_spells").forGetter(SyncedSettings::allowBuiltInWeaponSpells)
    ).apply(instance, SyncedSettings::new));

    public static SyncedSettings of(NsmConfig config) {
        return new SyncedSettings(config.enabled, config.hide_restricted_spells,
                config.spell_match_mode == NsmConfig.MatchMode.ALL, config.legacy_tag_pairs, config.creative_bypass, config.allow_built_in_weapon_spells);
    }
}
