package net.nsm_se.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.PlayerEntity;
import net.nsm_se.restriction.Restrictions;
import net.nsm_se.restriction.WeaponRestriction;
import net.spell_engine.api.spell.container.SpellContainer;
import net.spell_engine.internals.container.SpellContainerSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SpellContainerSource.class, remap = false)
public abstract class SpellContainerSourceMixin {

    // Has to run before the result is stored: right after that, Spell Engine builds the
    // cast options from it and sends them to the client.
    @WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/spell_engine/internals/container/SpellContainerSource$Owner;setSpellContainers(Lnet/spell_engine/internals/container/SpellContainerSource$Result;)V"))
    private static void nsm_se$enforceWeaponRestriction(SpellContainerSource.Owner owner, SpellContainerSource.Result result, Operation<Void> original, @Local(argsOnly = true) PlayerEntity player) {
        if (!Restrictions.settings(player.getWorld().isClient).hideRestrictedSpells()) {
            original.call(owner, result);
            return;
        }
        original.call(owner, nsm_se$restricted(result, player));
    }

    private static SpellContainerSource.Result nsm_se$restricted(SpellContainerSource.Result current, PlayerEntity player) {
        if (current.actives().isEmpty()) return current;

        var allowed = current.actives().stream()
                .filter(entry -> WeaponRestriction.isAllowed(entry, player))
                .toList();

        if (allowed.size() == current.actives().size()) return current;

        SpellContainer newActive;
        if (allowed.isEmpty()) {
            newActive = SpellContainer.EMPTY;
        } else {
            var allowedIds = allowed.stream()
                    .flatMap(e -> e.getKey().stream())
                    .map(k -> k.getValue().toString())
                    .toList();
            newActive = current.activeContainer().copyWith(allowedIds);
        }

        return new SpellContainerSource.Result(
                newActive, allowed,
                current.passives(), current.modifiers(), current.sources()
        );
    }
}
