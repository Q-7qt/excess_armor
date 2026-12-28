# 过量护甲减伤 (excess_armor)

[AttributeFix（属性修复）](https://modrinth.com/mod/attributefix) 的附属 mod。
重写 Minecraft 的护甲减伤：让**超过 20 点的护甲继续提供减伤**，减伤会越来越接近 100%，但永远到不了 100%。

- Minecraft **1.21.1**
- **NeoForge** 21.1.268（需要 ≥ 21.1.209）
- 必需前置：**AttributeFix** (`attributefix` 21.1+，它自带 Bookshelf / Prickle 依赖)

## 规则

原版护甲减伤在有效护甲 20 点（80%）就封顶了；本 mod 去掉这个封顶，并接上一条渐近曲线：

1. 有效护甲 `E0 = max(护甲 − 伤害 / (2 + 韧性 / 4), 护甲 × 0.2)`（与原版公式一致，只是不设 20 上限）
2. `E0 ≤ 20`：`R = E0 / 25`（完全原版，20 点 = 80% 减伤）
3. `E0 > 20`：`R = 1 − 0.2 / (1 + (E0 − 20) / 20)`，浮点除法（等价于 `1 − 4 / E0`）
4. 之后仍按 NeoForge 原版流程经过武器附魔的护甲有效性修正（如破甲）
5. 最终 `R` 不超过配置里的 `maxReduction`

`E0` 越大 `R` 越接近 1（100%）；只要护甲是有限值，就只会**无限接近**，不会真正等于 100%。

## 配置

`config/excess_armor-common.toml`

```toml
maxReduction = 0.999995
```

- `maxReduction`：最高减伤比例，范围 `0.0 ~ 1.0`，默认 `0.999995`（99.9995%，至少吃 0.0005% 伤害）
- 设为 `1.0` 即不封顶，只受公式本身限制
- 改完自动重载，无需重启
- 升级版本不会自动改已有的旧配置；要恢复默认请删掉配置文件重新生成

封顶对应的有效护甲（`E0 = 4 / (1 − maxReduction)`）：

| maxReduction | 最高减伤 | 封顶所需 E0 |
|---|---|---|
| 0.99 | 99% | 400 |
| 0.99999 | 99.999% | 400,000 |
| 0.999995（默认） | 99.9995% | 800,000 |

## 实测数据

100 点伤害、护甲韧性拉满（E0 ≈ 护甲值）、默认 `maxReduction = 0.999995`：

| 护甲 | 实际掉血 |
|---|---|
| 0 / 10 / 19 / 20 | 100 / 60.016 / 24.016 / 20.016（与原版一致） |
| 24 / 30 / 40 | 16.67 / 13.336 / 10 |
| 400 / 40,000 | 1 / 0.01 |
| 100,000 / 400,000 | 0.004 / 0.001 |
| 800,000 / 1,000,000 | 0.0005（封顶） |

## 安装

1. 安装 NeoForge 1.21.1（≥ 21.1.209）
2. 把 [AttributeFix](https://modrinth.com/mod/attributefix) 和本 mod 的 jar 放入 `mods/`
3. 启动游戏，配置会生成在 `config/excess_armor-common.toml`

## 构建

需要 JDK 21：

```bash
./gradlew build
```

产物在 `build/libs/excess_armor-<version>.jar`。

## 许可

[GNU Lesser General Public License v2.1](LICENSE)（LGPL 2.1），Copyright (C) 2026 齐天，详见 [NOTICE](NOTICE)。

本 mod 仅在运行时依赖 AttributeFix（作者 Darkhax），不包含也不修改其代码。
