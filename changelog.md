# MasterForge 更新日志

## 0.52.0（Minecraft 26.3）
### 破坏性变更

- 移除 `tinkers2` 注册别名和旧资源 ID 的自动转换。仍使用旧 ID 的存档、命令、配方和资源包需要将对应引用改为 `masterforge`。
- 工具材料只从 `data/<pack>/masterforge/tool_material/` 加载。使用旧目录的数据包需要迁移材料定义。

### 工坊指南

- 冶炼炉、焦黑熔炉和储罐的搭建页改用三维方块预览，支持四向旋转、逐层查看和材料计数。
- 工坊指南使用独立物品和手册 ID `masterforge:workshop_guide`，合成、首次发放和创造模式使用同一物品。页面、目录和导航栏改用暗金色主题。

## JEI

- 移除了合金配方中的多余文字，现在能直观看出原料比例。

### 代码重构

- 依赖 DiversityCore 0.3.2 或更高的兼容版本，使用 Chroma 处理工具部件与强化镶嵌的混色，并缓存材质的固定色阶。内置材质和自动生成的调色板根据基础色调整阴影色相与高光，低饱和度材质的偏色更弱。
- 参照 DiversityCore 的包结构，将方块、物品、流体、实体、菜单等注册声明从 `MasterForge` 主类拆分到 `community.masterforge.registry`，由 `ModRegistries` 统一初始化并绑定事件总线。工具创建和属性更新移至 `ToolStacks`。
- 使用 DiversityCore 的 `RecipeRegistry` 统一注册合金、熔炼、晾干和浇铸配方的类型及序列化器，并处理客户端同步。
- 方块物品沿用对应方块的注册 ID，数据组件使用 NeoForge 的专用注册接口，减少重复声明。
- 更新已弃用的 API 调用，清理无用导入和局部变量，处理 VS Code 报告的 61 条 Java 警告。
