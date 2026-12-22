# MasterForge

MasterForge 是一个匠魂风格模组。玩家可以用不同材料制作部件，在工具装配台组合工具、武器和盔甲，并通过冶炼、浇铸和更换部件扩展装备的能力。游戏内手册提供材料属性和词条说明。

## 工坊指南和强化

客户端和服务端都需要安装 DiversityCore 0.3.2 或更高的兼容版本。玩家首次进入时会收到工坊指南（masterforge:workshop_guide），也可以用书和水泥合成。右键打开，搜索、收藏、内嵌配方和阅读记录由 DiversityCore 提供。修改书页或配方后运行 node development/guide.cjs 更新手册。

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
| MasterForge | 0.53.0 |
| Minecraft | 26.3 |
| NeoForge | 26.3.0.103 或更高的兼容版本 |
| Java | 25 |
| 模组 ID | `masterforge` |

## 构建

在仓库根目录运行以下命令。Windows 上可用 `gradlew.bat`。

```sh
./gradlew build
```

构建产物位于 build/libs/。开发时使用 libs/diversitycore-0.3.2.jar，发布包不内嵌依赖。

- `src/main/java/` 包含模组逻辑。
- `src/main/resources/` 包含贴图、模型、语言文件和游戏数据。
- `development/` 包含部件和盔甲的贴图生成脚本。

## 冶炼与浇铸自动化

- 浇铸口基础流速为 12 mB/t。相邻水平面放铜块可升至 24 mB/t，放金块可升至 48 mB/t。
- 浇铸台或浇铸盆的相邻水平面放浮冰或蓝冰，每块分别额外推进 2 或 4 个冷却刻。冷却完成后，下方漏斗可取走成品，留在台上的可复用铸模可继续浇铸。
- Shift 左键点击背包物品可填充整座冶炼炉的空槽，包括当前界面未显示的格子。槽边的感叹号提示缺少可用燃料或温度不足。烈焰血的冶炼速度为岩浆的 1.5 倍，默认优先使用更高温的燃料。
- 冶炼配方通过 `c:dusts/<金属>`、`c:ores/<金属>`、`c:raw_materials/<金属>` 等通用标签兼容其他模组。新增锇、铅、银、镍、锌和钢的熔液，可用锭铸模浇铸。锇与钢分别需要至少 1500 K 和 1450 K。
- 手持流体容器右击排液口或焦黑储罐可存取流体。带液容器优先注入，空容器取液，单次转移量取决于实际容量。Jade 可在排液口显示所连冶炼炉的流体和容量。
- 可重复使用的铸模可堆叠 64 个，黏土铸模可堆叠 16 个。浇铸台一次使用一个铸模，熔液只在型腔里上升。
- 自动化每格放入一件。旧世界中已排队的物品会保留。存档按已占用格子写入索引，首次加载旧格式时自动扫描。
- 左键选中排液金属，右键在排液顺序、数量、名称和液面视图间循环。滚轮浏览列表，双击返回液面。悬停时按 Shift 查看金属块、锭、粒和剩余毫桶数。手持未满容器时，按住 Shift 右击排液口可继续取液。

### 燃料与跨模组配置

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


## 命名空间

模组注册项统一使用 `masterforge` 命名空间。自定义工具材料放在 `data/<pack>/masterforge/tool_material/` 目录下。旧命名空间不再受支持。

## 许可

项目采用 [MIT 许可证](LICENSE)。第三方素材的许可声明随对应资源保留。
