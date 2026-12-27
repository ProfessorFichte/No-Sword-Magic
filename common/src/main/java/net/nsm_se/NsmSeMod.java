package net.nsm_se;

import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.nsm_se.config.NsmConfig;
import net.nsm_se.restriction.Restrictions;
import net.nsm_se.restriction.WeaponRestriction;
import net.spell_engine.api.spell.event.SpellEvents;
import net.spell_engine.internals.casting.SpellCast;
import net.spell_engine.internals.container.SpellContainerSource;
import net.tiny_config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class NsmSeMod {
    public static final String MOD_ID = "nsm_se";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Spell Engine has no "not allowed" cast result, so a blocked cast is reported as on cooldown.
    // This instance tells it apart from a real cooldown, so the HUD can show the reason instead.
    public static final SpellCast.Attempt.OnCooldownInfo RESTRICTED = new SpellCast.Attempt.OnCooldownInfo();

    private static final NsmConfig DEFAULTS = new NsmConfig();
    private static ConfigManager<NsmConfig> config;
    private static WeaponRestriction.Block lastClientBlock;

    private record HeldState(Item mainHand, Item offHand, int rulesVersion) {
    }

    public static void init() {
        config = new ConfigManager<>("config", new NsmConfig())
                .builder()
                .setDirectory(MOD_ID)
                .sanitize(true)
                .build();
        config.refresh();

        // Spell Engine only rebuilds the spell list when a source reports a change.
        // Its own sources don't notice an off hand swap to a plain item, or new rules after a reload.
        SpellContainerSource.addSource(new SpellContainerSource.Entry(id("held_items").toString(),
                (player, name) -> List.of(),
                player -> new HeldState(player.getMainHandStack().getItem(), player.getOffHandStack().getItem(), Restrictions.version())));

        // The server accepts a cast of any owned spell, so this also stops a modified client.
        // Return null for "no opinion", Attempt.none() would block every cast.
        SpellEvents.CASTING_ATTEMPT.PRE.register(args -> {
            WeaponRestriction.Block block = WeaponRestriction.check(args.spell(), args.caster());
            if (block == null) return null;
            if (args.caster().getWorld().isClient) lastClientBlock = block;
            return SpellCast.Attempt.failOnCooldown(RESTRICTED);
        });
    }

    public static NsmConfig config() {
        NsmConfig value = config == null ? null : config.value;
        return value == null ? DEFAULTS : value;
    }

    public static WeaponRestriction.Block lastClientBlock() {
        return lastClientBlock;
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
