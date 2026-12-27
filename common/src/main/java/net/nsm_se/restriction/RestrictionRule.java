package net.nsm_se.restriction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record RestrictionRule(String group, List<String> spells, List<String> schools, List<String> archetypes,
                              List<String> excludeSpells, List<String> items, List<String> mainHandItems,
                              List<String> offHandItems, List<String> excludeItems, HandRequirement hand,
                              boolean exclusive, boolean requiresItem) {

    public static final Codec<RestrictionRule> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(RestrictionRule::group),
            Codec.STRING.listOf().optionalFieldOf("spells", List.of()).forGetter(RestrictionRule::spells),
            Codec.STRING.listOf().optionalFieldOf("schools", List.of()).forGetter(RestrictionRule::schools),
            Codec.STRING.listOf().optionalFieldOf("archetypes", List.of()).forGetter(RestrictionRule::archetypes),
            Codec.STRING.listOf().optionalFieldOf("exclude_spells", List.of()).forGetter(RestrictionRule::excludeSpells),
            Codec.STRING.listOf().optionalFieldOf("items", List.of()).forGetter(RestrictionRule::items),
            Codec.STRING.listOf().optionalFieldOf("main_hand_items", List.of()).forGetter(RestrictionRule::mainHandItems),
            Codec.STRING.listOf().optionalFieldOf("off_hand_items", List.of()).forGetter(RestrictionRule::offHandItems),
            Codec.STRING.listOf().optionalFieldOf("exclude_items", List.of()).forGetter(RestrictionRule::excludeItems),
            HandRequirement.CODEC.optionalFieldOf("hand", HandRequirement.EITHER).forGetter(RestrictionRule::hand),
            Codec.BOOL.optionalFieldOf("exclusive", false).forGetter(RestrictionRule::exclusive),
            Codec.BOOL.optionalFieldOf("requires_item", true).forGetter(RestrictionRule::requiresItem)
    ).apply(instance, RestrictionRule::new));

    public static Builder builder(String group) {
        return new Builder(group);
    }

    public static final class Builder {
        private final String group;
        private List<String> spells = List.of();
        private List<String> archetypes = List.of();
        private List<String> items = List.of();
        private List<String> excludeItems = List.of();
        private boolean exclusive;

        private Builder(String group) {
            this.group = group;
        }

        public Builder spells(String... values) {
            spells = List.of(values);
            return this;
        }

        public Builder archetypes(String... values) {
            archetypes = List.of(values);
            return this;
        }

        public Builder items(String... values) {
            items = List.of(values);
            return this;
        }

        public Builder excludeItems(String... values) {
            excludeItems = List.of(values);
            return this;
        }

        public Builder exclusive() {
            exclusive = true;
            return this;
        }

        public RestrictionRule build() {
            return new RestrictionRule(group, spells, List.of(), archetypes, List.of(), items, List.of(), List.of(), excludeItems,
                    HandRequirement.EITHER, exclusive, true);
        }
    }
}
