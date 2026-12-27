package net.nsm_se.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.data.DataOutput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.nsm_se.NsmSeMod;
import net.nsm_se.restriction.RestrictionRule;
import net.nsm_se.restriction.RuleLoader;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class NsmDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(LangGen::new);
        pack.addProvider(RuleGen::new);
    }

    public static class LangGen extends FabricLanguageProvider {
        protected LangGen(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
            super(dataOutput, "en_us", registryLookup);
        }

        @Override
        public void generateTranslations(RegistryWrapper.WrapperLookup wrapperLookup, TranslationBuilder translationBuilder) {
            translationBuilder.add("group.nsm_se.archery", "Archery");
            translationBuilder.add("group.nsm_se.instrument", "Instrument");
            translationBuilder.add("group.nsm_se.magic", "Magic");
            translationBuilder.add("group.nsm_se.martial", "Martial");
            translationBuilder.add("group.nsm_se.melee", "Melee");
            translationBuilder.add("weapon.nsm_se.archery", "Archery Weapon");
            translationBuilder.add("weapon.nsm_se.instrument", "Instrument");
            translationBuilder.add("weapon.nsm_se.magic", "Magic Weapon");
            translationBuilder.add("weapon.nsm_se.martial", "Martial Weapon");
            translationBuilder.add("weapon.nsm_se.melee", "Melee Weapon");
            translationBuilder.add("spell.tooltip.nsm_se.access", "Allows %s Spell Casting");
            translationBuilder.add("text.nsm_se.requires", "Requires %s");
            translationBuilder.add("tooltip.nsm_se.requires.generic", "Requires a specific held item");
            translationBuilder.add("hud.nsm_se.requires.generic", "Requires a different held item");
            translationBuilder.add("hud.nsm_se.locked", "This weapon only allows %s Spell Casting");
            translationBuilder.add("hud.nsm_se.locked.generic", "This weapon can't cast this spell");
            translationBuilder.add("text.nsm_se.and", " & ");
            translationBuilder.add("text.nsm_se.or", " or ");
        }
    }

    public static class RuleGen extends FabricCodecDataProvider<RestrictionRule> {
        private static final String KNUCKLES = "#forcemaster_rpg:knuckles";
        private static final String[] FORCEMASTER_SPELLS = {
                "forcemaster_rpg:stonehand",
                "forcemaster_rpg:belial_smashing",
                "forcemaster_rpg:asal",
                "forcemaster_rpg:baraqijal_esna",
                "forcemaster_rpg:sonic_hand",
                "forcemaster_rpg:nen_sphere"
        };
        private static final String[] MELEE_SPELLS = {
                "rogues:slice_and_dice",
                "rogues:mutilate",
                "rogues:throw",
                "rogues:mortal_strike",
                "berserker_rpg:apprehend",
                "berserker_rpg:bloody_strike",
                "berserker_rpg:northerners_guillotine",
                "witcher_rpg:fast_attack",
                "witcher_rpg:strong_attack",
                "witcher_rpg:rend",
                "witcher_rpg:whirl"
        };
        private static final String[] WIZARD_SPELLS = {
                "wizards:arcane_missile",
                "wizards:arcane_explosion",
                "wizards:arcane_beam",
                "wizards:arcane_barrage",
                "wizards:arcane_blink",
                "wizards:arcane_evocation",
                "wizards:fire_breath",
                "wizards:fire_slash",
                "wizards:fire_meteor",
                "wizards:fire_storm",
                "wizards:fire_wall",
                "wizards:fire_hydra",
                "wizards:frost_nova",
                "wizards:frost_spikes",
                "wizards:frost_shield",
                "wizards:frost_lance",
                "wizards:frost_blizzard",
                "wizards:frost_elemental",
                "elemental_wizards_rpg:aqua_bubble_beam",
                "elemental_wizards_rpg:aqua_healing_rain",
                "elemental_wizards_rpg:aqua_hydro_beam",
                "elemental_wizards_rpg:aqua_springwater",
                "elemental_wizards_rpg:aqua_tidal_wave",
                "elemental_wizards_rpg:aqua_waterball",
                "elemental_wizards_rpg:terra_drip_circle",
                "elemental_wizards_rpg:terra_earth_golem",
                "elemental_wizards_rpg:terra_earthquake",
                "elemental_wizards_rpg:terra_impale",
                "elemental_wizards_rpg:terra_shattering_stone",
                "elemental_wizards_rpg:terra_stone_flesh",
                "elemental_wizards_rpg:wind_aeroblast",
                "elemental_wizards_rpg:wind_stormdraft",
                "elemental_wizards_rpg:wind_tornado",
                "elemental_wizards_rpg:wind_twister",
                "elemental_wizards_rpg:wind_updraft",
                "elemental_wizards_rpg:wind_windfield"
        };

        protected RuleGen(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
            super(dataOutput, registryLookup, DataOutput.OutputType.DATA_PACK, RuleLoader.DIRECTORY, RestrictionRule.CODEC);
        }

        @Override
        protected void configure(BiConsumer<Identifier, RestrictionRule> provider, RegistryWrapper.WrapperLookup lookup) {
            String[] magicWeapons = {
                    "#rpg_series:weapon_type/damage_staff",
                    "#rpg_series:weapon_type/damage_wand",
                    "#rpg_series:weapon_type/healing_staff",
                    "#rpg_series:weapon_type/healing_wand",
                    "#rpg_series:weapon_type/spell_blade",
                    "#rpg_series:weapon_type/spell_scythe"
            };
            provider.accept(NsmSeMod.id("magic"), RestrictionRule.builder("magic")
                    .spells(WIZARD_SPELLS)
                    .items(magicWeapons)
                    .exclusive()
                    .build());
            provider.accept(NsmSeMod.id("melee"), RestrictionRule.builder("melee")
                    .spells(MELEE_SPELLS)
                    .items(
                            "#minecraft:swords",
                            "#minecraft:axes",
                            "minecraft:mace",
                            "#rpg_series:weapon_type/sword",
                            "#rpg_series:weapon_type/spear",
                            "#rpg_series:weapon_type/dagger",
                            "#rpg_series:weapon_type/sickle",
                            "#rpg_series:weapon_type/double_axe",
                            "#rpg_series:weapon_type/glaive",
                            "#witcher_rpg:witcher_swords"
                    )
                    .excludeItems(
                            KNUCKLES,
                            "#rpg_series:weapon_type/claymore",
                            "#rpg_series:weapon_type/mace",
                            "#rpg_series:weapon_type/hammer"
                    )
                    .exclusive()
                    .build());
            provider.accept(NsmSeMod.id("martial"), RestrictionRule.builder("martial")
                    .spells(FORCEMASTER_SPELLS)
                    .items(KNUCKLES)
                    .exclusive()
                    .build());
            provider.accept(NsmSeMod.id("archery"), RestrictionRule.builder("archery")
                    .archetypes("archery")
                    .items(
                            "#minecraft:enchantable/bow",
                            "#minecraft:enchantable/crossbow",
                            "#c:tools/bow",
                            "#c:tools/crossbow",
                            "#rpg_series:weapon_type/short_bow",
                            "#rpg_series:weapon_type/long_bow",
                            "#rpg_series:weapon_type/rapid_crossbow",
                            "#rpg_series:weapon_type/heavy_crossbow"
                    )
                    .build());
            provider.accept(NsmSeMod.id("instrument"), RestrictionRule.builder("instrument")
                    .spells("bards_rpg:crescendo", "bards_rpg:wardens_paean", "bards_rpg:armys_paeon", "bards_rpg:magical_ballad")
                    .items("#bards_rpg:lutes", "#bards_rpg:lyres", "#bards_rpg:harp_crossbows")
                    .build());
        }

        @Override
        public String getName() {
            return "Spell Restrictions";
        }
    }
}
