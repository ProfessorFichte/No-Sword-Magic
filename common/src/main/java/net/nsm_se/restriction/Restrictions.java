package net.nsm_se.restriction;

import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.nsm_se.NsmSeMod;
import net.spell_engine.api.spell.Spell;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Restrictions {

    private static final Map<Identifier, CompiledRule> LEGACY = new ConcurrentHashMap<>();

    private static volatile Map<Identifier, RestrictionRule> serverRules = Map.of();
    private static volatile List<CompiledRule> serverCompiled = List.of();
    private static volatile List<CompiledRule> clientCompiled = List.of();
    private static volatile SyncedSettings clientSettings;
    private static volatile SyncedSettings localSettings;
    private static volatile int version;

    private Restrictions() {
    }

    public static void setServer(Map<Identifier, RestrictionRule> rules) {
        serverRules = new LinkedHashMap<>(rules);
        serverCompiled = compile(rules);
        version++;
        NsmSeMod.LOGGER.info("Loaded {} spell restriction rules", rules.size());
    }

    public static void setClient(Map<Identifier, RestrictionRule> rules, SyncedSettings settings) {
        clientCompiled = compile(rules);
        clientSettings = settings;
        version++;
    }

    public static void clearClient() {
        clientCompiled = List.of();
        clientSettings = null;
        version++;
    }

    private static List<CompiledRule> compile(Map<Identifier, RestrictionRule> rules) {
        List<CompiledRule> compiled = new ArrayList<>(rules.size());
        rules.forEach((id, rule) -> compiled.add(CompiledRule.of(id, rule)));
        return List.copyOf(compiled);
    }

    public static Map<Identifier, RestrictionRule> serverRules() {
        return serverRules;
    }

    public static List<CompiledRule> rules(boolean client) {
        return client ? clientCompiled : serverCompiled;
    }

    public static SyncedSettings settings(boolean client) {
        SyncedSettings synced = clientSettings;
        if (client && synced != null) return synced;
        SyncedSettings local = localSettings;
        if (local == null) {
            local = SyncedSettings.of(NsmSeMod.config());
            localSettings = local;
        }
        return local;
    }

    public static int version() {
        return version;
    }

    public static List<CompiledRule> legacyRulesFor(RegistryEntry<Spell> spell) {
        List<CompiledRule> found = null;
        for (Iterator<TagKey<Spell>> tags = spell.streamTags().iterator(); tags.hasNext(); ) {
            Identifier tag = tags.next().id();
            if (!tag.getNamespace().equals(NsmSeMod.MOD_ID)) continue;
            if (found == null) found = new ArrayList<>(1);
            found.add(LEGACY.computeIfAbsent(tag, CompiledRule::legacy));
        }
        return found == null ? List.of() : found;
    }
}
