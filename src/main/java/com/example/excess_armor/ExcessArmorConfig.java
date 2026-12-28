package com.example.excess_armor;

import net.neoforged.neoforge.common.ModConfigSpec;

/** 配置文件 run/config/excess_armor-common.toml */
public final class ExcessArmorConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue MAX_REDUCTION = B
            .comment("最大减伤比例（0~1）。公式在护甲很高时会无限接近 100% 减伤，这里给它封顶。",
                    "默认 0.999995 = 最多减伤 99.9995%（至少吃 0.0005% 伤害），对应有效护甲 E0 ≥ 800,000 时封顶。",
                    "Maximum armor damage reduction ratio (0.0~1.0). Default 0.999995 = 99.9995% cap.")
            .defineInRange("maxReduction", 0.999995D, 0.0D, 1.0D);

    public static final ModConfigSpec SPEC = B.build();

    /** 当前生效的最大减伤；配置还没加载时回落到默认值。 */
    public static double maxReduction() {
        return SPEC.isLoaded() ? MAX_REDUCTION.get() : MAX_REDUCTION.getDefault();
    }

    private ExcessArmorConfig() {
    }
}
