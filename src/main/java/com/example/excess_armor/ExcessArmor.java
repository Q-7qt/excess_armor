package com.example.excess_armor;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * 过量护甲减伤（excess_armor） —— 属性修复（AttributeFix）的附属 mod。
 * 原版护甲减伤在 20 点有效护甲（80%）封顶；本 mod 把上限之后的乘区改成
 * R = 1 - 0.2 / (1 + (E0 - 20) / 20)，并用配置文件里的 maxReduction 给 R 封顶。
 */
@Mod(ExcessArmor.MOD_ID)
public class ExcessArmor {
    public static final String MOD_ID = "excess_armor";
    private static final Logger LOGGER = LogUtils.getLogger();

    public ExcessArmor(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, ExcessArmorConfig.SPEC);
        LOGGER.info("[{}] loaded", MOD_ID);
    }
}
