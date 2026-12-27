# MasterForge

MasterForge 是一个受 [Tinkers’ Construct](https://github.com/SlimeKnights/TinkersConstruct) 启发的 Minecraft 模组。工具、武器和盔甲都由部件组装而成，每个部件可以选用不同的材料。你可以在零件制作台上做出木柄、石镐头和绑定结，拿到装配台上拼成一把镐。等有了冶炼炉，再给它换个金属镐头。工具用坏了可以修，想要精准采集也可以直接在锻造台上强化。

**0.55.0 请新建世界。** 本版不支持迁移旧版存档。请保留旧世界和原来的模组版本，避免用新版打开旧世界。

## 文档

初次进入世界时会收到一本《工坊指南》。点书里的物品就能查配方。仓库里的[图文指南](docs/workshop.md)介绍了工具装配、浇铸和强化。

有关自定义材料、冶炼配方和资源包的说明，见[开发与配置](docs/workshop.md#开发与配置)。

## 部件与材料

材料图鉴中，材料名右侧的箭头可循环切换近战、远程和盔甲，切换材料时保留当前分类。

弓和弩的弓臂要求材料能弯曲并回弹。石头、燧石、黑曜石、海晶石、下界岩、末地石、生铁、纸和海绵不能制作弓臂，仍可用于弓把。数据包材料默认继承 `base` 的弓臂资格，可在材料 JSON 顶层设置 `"bow_limb": true` 或 `false` 单独指定。

普通弓在工具装配台用两个弓臂、一根弓弦和一个弓把（`bow_grip`）组装。两个弓臂可以用不同材料，耐久度、拉弓速度、初速度和精确度取平均，再应用弓把的耐久和精确度加成。弓把决定基础近战伤害。弩使用坚韧手柄、弓臂、坚韧绑定件和弓弦。

数据包的 `tool_material` 可添加以下 `part_stats` 对象。示例采用铁的数值，比例字段用小数表示，盔甲数组依次对应头盔、胸甲、护腿和靴子。

```json
{
  "part_stats": {
    "handle_damage": 0, "handle_attack_speed": 0, "handle_mining_speed": 0,
    "limb_durability": 250, "draw_speed": -0.2, "velocity": 0.1,
    "limb_accuracy": 0, "limb_damage": 0,
    "grip_durability": 0.1, "grip_accuracy": 0, "grip_damage": 2,
    "core_durability": [165, 240, 225, 195], "core_armor": [2, 5, 4, 2],
    "core_toughness": 0, "core_resistance": 0, "lining_durability": 0.05
  }
}
```

顶端沿用材料根字段，手柄耐久倍率 `handle_multiplier` 填 1.1 表示增加 10%。护板的耐久、护甲和韧性加值沿用 `armor` 下的 `plates_durability`、`plates_armor`、`plates_toughness`，衬层击退抗性使用 `trim_knockback_resistance`。未指定芯材数组时使用默认计算公式。

材料特性的 `parts` 支持 `bow_limb`、`bowstring`、`bow_grip`、`armor_core`、`armor_plate`、`armor_lining` 和 `extra`。`head`、`handle`、`binding`、`fourth` 按存储槽匹配。

## 工坊指南和强化

客户端和服务端都需要安装 DiversityCore 0.3.4 或更高的兼容版本。玩家首次进入时会收到工坊指南（masterforge:workshop_guide），也可以用书和水泥合成。右键打开，搜索、收藏、内嵌配方和阅读记录由 DiversityCore 提供。修改书页或配方后运行 node development/guide.cjs 更新手册。

选择锻造台左上角的修理与强化模式，把装备放在金框中央，材料放在周围。强化槽和能力槽分别计数，扩槽时无需空槽。

| 每次使用 | 效果 | 每件装备上限 |
| --- | --- | --- |
| 回响碎片 ×1 | 强化槽 +1 | 2 次 |
| 龙息 ×1 | 能力槽 +1 | 1 次 |
| 海洋之心 ×1 | 主手持有工具或穿戴盔甲时在水下呼吸，占一个能力槽 | 1 次 |

## 装备图标与材料配色

编辑 `art/parts.aseprite`，用 `art/parts_mapping.csv` 指定每个 16×16 格的输出路径。左上角对应 CSV 的第一行第一列，空单元格保留原位置。路径相对于 `src/main/resources/assets/masterforge/textures/item/`，例如 `sword/blade` 或 `parts/small_blade`。在项目根目录运行以下命令。

```powershell
./generate-textures.ps1
```

脚本自动查找 Aseprite，按 CSV 导出图集，跳过空单元格和全透明图块。若已安装 Node.js，还会校验物品模型。默认执行 Gradle 的 `processResources`，已启动的客户端按 F3+T 重载即可。仅导出和校验时传入 `-SkipRefresh`。若未找到 Aseprite，可传入 `-AsepritePath "D:\Apps\Aseprite.exe"` 或设置环境变量 `ASEPRITE_PATH`。

直接运行 `aseprite -b art/parts.aseprite --script art/export.lua` 时，可在 `--script` 前加 `--script-param output=build/preview` 试导出，或加 `--script-param empty=write` 用透明图块清空已有 PNG。

工具和部件以灰度选择五档颜色。依次用 `#000000`、`#404040`、`#808080`、`#BFBFBF`、`#FFFFFF` 表示深阴影、浅阴影、本色、高光和亮边，透明处不绘制。资源包可以覆盖 `assets/masterforge/armory/materials/*.json`。设置 `"hue_shift": true` 后，暖色阴影向红偏移，冷色阴影向蓝偏移，高光略偏暖。

工具的背包和手持视图共用同一套图层，保留原版物品厚度。内置材料和数据包材料共用 `textures/item/parts/` 的灰度部件。只有新增图层或改变部件对应关系才需要编辑 `art/models.cjs` 并执行 `node art/models.cjs`。用 `node art/models.cjs --check` 和 `node development/armory/check.cjs` 校验模型与贴图。

穿戴模型使用独立的 64×32 UV 展开图。盔甲和旧外观包的生成素材仍保留在源码中。旧的固定材质部件、手持几何模型和 `item/overlays` 不随新版 JAR 分发。

### 切换外观

把 `MasterForge-Classic-32x.zip` 和 `MasterForge-Bright-16x.zip` 放入客户端的 `resourcepacks` 目录，保留 ZIP 格式。在「选项 → 资源包」中启用其中一份并点击「完成」。若同时启用，两包中位置较高的生效。关闭两份后使用内置明亮版。需要配套支持切换的 MasterForge 客户端。两套外观共用装备、配方与存档数据。

| 资源包 | 特点 |
| --- | --- |
| Classic 32x | 保留返工前的灰度细纹、深色材质、立体背包视角和穿戴展开图 |
| Bright 16x | 物品图标正面显示，采用高亮材料色和最多 16 色的调色板 |

使用 JDK 25 和 Node.js 24，在项目根目录运行 `node development/armory/packs.cjs`，生成两份 `build/distributions/MasterForge-*.zip`。经典版在临时目录生成，使用 `development/armory/classic/` 保存的原始单品及共用图集，不覆盖主资源目录。

在准备好 Armory-Lab 测试世界后，将两份 ZIP 复制到 `build/foundry-smoke/client/resourcepacks/`，执行 `./gradlew -I tests/foundry/smoke.gradle -ParmoryGallery -PpackGallery -PtestJade runClient`。测试依次加载经典版、明亮版并恢复原选择，核对着色、缓存重载与远距离模型。最后运行 `node development/armory/check-gallery.cjs` 检查默认明亮版实机截图色数。

## 运行与开发环境

| 项目 | 版本 |
| --- | --- |
| MasterForge | 0.55.0 |
| Minecraft | 26.3 |
| NeoForge | 26.3.0.103 或更高的兼容版本 |
| Java | 25 |
| 模组 ID | `masterforge` |

## 构建

在仓库根目录运行以下命令。Windows 上可用 `gradlew.bat`。

```sh
./gradlew build
```

构建产物位于 build/libs/。开发时使用 libs/diversitycore-0.3.4.jar，发布包不内嵌依赖。

- `src/main/java/` 包含模组逻辑。
- `src/main/resources/` 包含贴图、模型、语言文件和游戏数据。
- `development/` 包含部件和盔甲的贴图生成脚本。

## 冶炼与浇铸自动化

- 浇铸口基础流速为 12 mB/t。相邻水平面放铜块可升至 24 mB/t，放金块可升至 48 mB/t。
- 浇铸台或浇铸盆的相邻水平面放浮冰或蓝冰，每块分别额外推进 2 或 4 个冷却刻。冷却完成后，下方漏斗可取走成品，留在台上的可复用铸模可继续浇铸。
- Shift 左键点击背包物品可填充整座冶炼炉的空槽，包括当前界面未显示的格子。槽边的红色进度条提示缺少可用燃料或温度不足。烈焰血的冶炼速度为岩浆的 1.5 倍，默认优先使用更高温的燃料。
- 冶炼配方通过 `c:dusts/<金属>`、`c:ores/<金属>`、`c:raw_materials/<金属>` 等通用标签兼容其他模组。新增锇、铅、银、镍、锌和钢的熔液，可用锭铸模浇铸。锇与钢分别需要至少 1500 K 和 1450 K。
- 手持流体容器右击排液口或焦黑储罐可存取流体。带液容器优先注入，空容器取液，单次转移量取决于实际容量。Jade 可在排液口显示所连冶炼炉的流体和容量。
- 可重复使用的铸模可堆叠 64 个，黏土铸模可堆叠 16 个。浇铸台一次使用一个铸模，熔液只在型腔里上升。
- 自动化每格放入一件。控制器只保存已占用的槽位和未完成的熔炼任务。
- 左键选中排液金属，右键在排液顺序、数量、名称和液面视图间循环。滚轮浏览列表，双击返回液面。悬停时按 Shift 查看金属块、锭、粒和剩余毫桶数。手持未满容器时，按住 Shift 右击排液口可继续取液。

### 熔点数据包

每条定义放在 `data/<namespace>/masterforge/melting_point/<name>.json`，温度范围为 1–10000 K。修改后重新打开世界或重启服务器。要替换内置铁的熔点，请在数据包中覆盖 `data/masterforge/masterforge/melting_point/iron.json`。

```json
{ "fluid": "masterforge:molten_iron", "temperature": 769 }
```

流体标签可写为 `{"tag":"c:molten_iron","temperature":769}`，也支持燃料定义使用的 `"fluid": "#c:molten_iron"` 写法。标签必须存在。

熔化配方显式指定的 `temperature` 优先，其次依次使用具体流体、流体标签、流体注册温度。同级按定义 ID 字典序取第一条。显式设为 0 时沿用固定 `time`，省略温度则按熔点和产量计算时间。默认浇铸冷却也使用材料熔点。燃料供热温度由燃料定义独立控制。

### 燃料与跨模组配置

点击控制器的循环按钮可切换当前可用的燃料或电力。相同流体的储罐合并显示。每座炉子单独保存选择和各燃料的剩余加热时间。所选燃料温度不足时，高温配方暂停。所选燃料耗尽后自动使用其他可用热源。

流体燃料由数据包定义，每个文件放在 `data/<namespace>/masterforge/fuel/<name>.json`。修改燃料定义后重新打开世界或重启服务器。

```json
{
  "fluid": "#c:blazing_blood",
  "temperature": 1800,
  "amount": 50,
  "duration": 400
}
```

- `fluid` 可写具体流体 ID（如 `minecraft:lava`）或带 `#` 的流体标签。具体流体优先于标签，同类匹配按定义 ID 的字典序取第一项。覆盖内置燃料可使用相同路径的 `masterforge/fuel/lava.json` 或 `masterforge/fuel/blazing_blood.json`。
- `temperature` 为温度（1–10000 K），决定可熔炼材料和速度。`amount` 为单罐每次消耗量（1–4000 mB，默认 50）。`duration` 为每次供热的有效游戏刻数（1–1000000，默认 400）。焦黑熔炉每 4 刻加热一次，按周期向上取整。
- 在 JEI 中查看流体或桶的用途，或查看冶炼炉控制器的“冶炼炉燃料”分类。相同定义的源流体和流动形态合并显示。

浇铸配置 `preferredMetalNamespaces` 按逗号分隔的模组 ID 顺序从通用锭标签选择浇铸产物，未匹配时保留原产物。

### 配方与回归测试

编辑 [金属及形态定义](gradle/foundry.json) 后运行 `./gradlew generateFoundryRecipes`。每种金属依次指定温度和形态列表，每种形态依次指定标签模板和毫桶数。删除定义时同步移除对应的旧配方文件。`./gradlew build` 会检查文件是否一致。新增熔液仍需在 Java 中注册。

- `./gradlew -I tests/part-production.init.gradle runProductionChecks` 检查工具装配、强化、浇铸和大型冶炼炉。
- `./gradlew -I tests/foundry/smoke.gradle runFoundrySmoke` 运行隔离的服务端测试，加 `-PwithoutJei` 可测试无 JEI 环境。
- `./gradlew -I tests/foundry/smoke.gradle -PtestJade runClient` 启动测试客户端，检查铸模贴图和流体译名后自动退出。
- 测试脚本会加入模拟物品和标签，仅用于测试。正式构建时省略 `-I`。


## 命名空间

模组注册项统一使用 `masterforge` 命名空间。自定义工具材料放在 `data/<pack>/masterforge/tool_material/` 目录下。旧命名空间不再受支持。

## 报告问题

请在 [Issues](https://github.com/WEI-zetao/diversity-MasterForge/issues) 中说明如何复现问题，并附上 Minecraft、NeoForge、MasterForge、DiversityCore 和其他相关模组的版本。

遇到崩溃时，请附上 `logs/latest.log` 和对应的崩溃报告。如果是贴图或界面问题，请附一张截图。

## 许可

项目采用 [MIT 许可证](LICENSE)。第三方素材的许可声明随对应资源保留。

## 金属与数据包材料

每锭金属为 90 mB，每粒 10 mB，每块 810 mB。红石粉单独按 100 mB 计。三锭熔融钴与一锭熔融残骸合成四锭玛玉灵。远古残骸和下界合金碎片各熔出 90 mB 残骸。

充能琥珀金可用一锭金、一锭银与一份红石粉合成，也可用两锭琥珀金与一份红石粉合成。两条配方均产出两锭，分别依赖公共物品标签 `c:ingots/silver` 和 `c:ingots/electrum`。

工具材料的 `traits` 列表使用以下格式。旧版内嵌效果和文本不再支持。

```json
"traits": [
  { "id": "masterforge:energy_capacity", "parts": ["head", "handle"], "level": 1 }
]
```

`parts` 可选 `head`、`handle`、`binding`、`fourth` 或 `all`，按工具组合槽位匹配。等级默认为 1，电容按实际部件累加等级，其他同名属性取最高等级。属性行为在 PackTrait 中定义，语言键为 `trait.<namespace>.<path>.name` 和 `trait.<namespace>.<path>.description`。每级电容储存 10,000 FE，每点耐久优先扣除 50 FE。可通过 NeoForge 能量接口或潜行使用工具点击供能方块充电。
