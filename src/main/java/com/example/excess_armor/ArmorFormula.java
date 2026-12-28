package com.example.excess_armor;

/**
 * 过量护甲减伤公式（纯计算，方便核对数值）。
 *
 * <p>E0 = 原版公式里的有效护甲值：护甲 − 伤害 / (2 + 韧性 / 4)，且不低于护甲 × 20%。
 * 20 点以内仍是原版：R = E0 / 25（20 点 = 80%）。
 * 超过 20 点之后：R = 1 − 0.2 / (1 + (E0 − 20) / 20)，浮点除法，最后被 maxReduction 封顶。</p>
 */
public final class ArmorFormula {
    /** 原版护甲减伤封顶值：20 点。 */
    public static final double FULL_ARMOR = 20.0D;
    /** 20 点护甲后剩下的伤害比例 0.2（即 80% 减伤）。 */
    public static final double BASE_RESIDUAL = 0.2D;
    /** 每超出 20 点为一档，档位步长 20。 */
    public static final double ARMOR_STEP = 20.0D;

    private ArmorFormula() {
    }

    /** 原版有效护甲值（不设 20 上限）。 */
    public static double effectiveArmor(double armor, double toughness, double damage) {
        double factor = 2.0D + toughness / 4.0D;
        return Math.max(armor - damage / factor, armor * 0.2D);
    }

    /** 护甲减伤比例 R（0~1），含 maxReduction 封顶。 */
    public static double reduction(double effectiveArmor, double maxReduction) {
        double r;
        if (effectiveArmor <= FULL_ARMOR) {
            // 20 点以内完全按原版：每点 4%，上限 80%。
            r = Math.max(0.0D, effectiveArmor) / 25.0D;
        } else {
            double excess = effectiveArmor - FULL_ARMOR;
            // 注意这里是浮点除法（double），不能写成整数除法。
            r = 1.0D - BASE_RESIDUAL / (1.0D + excess / ARMOR_STEP);
        }
        if (r < 0.0D) r = 0.0D;
        if (r > maxReduction) r = maxReduction;
        return r;
    }
}
