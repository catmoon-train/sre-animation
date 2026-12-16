# SRE Cocktail Animation

为 StarRailExpress 提供第一人称动画的独立 Fabric 模组。

## 前置

- Minecraft 1.21.1 / Fabric Loader 0.19.3+
- Fabric API 0.116.13+1.21.1
- GeckoLib 4.9.3
- StarRailExpress（`starrailexpress`）



## 覆盖的物品

共 **40 个物品 / 43 款外观**，按物品来源模组分组。每组只有在对应来源模组已安装时才会加载模型与动作数据；饮用时长、消耗与服务端规则完全由原物品决定（动画跟随实际使用进度）。

### 基础饮品 · `base`（5 款）

同一套模型与动作同时用于 `wathe:`、`starrailexpress:`、`trainmurdermystery:` 三个命名空间下的同款物品。

| id | 显示名 |
|---|---|
| `champagne` | 香槟 |
| `cosmopolitan` | 大都会鸡尾酒 |
| `martini` | 马提尼 |
| `mojito` | 莫吉托 |
| `old_fashioned` | 古典鸡尾酒 |

### Wathe Extended · `watheextended`（9 款）

需要 `sre-watheextended` 或 `watheextended`。

| id | 显示名 |
|---|---|
| `cotton_candy_shake` | 棉花糖奶昔 |
| `galaxy_fizz` | 星系嘶嘶饮 |
| `honey_lemonade` | 蜂蜜柠檬水 |
| `mint_ocean` | 薄荷海洋 |
| `neon_splash` | 霓虹飞溅 |
| `pride_punch` | 彩虹气泡水 |
| `sunset_prism` | 日落棱镜 |
| `the_amethyst` | 紫水晶 |
| `velvet_ace` | 丝绒王牌 |

### WathExtras · `wathextras`（17 款）

需要 `sre-wathextras` 或 `wathextras`。

| id | 显示名 |
|---|---|
| `milk_glass` | 一杯牛奶 |
| `choccy_milk_glass` | 一杯巧克力牛奶 |
| `strawberry_milk_glass` | 一杯草莓牛奶 |
| `blended_berry_blast` | 混合莓果冲击 |
| `cotton_swizzle` | 棉花旋流 |
| `no_berry_lemon_sour` | 无莓柠檬酸 |
| `salted_seafruit` | 咸海果 |
| `sapphic_sunset` | 萨福日落 |
| `the_all_in` | 全押 |
| `the_chromatic` | 半音阶 |
| `mixed_mocktail` | 混合无酒精鸡尾酒 |
| `tequila_shot` | 一杯龙舌兰 |
| `whiskey_sour` | 威士忌酸 |
| `water_glass` | 饮用水 |
| `moonshine` | 月光酒 |
| `beer_pint` | 一品脱啤酒 |
| `hot_chocolate` | 热巧克力 |

### Wathe Extra Items · `watheextraitems`（1 款）

需要 `watheextraitems`。

| id | 显示名 |
|---|---|
| `highball` | 柠檬鸡尾酒 |

### StarrailExpress（8 个物品 / 11 款外观）

需要 `StarRailExpress`。

| id | CustomModelData | 显示名 |
|---|---|---|
| `chino_coffee` | 无（默认杯） | 手作咖啡 |
| `chino_coffee` | `1` | 蓝山咖啡 |
| `chino_coffee` | `2` | 热可可 |
| `chino_coffee` | `3` | 卡布奇诺 |
| `shisiye` | — | 十四夜 |
| `ice_red_tea` | — | 冰红茶 |
| `suika_gourd` | — | 伊吹瓢 |
| `a_bottle_of_water` | — | 一杯水 |
| `calming_tea` | — | 安神茶 |
| `energizing_coffee` | — | 提神咖啡 |
| `dream_wine` | — | Dream 酿的酒 |
