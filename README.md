<div align="center">

<img src="src/main/resources/assets/masterforge/textures/item/workshop_guide.png" width="48" alt="工坊指南">

# MasterForge

**从一把石镐开始，建一座能铸造整套装备的工坊。**

![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-487344) ![NeoForge 26.3.0.103+](https://img.shields.io/badge/NeoForge-26.3.0.103%2B-b55224) ![Java 25](https://img.shields.io/badge/Java-25-345975) [![DiversityCore 0.3.2+](https://img.shields.io/badge/DiversityCore-0.3.2%2B-654b89)](https://github.com/N-Wither/diversitycore)

[安装](#安装) · [第一把镐](#第一把镐) · [冶炼与浇铸](#冶炼与浇铸) · [强化与扩槽](#强化与扩槽) · [开发与配置](#开发与配置)

</div>

MasterForge 是一款匠魂风格的 Minecraft 模组。你可以给石镐装上木柄，等冶炼炉点火后再换上钴镐头。镐头决定能挖什么，手柄影响整把镐的耐久，绑定件也能带来自己的材料特性。换掉哪个部件，成品上对应的颜色就会跟着变。

同一座工坊还能制作大锤、劈刀、弓弩和盔甲。去史莱姆岛找天空史莱姆，或到末地寻找末影史莱姆，带回的材料也能用在装备上。

## 安装

使用 **Minecraft 26.3、Java 25 和 NeoForge 26.3.0.103 或更高的兼容版本**。将 MasterForge 和 [DiversityCore](https://github.com/N-Wither/diversitycore) **0.3.2 或更高的兼容版本**一起放进 `mods/`。联机时，客户端和服务端都需要这两个模组。

首次进入世界会收到**《工坊指南》**。右键打开，点击书中的物品图标查看配方，按 Esc 返回原页。下次打开会接着上次的位置阅读。书丢了，用一本书和一份水泥无序合成即可。

## 第一把镐

把三张工作台挨着摆好，就能用界面上方的标签来回切换。

| 工作台 | 放入什么 | 取出什么 |
| --- | --- | --- |
| 模具台 | 空白模板，依次选中三种图样 | 镐头模板、手柄模板、绑定结模板 |
| 零件制作台 | 用石料做镐头和绑定结，用木材做手柄 | 石镐头、木工具手柄、石绑定结。模板可以重复使用 |
| 工具装配台 | 在左侧选中镐，按槽位提示放入三个部件 | 一把可以修理和更换部件的镐 |

**为什么给石镐配木柄？** 石头做镐头有 120 点基础耐久，做手柄却只有 ×0.5 的耐久倍率，还要扣掉 50 点耐久。木柄的倍率是 ×1，另加 25 点耐久。打开指南的材料目录，按部件对照数值，就能看出一块材料最适合用在哪里。

## 冶炼与浇铸

<p align="center">
  <img src="src/main/resources/assets/masterforge/textures/item/seared_brick.png" width="36" alt="焦黑砖">　　
  <img src="src/main/resources/assets/masterforge/textures/item/blank_gold_cast.png" width="36" alt="金铸模">　　
  <img src="src/main/resources/assets/masterforge/textures/item/workshop_molds/head_cast.png" width="36" alt="镐头金铸模">　　
  <img src="src/main/resources/assets/masterforge/textures/item/cobalt_ingot.png" width="36" alt="钴锭">　
  <img src="src/main/resources/assets/masterforge/textures/item/manyullyn_ingot.png" width="36" alt="玛玉灵锭">
</p>

1. **搭炉。** 用焦黑砖块铺满底板，围好炉墙，内部留空。把控制器、焦黑储罐和排液口装在墙上，给储罐加入岩浆。在排液口外侧装上浇铸口，正下方放浇铸台。
2. **翻模。** 另做一个石镐头放在台上，选中熔融金，打开浇铸口。冷却后石镐头会被消耗，留下可重复使用的镐头金铸模。
3. **浇铸。** 把铸模留在台上，切换到要用的熔融金属，再浇一次。等金属冷却，取走新镐头，回到装配台给旧镐换上。

| 想做什么 | 操作 |
| --- | --- |
| 一次装满大炉子 | 按住 Shift 左击背包里的原料，当前看不到的空槽也会填入 |
| 排查槽边的感叹号 | 检查燃料余量和熔点。钢需要 1450 K，锇需要 1500 K |
| 从混合熔液中选一种 | 左击选中要排出的金属。悬停时按住 Shift，查看能浇出多少块、锭和粒 |
| 用大容量容器取液 | 手持空容器右击排液口。容器已装了一部分时，按住 Shift 右击继续取液 |
| 提高浇铸速度 | 在浇铸口同一高度紧邻放置铜块或金块，流速从 12 mB/t 提至 24 或 48 mB/t |
| 连续生产 | 在浇铸台或浇铸盆侧面放浮冰或蓝冰加快冷却，下方用漏斗收走成品 |

## 强化与扩槽

打开工具锻造台，选中左上角的**修理与强化**，把工具或盔甲放进中央金框，材料放在周围。右侧信息栏会提示缺少哪种槽位。即使所有槽都已占用，仍然可以扩槽。

| 每次消耗 | 效果 | 每件装备上限 |
| --- | --- | --- |
| 回响碎片 ×1 | 增加 1 个强化槽 | 2 次 |
| 龙息 ×1 | 增加 1 个能力槽 | 1 次 |
| 海洋之心 ×1 | 占用 1 个能力槽，赋予深海呼吸 | 1 次 |

准备下海时，可以把海洋之心装在盔甲上，腾出主手自由切换工具。装在工具上时，需要主手持有这件工具才能在水下呼吸。

## 开发与配置

用 JDK 25 在仓库根目录执行 `./gradlew build`，Windows 可用 `.\gradlew.bat build`。构建产物位于 `build/libs/`。开发环境从 `libs/` 加载 DiversityCore，发布的模组 JAR 需要单独配齐该依赖。

修改[手册章节](src/main/resources/assets/masterforge/books/workshop/)或合成配方后，执行 `node development/guide.cjs` 重新生成书页。自定义工具材料放在 `data/<pack>/masterforge/tool_material/`，注册命名空间为 `masterforge`。

<details>
<summary>冶炼炉参数、跨模组金属与回归测试</summary>

冶炼炉通过 `c:dusts/<金属>`、`c:ores/<金属>` 和 `c:raw_materials/<金属>` 等标签识别兼容原料。Jade 可在排液口显示炉内流体和容量。

- 烈焰血的冶炼速度为岩浆的 1.5 倍。右击流体显示区可切换排液顺序、数量、名称和液面视图，双击返回液面。
- 可复用铸模每组 64 个，黏土铸模每组 16 个。每块相邻的浮冰或蓝冰每刻分别额外推进 2 或 4 个冷却刻。
- 自动化进料每格放入一件。旧世界中已排队的物品会保留，首次加载旧格式时自动扫描已占用的格子。

点击控制器燃料条可在跟随配置、高速、经济和指定燃料之间切换。每座炉子单独保存选择。

| 配置项 | 作用 |
| --- | --- |
| `fuelMode` | `FAST` 优先最高温度，`ECONOMY` 优先满足当前批次的最低温度，`FIXED` 限制新消耗的燃料 |
| `fixedFuel` | 指定流体注册名，默认 `minecraft:lava` |
| `extraFuels` | 逗号分隔的 `modid:fluid=2000` 条目，支持 1301 至 10000 K，速度随温度升高逐渐接近 3 倍 |
| `preferredMetalNamespaces` | 按逗号分隔的模组 ID 顺序从通用锭标签选择浇铸产物，未匹配时保留原产物 |

### 配方与回归测试

编辑 [金属及形态定义](gradle/foundry.json) 后运行 `./gradlew generateFoundryRecipes`。每种金属依次指定温度和形态列表，每种形态依次指定标签模板和毫桶数。删除定义时同步移除对应的旧配方文件。`./gradlew build` 会检查文件是否一致。新增熔液仍需在 Java 中注册。

- `./gradlew -I tests/foundry/smoke.gradle runFoundrySmoke` 运行隔离的服务端测试，加 `-PwithoutJei` 可测试无 JEI 环境。
- `./gradlew -I tests/foundry/smoke.gradle -PtestJade runClient` 启动测试客户端，检查铸模贴图和流体译名后自动退出。
- 测试脚本会加入模拟物品和标签，仅用于测试。正式构建时省略 `-I`。

</details>

<details>
<summary>切换资源包、制作部件贴图与校验模型</summary>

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

</details>

## 许可

项目采用 [MIT 许可证](LICENSE)。第三方素材的许可声明随对应资源保留。
