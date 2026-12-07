# Beadwork（拼豆工艺）

[English](README.en.md) | **简体中文**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green?style=flat-square)
![Fabric](https://img.shields.io/badge/Fabric-0.15%2B-blue?style=flat-square)
![Forge](https://img.shields.io/badge/Forge-47.x-orange?style=flat-square)
![Java](https://img.shields.io/badge/Java-17-red?style=flat-square)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

Beadwork 是一个基于 Architectury 的 Minecraft 1.20.1 拼豆模组，同时支持 **Fabric** 和 **Forge**。

在拼豆板上绘制像素图案，把作品烧制成型，再挂到武器、工具或护甲上，用一根带物理效果的线让它随动作摆动。

## 目录

- [功能特性](#功能特性)
- [环境要求](#环境要求)
- [安装](#安装)
- [构建](#构建)
- [开发运行](#开发运行)
- [项目结构](#项目结构)
- [玩法简介](#玩法简介)
- [常见问题](#常见问题)
- [许可证](#许可证)
- [作者与致谢](#作者与致谢)

## 功能特性

- **80 种豆子颜色**：16 种基础色，每种 5 个明暗色阶
- **未烧制 / 烧制豆子**：未烧制豆子可在飘色坊调色，再烧制成成品豆子
- **拼豆板**：16×16、32×32、48×48、64×64、128×128 五种尺寸
- **拼豆工作台**：调色板、镊子、豆针、参考图导入、无限豆子袋
- **飘色坊**：白染料提亮、黑染料变暗，每次消耗 1 个染料
- **作品挂件**：通过锻造台把作品挂到武器、工具或护甲上
- **真实绳索效果**：作品会随角色移动、转身、走路而摆动，并与物品、玩家身体和世界方块碰撞
- **挂件编辑**：在锻造台界面拖动坐标轴，调整起点/作品的位置、旋转和大小
- **创造模式标签页**：所有物品都在“拼豆工艺 / Beadwork”标签页中

## 环境要求

| 项目 | 要求 |
| --- | --- |
| Minecraft | 1.20.1 |
| Java | 17 |
| Fabric | Fabric Loader 0.15+ 与 Fabric API |
| Forge | Forge 47.x |
| Architectury API | 已内嵌，无需单独安装 |

## 安装

### Fabric

1. 安装 Minecraft 1.20.1 和 Fabric Loader 0.15+。
2. 安装 **Fabric API**。
3. 将 `beadwork-fabric-1.0.0.jar` 放入 `mods` 文件夹。

### Forge

1. 安装 Minecraft 1.20.1 和 Forge 47.x。
2. 将 `beadwork-forge-1.0.0.jar` 放入 `mods` 文件夹。

> **不要额外安装 Architectury API。** 本模组的 jar 已经内嵌 Architectury；如果再放入独立的 `architectury-forge-*.jar`，Forge 可能因为重复的 API 而启动失败。

### 服务端

- Forge 服务端：放入 `beadwork-forge-1.0.0.jar`。
- Fabric 服务端：放入 `beadwork-fabric-1.0.0.jar` 和 **Fabric API**。

## 构建

需要 JDK 17。

```bash
# Windows
gradlew.bat clean build

# Linux / macOS
./gradlew clean build
```

构建产物：

| 平台 | 文件 |
| --- | --- |
| Fabric | `fabric/build/libs/beadwork-fabric-1.0.0.jar` |
| Forge | `forge/build/libs/beadwork-forge-1.0.0.jar` |

只分发上面两个主 jar；`-dev-shadow` 和 `-sources` 不需要给玩家。

> 如果更换了电脑，请把 `gradle.properties` 里的 `org.gradle.java.home` 改成你本机 JDK 17 的路径，或删除该项。

## 开发运行

```bash
# 开发客户端
run-fabric.bat
run-forge.bat

# 或使用 Gradle
./gradlew :fabric:runClient
./gradlew :forge:runClient
```

Forge 开发客户端默认用户名是 `Player1`；Fabric 的用户名由 `gradle.properties` 中的 `minecraft_username` 控制。

## 项目结构

```text
common/  共享代码（方块、物品、菜单、配方、客户端渲染与挂件物理）
fabric/  Fabric 入口与资源
forge/   Forge 入口与资源
```

## 玩法简介

### 1. 制作豆子

- 用粘土球和染料合成未烧制豆子。
- 把未烧制豆子放入熔炉，烧制成成品豆子。

### 2. 拼豆

- 用木棍和上一级拼豆板合成更大的拼豆板。
- 把拼豆板放进拼豆工作台，选择颜色，用镊子或豆针摆放豆子。
- 工作台支持导入 `bead_images` 文件夹中的 png/jpg 参考图；可以平移、缩放、拉伸，并显示最近的色号。
- 完成后点击“完成”生成作品。

### 3. 飘色坊

- 6 个输入槽 + 6 个输出槽 + 1 个染料槽。
- 白染料：把未烧制豆子提亮一个色阶。
- 黑染料：把未烧制豆子变暗一个色阶。
- 每次处理一组豆子，消耗 1 个染料。

### 4. 作品挂件

- 在锻造台中使用：**作品 + 装备 + 线 / 粘液球**。
- 线：作品会悬挂并摆动，支持与装备、玩家身体、世界方块碰撞。
- 粘液球：作品固定在装备上。
- 在锻造台界面里可以切换“起点 / 作品”和“位置 / 旋转 / 缩放”，拖动坐标轴实时调整。
- 取下：把带挂件的装备单独放进合成栏，会返回原装备和作品。

### 5. 创造模式

创造模式物品栏中新增“拼豆工艺 / Beadwork”标签页，包含全部拼豆相关物品；也可以直接在该标签页中搜索。

## 常见问题

**创造模式搜索不到物品？**

请切到“拼豆工艺 / Beadwork”标签页。Minecraft 1.20.1 的创造搜索只会索引已经加入创造标签页的物品。

**Forge 启动时提示 `Can't get event bus for mod 'beadwork'`？**

请不要安装独立的 Architectury API。删除 `mods/architectury-forge-*.jar`，只保留本模组的 Forge jar。

**128×128 拼豆板看不清？**

128 板在总览中按 1.5 像素/格显示，使用工作台右上角的放大镜进入 16×16 放大视图逐格编辑。

**升级后旧世界内容丢失？**

本模组 id 为 `beadwork`。测试或升级前请备份存档；如果你之前使用过其他 id 的开发版本，请新建世界测试。

## 许可证

本项目使用 MIT 许可证，详见 [LICENSE](LICENSE)。

## 作者与致谢

- 作者：**zky**
- 感谢 Architectury、Fabric、Forge 与 Minecraft 提供的平台和 API。
- 挂件物理与碰撞的实现思路参考了 Brainlayers。

---

本项目与 Mojang Studios / Microsoft 无关。
