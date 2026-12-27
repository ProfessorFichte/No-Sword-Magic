package net.nsm_se.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.nsm_se.NsmSeMod;
import net.nsm_se.restriction.WeaponRestriction;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.client.gui.SpellTooltip;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Set;

@Mixin(value = SpellTooltip.class, remap = false)
public abstract class SpellTooltipMixin {

    @WrapOperation(method = "addSpellLines", at = @At(value = "INVOKE", target = "Lnet/minecraft/text/Text;translatable(Ljava/lang/String;)Lnet/minecraft/text/MutableText;", remap = true))
    private static MutableText nsm_se$groupAccessLine(String key, Operation<MutableText> original, @Local(argsOnly = true) ItemStack stack) {
        if (NsmSeMod.config().replace_access_tooltip
                && (key.equals("spell.tooltip.container.access.spell") || key.equals("spell.tooltip.container.access.any"))) {
            Set<String> groups = WeaponRestriction.accessGroups(stack, true);
            if (!groups.isEmpty()) {
                return Text.translatable("spell.tooltip.nsm_se.access", WeaponRestriction.joinGroups(groups, "text.nsm_se.and"));
            }
        }
        return original.call(key);
    }

    @Inject(method = "addSpellDescription", at = @At("TAIL"))
    private static void nsm_se$addRequirement(RegistryEntry<Spell> spell, PlayerEntity player, ItemStack stack, boolean details, int indent, ArrayList<Text> lines, CallbackInfo ci) {
        if (player == null || !NsmSeMod.config().show_requirement_tooltip) return;
        WeaponRestriction.requirement(spell, stack, player).ifPresent(requirement -> lines.add(
                Text.literal(" ".repeat(indent)).append(requirement.text()).formatted(requirement.met() ? Formatting.GRAY : Formatting.RED)));
    }
}
