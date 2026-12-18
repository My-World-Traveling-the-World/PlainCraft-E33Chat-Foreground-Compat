<div align="center">

# PlainCraft E33Chat Foreground Compat

**E33Chat 前景渲染与 SmoothGUI 控件兼容补丁（Minecraft 1.21.1 · Fabric）**

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Fabric Loader](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=flat-square)
![Environment Client](https://img.shields.io/badge/Environment-Client-5B9BD5?style=flat-square)
![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00?style=flat-square)
![License 未声明](https://img.shields.io/badge/License-%E6%9C%AA%E5%A3%B0%E6%98%8E-lightgrey?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-E33Chat-Foreground-Compat?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-E33Chat-Foreground-Compat/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-E33Chat-Foreground-Compat?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-E33Chat-Foreground-Compat/issues)

</div>

## 解决的问题

当 **E33Chat**（`2.4.x`）与 **SmoothGUI**（`2.0.1`）同时安装时，外部注入到界面的原版按钮控件（`net.minecraft.class_4185` / `Button`）会进入 `ChatBubbleScreen` 的前景渲染通道，导致界面前景层级出现不应渲染的外部按钮控件或视觉冲突。

本补丁将外部注入的原版按钮控件排除在 E33Chat 的前景渲染阶段之外，保留 E33Chat 自有控件的正常绘制。

## 目标模组与运行端

| 项 | 值 |
| --- | --- |
| 模组 ID | `plaincraft_e33chat_foreground_compat` |
| 当前版本 | `1.0.3-e33chat24x` |
| 目标上游模组 | `e33chat`（`>=2.4.0 <2.5.0`）、`smoothgui`（`2.0.1`） |
| 运行端（`environment`） | `client`（仅客户端） |
| 许可证 | 未在 `fabric.mod.json` 中声明 |

## 实现机制

通过纯客户端 Mixin（`E33ChatForegroundMixin`，`@Mixin(targets = "com.niuqu.chatbubble.ChatBubbleScreen", remap = false)`）实现：

1. 使用 `@Redirect` 拦截 `ChatBubbleScreen.method_25394(GuiGraphics, int, int, float)`（`Screen.render`）内部对 `Renderable.render`（`net.minecraft.class_4068.method_25394`）的调用。
2. 检查待渲染控件的运行时类名：若为 `net.minecraft.class_4185`（原版 `Button`），则直接跳过，不参与 E33Chat 前景渲染。
3. 其余控件通过 `ConcurrentHashMap<Class<?>, Method>` 缓存并反射调用其 `method_25394(GuiGraphics, int, int, float)` 完成正常绘制。

> [!NOTE]
> 本工程由已部署 JAR 反编译恢复而来，采用 `net.fabricmc:intermediary:1.21.1:v2` 映射与 `-proc:none` 编译，编译期无需引入 E33Chat 或 SmoothGUI 上游 JAR。源码恢复与校验细节见 [RECOVERY.md](RECOVERY.md)。

```mermaid
flowchart LR
    A["ChatBubbleScreen.render (method_25394)"] --> B["E33ChatForegroundMixin 拦截 Renderable.render"]
    B -->|"控件为 net.minecraft.class_4185"| C["跳过前景绘制"]
    B -->|"其他 E33Chat 控件"| D["查询缓存并反射调用 method_25394"]
```

## 依赖关系

- `fabricloader`: `>=0.16.0`
- `minecraft`: `1.21.1`
- `smoothgui`: `2.0.1`
- `e33chat`: `>=2.4.0 <2.5.0`

## 构建方式

环境要求：JDK 21，Gradle Wrapper（9.4.1），使用 `intermediary` 映射构建（编译期无需上游 JAR）：

```powershell
.\gradlew.bat clean build -x test --offline --console=plain
```

如需联网解析缓存依赖，可移除 `--offline`。构建产物输出至 `build/libs/`。

## 整合包当前状态

- 作为整合包客户端兼容补丁启用，与 `e33chat 2.4.x` 及 `smoothgui 2.0.1` 配套使用。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
