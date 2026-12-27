package net.nsm_se.restriction;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.nsm_se.NsmSeMod;
import net.nsm_se.config.NsmConfig;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.SpellDataComponents;
import net.spell_engine.api.spell.container.SpellContainer;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

public final class WeaponRestriction {

    public record Block(boolean locked, Set<String> groups) {
    }

    public record Requirement(Text text, boolean met) {
    }

    private WeaponRestriction() {
    }

    public static boolean isAllowed(RegistryEntry<Spell> spell, PlayerEntity player) {
        return check(spell, player) == null;
    }

    public static Block check(RegistryEntry<Spell> spell, PlayerEntity player) {
        if (spell == null || player == null) return null;
        // Triggered passives go through the same cast check and must keep working with any weapon.
        if (spell.value().type != Spell.Type.ACTIVE) return null;
        boolean client = player.getWorld().isClient;
        SyncedSettings settings = Restrictions.settings(client);
        if (!settings.enabled() || (settings.creativeBypass() && player.isCreative())) return null;

        List<CompiledRule> rules = Restrictions.rules(client);
        List<CompiledRule> legacy = settings.legacyTagPairs() ? Restrictions.legacyRulesFor(spell) : List.of();

        boolean required = false;
        boolean anyMet = false;
        boolean allMet = true;
        boolean locked = false;
        boolean lockAllows = false;
        boolean hasRule = !legacy.isEmpty();
        for (CompiledRule rule : rules) {
            boolean matches = rule.matchesSpell(spell);
            if (matches) hasRule = true;
            boolean needs = rule.requiresItem();
            if (!(needs && matches) && !rule.exclusive()) continue;
            boolean held = rule.isHeld(player);
            if (needs && matches) {
                required = true;
                if (held) anyMet = true; else allMet = false;
            }
            // Exclusive rules work the other way round: while one is held,
            // spells that only belong to other rules are blocked.
            if (rule.exclusive() && held) {
                locked = true;
                if (matches) lockAllows = true;
            }
        }
        for (CompiledRule rule : legacy) {
            required = true;
            if (rule.isHeld(player)) anyMet = true; else allMet = false;
        }

        boolean requirementFailed = required && (settings.matchAll() ? !allMet : !anyMet);
        boolean lockFailed = locked && hasRule && !lockAllows && !CompiledRule.isForAnyWeapon(spell);
        if (!requirementFailed && !lockFailed) return null;
        if (settings.allowBuiltInWeaponSpells() && (isBuiltIn(player.getMainHandStack(), spell) || isBuiltIn(player.getOffHandStack(), spell))) {
            return null;
        }

        Set<String> groups = new LinkedHashSet<>();
        if (requirementFailed) {
            for (CompiledRule rule : rules) {
                if (rule.requiresItem() && !rule.group().isEmpty() && rule.matchesSpell(spell) && !rule.isHeld(player)) {
                    groups.add(rule.group());
                }
            }
            return new Block(false, groups);
        }
        for (CompiledRule rule : rules) {
            if (rule.exclusive() && !rule.group().isEmpty() && rule.isHeld(player)) groups.add(rule.group());
        }
        return new Block(true, groups);
    }

    public static Optional<Requirement> requirement(RegistryEntry<Spell> spell, ItemStack shownOn, PlayerEntity player) {
        SyncedSettings settings = Restrictions.settings(true);
        if (!settings.enabled() || spell.value().type != Spell.Type.ACTIVE) return Optional.empty();
        if (settings.allowBuiltInWeaponSpells() && isBuiltIn(shownOn, spell)) return Optional.empty();

        List<CompiledRule> required = new ArrayList<>();
        for (CompiledRule rule : Restrictions.rules(true)) {
            if (rule.requiresItem() && rule.matchesSpell(spell)) required.add(rule);
        }
        if (settings.legacyTagPairs()) required.addAll(Restrictions.legacyRulesFor(spell));
        if (required.isEmpty()) return Optional.empty();

        Set<String> groups = new LinkedHashSet<>();
        for (CompiledRule rule : required) {
            if (!rule.group().isEmpty()) groups.add(rule.group());
        }
        Text text = groups.isEmpty()
                ? Text.translatable("tooltip.nsm_se.requires.generic")
                : Text.translatable("text.nsm_se.requires", joinWeapons(groups, settings.matchAll() ? "text.nsm_se.and" : "text.nsm_se.or"));
        boolean met = settings.matchAll()
                ? required.stream().allMatch(rule -> rule.isHeld(player))
                : required.stream().anyMatch(rule -> rule.isHeld(player));
        return Optional.of(new Requirement(text, met));
    }

    // Only the item's default container counts, so spells bound to it later are still checked.
    private static boolean isBuiltIn(ItemStack stack, RegistryEntry<Spell> spell) {
        if (stack.isEmpty()) return false;
        SpellContainer container = stack.getItem().getComponents().get(SpellDataComponents.SPELL_CONTAINER);
        if (container == null || container.spell_ids() == null || container.spell_ids().isEmpty()) return false;
        return spell.getKey().map(key -> container.spell_ids().contains(key.getValue().toString())).orElse(false);
    }

    public static Set<String> accessGroups(ItemStack stack, boolean client) {
        boolean all = NsmSeMod.config().access_tooltip_source == NsmConfig.TooltipSource.ALL_RULES;
        Set<String> groups = new LinkedHashSet<>();
        for (CompiledRule rule : Restrictions.rules(client)) {
            if (!rule.group().isEmpty() && (all || rule.exclusive()) && rule.matchesItem(stack)) {
                groups.add(rule.group());
            }
        }
        return groups;
    }

    public static Text reason(Block block) {
        if (block.groups().isEmpty()) {
            return Text.translatable(block.locked() ? "hud.nsm_se.locked.generic" : "hud.nsm_se.requires.generic");
        }
        if (block.locked()) {
            return Text.translatable("hud.nsm_se.locked", joinGroups(block.groups(), "text.nsm_se.and"));
        }
        String separator = Restrictions.settings(true).matchAll() ? "text.nsm_se.and" : "text.nsm_se.or";
        return Text.translatable("text.nsm_se.requires", joinWeapons(block.groups(), separator));
    }

    public static Text joinGroups(Set<String> groups, String separatorKey) {
        return join(groups, separatorKey, WeaponRestriction::groupName);
    }

    private static Text joinWeapons(Set<String> groups, String separatorKey) {
        return join(groups, separatorKey, group -> Text.translatableWithFallback("weapon.nsm_se." + group, "%s Weapon", groupName(group)));
    }

    private static Text join(Set<String> groups, String separatorKey, Function<String, Text> name) {
        MutableText text = Text.empty();
        boolean first = true;
        for (String group : groups) {
            if (!first) text.append(Text.translatable(separatorKey));
            text.append(name.apply(group));
            first = false;
        }
        return text;
    }

    public static Text groupName(String group) {
        String fallback = group.isEmpty() ? group : group.substring(0, 1).toUpperCase(Locale.ROOT) + group.substring(1).replace('_', ' ');
        return Text.translatableWithFallback("group.nsm_se." + group, fallback);
    }
}
