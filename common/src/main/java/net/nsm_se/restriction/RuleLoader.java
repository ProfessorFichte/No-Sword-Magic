package net.nsm_se.restriction;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.Identifier;
import net.nsm_se.NsmSeMod;

import java.io.Reader;
import java.util.Map;
import java.util.TreeMap;

public class RuleLoader implements SynchronousResourceReloader {

    public static final String DIRECTORY = "nsm_se/restriction";

    @Override
    public void reload(ResourceManager manager) {
        Map<Identifier, RestrictionRule> rules = new TreeMap<>();
        for (Map.Entry<Identifier, Resource> file : manager.findResources(DIRECTORY, id -> id.getPath().endsWith(".json")).entrySet()) {
            Identifier id = file.getKey().withPath(path -> path.substring(DIRECTORY.length() + 1, path.length() - ".json".length()));
            try (Reader reader = file.getValue().getReader()) {
                var parsed = RestrictionRule.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader));
                parsed.error().ifPresentOrElse(
                        error -> NsmSeMod.LOGGER.error("Skipping restriction {}: {}", id, error.message()),
                        () -> parsed.result().ifPresent(rule -> rules.put(id, rule)));
            } catch (Exception e) {
                NsmSeMod.LOGGER.error("Couldn't read restriction {}", id, e);
            }
        }
        Restrictions.setServer(rules);
    }
}
