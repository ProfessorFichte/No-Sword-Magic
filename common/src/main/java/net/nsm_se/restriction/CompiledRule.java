package net.nsm_se.restriction;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.nsm_se.NsmSeMod;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.registry.SpellRegistry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;

public final class CompiledRule {
    private final RestrictionRule rule;
    private final IdMatcher<Spell> spells;
    private final IdMatcher<Spell> excludedSpells;
    private final IdMatcher<Item> items;
    private final IdMatcher<Item> mainHandItems;
    private final IdMatcher<Item> offHandItems;
    private final IdMatcher<Item> excludedItems;
    private final Set<Identifier> schools = new HashSet<>();
    private final Set<String> archetypes = new HashSet<>();

    private CompiledRule(RestrictionRule rule, IdMatcher<Spell> spells, IdMatcher<Spell> excludedSpells,
                         IdMatcher<Item> items, IdMatcher<Item> mainHandItems,
                         IdMatcher<Item> offHandItems, IdMatcher<Item> excludedItems) {
        this.rule = rule;
        this.spells = spells;
        this.excludedSpells = excludedSpells;
        this.items = items;
        this.mainHandItems = mainHandItems;
        this.offHandItems = offHandItems;
        this.excludedItems = excludedItems;
    }

    public static CompiledRule of(Identifier file, RestrictionRule rule) {
        CompiledRule compiled = new CompiledRule(rule,
                IdMatcher.of(file, rule.spells(), SpellRegistry.KEY),
                IdMatcher.of(file, rule.excludeSpells(), SpellRegistry.KEY),
                IdMatcher.of(file, rule.items(), RegistryKeys.ITEM),
                IdMatcher.of(file, rule.mainHandItems(), RegistryKeys.ITEM),
                IdMatcher.of(file, rule.offHandItems(), RegistryKeys.ITEM),
                IdMatcher.of(file, rule.excludeItems(), RegistryKeys.ITEM));
        for (String entry : rule.schools()) {
            Identifier id = parse(file, entry);
            if (id != null) compiled.schools.add(id);
        }
        for (String entry : rule.archetypes()) {
            compiled.archetypes.add(entry.toUpperCase(Locale.ROOT));
        }
        return compiled;
    }

    // An old nsm_se spell tag with an item tag of the same name, from before rule files existed.
    public static CompiledRule legacy(Identifier tag) {
        RestrictionRule rule = new RestrictionRule("", List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                HandRequirement.EITHER, false, true);
        return new CompiledRule(rule,
                new IdMatcher<>(Set.of(), List.of(TagKey.of(SpellRegistry.KEY, tag))), IdMatcher.empty(),
                new IdMatcher<>(Set.of(), List.of(TagKey.of(RegistryKeys.ITEM, tag))), IdMatcher.empty(), IdMatcher.empty(), IdMatcher.empty());
    }

    private static Identifier parse(Identifier file, String value) {
        Identifier id = Identifier.tryParse(value);
        if (id == null) {
            NsmSeMod.LOGGER.warn("Invalid id '{}' in restriction {}", value, file);
        }
        return id;
    }

    public String group() {
        return rule.group();
    }

    public boolean exclusive() {
        return rule.exclusive();
    }

    public boolean requiresItem() {
        return rule.requiresItem();
    }

    public boolean matchesSpell(RegistryEntry<Spell> spell) {
        Identifier id = spell.getKey().map(RegistryKey::getValue).orElse(null);
        if (excludedSpells.matches(id, spell::isIn)) return false;
        if (spells.lists(id)) return true;
        // Spells open to every weapon are only restricted by a rule that names them directly.
        if (isForAnyWeapon(spell)) return false;
        if (spells.matches(id, spell::isIn)) return true;
        var school = spell.value().school;
        if (school == null) return false;
        if (schools.contains(school.id)) return true;
        return school.archetype != null && archetypes.contains(school.archetype.name());
    }

    public static boolean isForAnyWeapon(RegistryEntry<Spell> spell) {
        return spell.value().secondary_archetype == Spell.ExtendedArchetype.ANY;
    }

    public boolean matchesItem(ItemStack stack) {
        return matches(items, stack) || matches(mainHandItems, stack) || matches(offHandItems, stack);
    }

    private boolean matches(IdMatcher<Item> list, ItemStack stack) {
        if (stack.isEmpty()) return false;
        Identifier id = Registries.ITEM.getId(stack.getItem());
        return list.matches(id, stack::isIn) && !excludedItems.matches(id, stack::isIn);
    }

    public boolean isHeld(PlayerEntity player) {
        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();
        boolean perHand = !rule.mainHandItems().isEmpty() || !rule.offHandItems().isEmpty();
        if (!rule.mainHandItems().isEmpty() && !matches(mainHandItems, main)) return false;
        if (!rule.offHandItems().isEmpty() && !matches(offHandItems, off)) return false;
        if (perHand && rule.items().isEmpty()) return true;
        return switch (rule.hand()) {
            case MAIN_HAND -> matches(items, main);
            case OFF_HAND -> matches(items, off);
            case EITHER -> matches(items, main) || matches(items, off);
            case BOTH -> matches(items, main) && matches(items, off);
        };
    }

    private record IdMatcher<T>(Set<Identifier> ids, List<TagKey<T>> tags) {

        static <T> IdMatcher<T> empty() {
            return new IdMatcher<>(Set.of(), List.of());
        }

        static <T> IdMatcher<T> of(Identifier file, List<String> entries, RegistryKey<? extends Registry<T>> registry) {
            if (entries.isEmpty()) return empty();
            Set<Identifier> ids = new HashSet<>();
            List<TagKey<T>> tags = new ArrayList<>();
            for (String entry : entries) {
                boolean tag = entry.startsWith("#");
                Identifier id = parse(file, tag ? entry.substring(1) : entry);
                if (id == null) continue;
                if (tag) {
                    tags.add(TagKey.of(registry, id));
                } else {
                    ids.add(id);
                }
            }
            return new IdMatcher<>(ids, tags);
        }

        boolean lists(Identifier id) {
            return id != null && ids.contains(id);
        }

        boolean matches(Identifier id, Predicate<TagKey<T>> inTag) {
            if (lists(id)) return true;
            for (TagKey<T> tag : tags) {
                if (inTag.test(tag)) return true;
            }
            return false;
        }
    }
}
