package com.example.excess_armor.mixin;

import com.example.excess_armor.ArmorFormula;
import com.example.excess_armor.ExcessArmorConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 重写护甲减伤：原版 CombatRules.getDamageAfterAbsorb 把有效护甲钳在 20 点（80% 减伤）封顶。
 * 这里在方法开头接管整个计算：
 *   E0 ≤ 20 → 原版 E0 / 25；
 *   E0 > 20 → R = 1 − 0.2 / (1 + (E0 − 20) / 20)，再被配置项 maxReduction 封顶。
 * 之后仍按 NeoForge 的做法走一遍武器附魔的护甲有效性修正，保证和原版行为一致。
 */
@Mixin(CombatRules.class)
public abstract class CombatRulesMixin {
    @Inject(
            method = "getDamageAfterAbsorb(Lnet/minecraft/world/entity/LivingEntity;FLnet/minecraft/world/damagesource/DamageSource;FF)F",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void excessArmor$overrideArmorReduction(LivingEntity entity, float damage, DamageSource source,
                                                           float armor, float armorToughness,
                                                           CallbackInfoReturnable<Float> cir) {
        double effective = ArmorFormula.effectiveArmor(armor, armorToughness, damage);
        float reduction = (float) ArmorFormula.reduction(effective, ExcessArmorConfig.maxReduction());

        // 与 NeoForge 原版一致：武器（如带破甲类附魔效果）可以再修正护甲有效性，结果钳在 0~1。
        float applied = reduction;
        ItemStack weapon = source.getWeaponItem();
        if (weapon != null && entity.level() instanceof ServerLevel serverLevel) {
            applied = Mth.clamp(
                    EnchantmentHelper.modifyArmorEffectiveness(serverLevel, weapon, entity, source, reduction),
                    0.0F, 1.0F);
        }
        cir.setReturnValue(damage * (1.0F - applied));
    }
}
