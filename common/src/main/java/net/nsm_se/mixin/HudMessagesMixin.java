package net.nsm_se.mixin;

import net.minecraft.util.Formatting;
import net.nsm_se.NsmSeMod;
import net.nsm_se.restriction.WeaponRestriction;
import net.spell_engine.client.SpellEngineClient;
import net.spell_engine.client.gui.HudMessages;
import net.spell_engine.internals.casting.SpellCast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HudMessages.class, remap = false)
public abstract class HudMessagesMixin {
    @Shadow private boolean attemptDisplayed;

    @Inject(method = "castAttemptError", at = @At("HEAD"), cancellable = true)
    private void nsm_se$showRestriction(SpellCast.Attempt attempt, CallbackInfo ci) {
        if (attempt.onCooldown() != NsmSeMod.RESTRICTED) return;
        ci.cancel();
        WeaponRestriction.Block block = NsmSeMod.lastClientBlock();
        if (attemptDisplayed || block == null) return;
        attemptDisplayed = true;
        if (SpellEngineClient.config.showSpellCastErrors) {
            ((HudMessages) (Object) this).error(WeaponRestriction.reason(block).copy().formatted(Formatting.RED));
        }
    }
}
