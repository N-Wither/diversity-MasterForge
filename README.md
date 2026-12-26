# MasterForge

MasterForge 是一个受 [Tinkers’ Construct](https://github.com/SlimeKnights/TinkersConstruct) 启发的 Minecraft 模组。工具、武器和盔甲都由部件组装而成，每个部件可以选用不同的材料。你可以在零件制作台上做出木柄、石镐头和绑定结，拿到装配台上拼成一把镐。等有了冶炼炉，再给它换个金属镐头。工具用坏了可以修，想要精准采集也可以直接在锻造台上强化。

## 文档

初次进入世界时会收到一本《工坊指南》。点书里的物品就能查配方。仓库里的[图文指南](docs/workshop.md)介绍了工具装配、浇铸和强化。

有关自定义材料、冶炼配方和资源包的说明，见[开发与配置](docs/workshop.md#开发与配置)。

## 从源码构建

当前分支适用于 Minecraft 26.3，使用 Java 25 和 NeoForge 26.3.0.103。客户端和服务端都需要安装 [DiversityCore](https://github.com/N-Wither/diversitycore) 0.3.2 或更高的兼容版本。

- 使用 JDK 25 将仓库根目录作为 Gradle 项目导入 IDE。
- 运行 `./gradlew runClient` 启动开发客户端。
- 运行 `./gradlew build` 构建模组。生成的 JAR 位于 `build/libs/`。

Windows 下可用 `.\gradlew.bat` 代替 `./gradlew`。

## 报告问题

请在 [Issues](https://github.com/WEI-zetao/diversity-MasterForge/issues) 中说明如何复现问题，并附上 Minecraft、NeoForge、MasterForge、DiversityCore 和其他相关模组的版本。

遇到崩溃时，请附上 `logs/latest.log` 和对应的崩溃报告。如果是贴图或界面问题，请附一张截图。

## 许可

MasterForge 采用 [MIT 许可证](LICENSE)。第三方资源的许可见随附声明。
