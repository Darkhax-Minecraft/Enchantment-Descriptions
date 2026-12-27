package net.darkhax.enchdesc.neoforge.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.darkhax.enchdesc.common.api.ContextProvider;
import net.darkhax.enchdesc.common.impl.EnchdescMod;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

/**
 * Apothic Enchanting replaces the vanilla enchantment lines of an item, so ItemEnchantments#addToTooltip is never
 * called for them. This adds the descriptions to the lines Apothic writes instead. Apothic has its own option to inline
 * descriptions, which is treated as disabled when we handle the item, so our config applies and nothing is duplicated.
 */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.apothic_enchanting.util.TooltipUtil", remap = false)
public class MixinApothicTooltipUtil {

    @ModifyExpressionValue(method = "applyEnchTooltip", at = @At(value = "FIELD", target = "Ldev/shadowsoffire/apothic_enchanting/ApothEnchConfig;enableInlineEnchDescs:Z", opcode = Opcodes.GETSTATIC), require = 0)
    private static boolean enchdesc$insertDescription(boolean apothicInline, @Local(argsOnly = true) Holder<Enchantment> enchantment, @Local(argsOnly = true, ordinal = 0) ItemEnchantments stored, @Local(argsOnly = true, ordinal = 1) ItemEnchantments effective, @Local(argsOnly = true) Consumer<Component> tooltips) {
        if (((ContextProvider) (Object) stored).enchdesc$getStack().isEmpty()) {
            return apothicInline;
        }
        final int level = effective.getLevel(enchantment);
        EnchdescMod.getInstance().insertDescriptions(enchantment, level > 0 ? level : stored.getLevel(enchantment), tooltips);
        return false;
    }
}
