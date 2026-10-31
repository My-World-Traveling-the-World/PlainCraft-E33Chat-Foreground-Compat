# RECOVERY —— plaincraft-e33chat-foreground-compat（E33Chat 前景渲染兼容） 源码恢复记录

本工程由**客户端已部署 jar 反编译**恢复而来。原始源码已彻底丢失（工作区内不存在同名工程），
本目录是唯一可编译的源码形态。

## 1. 来源

| 项 | 值 |
| --- | --- |
| 部署 jar | `plaincraft-e33chat-foreground-compat-1.0.3-e33chat24x.jar` |
| 完整路径 | `D:\minecraft\Plain Craft Launcher 2\.minecraft\versions\【云游四海】WAYFARING\mods\plaincraft-e33chat-foreground-compat-1.0.3-e33chat24x.jar` |
| 字节数 | 3451 |
| SHA-256 | `a5d055da0fb8f28114744f3de3b17f301385fc850e42936749050579d3b7e4b2` |
| mod id | 见 `src/main/resources/fabric.mod.json` |

> 硬约束：恢复过程**只读**客户端 mods 目录，未修改、未替换、未部署任何 jar。

## 2. 映射与工具链（为什么源码里是 class_XXXX）

部署 jar 是 **intermediary 命名**（`net/minecraft/class_525`、`method_XXXX`），
所以流水线刻意**不做 remap**：

- 反编译：`vineflower-1.10.1.jar`，`-e=<实例>/client-intermediary.jar` 作为库 classpath；
- 源码因此保留 `class_XXXX` / `method_XXXX` 中间名；
- 编译：`mappings "net.fabricmc:intermediary:1.21.1:v2"` —— 中间名在 intermediary 映射下就是合法标识符，
  **源码一处都不用改**。若改用 officialMojangMappings，反编译产物里上千处中间名要全部改写。

工具链版本（全部取自本机 gradle 缓存，离线）：

| 组件 | 版本 |
| --- | --- |
| fabric-loom | 1.16.3 |
| gradle wrapper | 9.4.1 |
| mappings | `net.fabricmc:intermediary:1.21.1:v2` |
| 反编译器 | vineflower 1.10.1 |
| JDK | 21 |

## 3. 验收

构建命令（离线、干净构建）：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
.\gradlew.bat clean build -x test --offline --console=plain
```

| 项 | 部署件 | 本工程产物 |
| --- | --- | --- |
| 文件 | plaincraft-e33chat-foreground-compat-1.0.3-e33chat24x.jar | plaincraft-e33chat-foreground-compat-1.0.3-e33chat24x.jar |
| 字节数 | 3451 | 3838 |
| class 数 | 1 | 1 |
| SHA-256 | `a5d055da0fb8f28114744f3de3b17f301385fc850e42936749050579d3b7e4b2` | `16f800eef9d7c12fb185c87a2cedb5ecbb5773bf16f4d06501143f0c70310e65` |

class 数 1:1 一致、非 class 资源件与部署件逐字节相同；唯一差异是
`META-INF/MANIFEST.MF`（loom 生成的 415 B vs 部署件 66 B）与重新编译后的 class 调试信息。
部署件 manifest 只有 `Manifest-Version: 1.0` + `Created-By: 25.0.3`，说明原始构建是
javac+jar 手工打的包，不是 loom 产物；本工程用标准 loom 流程构建，manifest 多出
`Fabric-Loom-*` / `Fabric-Mapping-Namespace: intermediary` 等属性，属预期差异。
1 个类 `E33ChatForegroundMixin`：`@Mixin(targets = "com.niuqu.chatbubble.ChatBubbleScreen", remap = false)`，
`@Redirect` 命中 `method_25394(Lnet/minecraft/class_332;IIF)V`（`Screen.render`，intermediary 名）。
因为目标是字符串 + 反射，源码不需要 e33chat / smoothgui 的类在编译期可见，
**不需要任何上游 jar 作编译依赖**，反编译产物一次编译通过，没有手工改写。

`mod_version` 与部署件对齐为 `1.0.3-e33chat24x`，产物文件名与部署件同名。

**已知差异（已核对无功能影响）**：`@Mixin(targets=...)` 的点分形式被 loom `remapJar`
归一化成斜杠形式（`com.niuqu.chatbubble.ChatBubbleScreen` → `com/niuqu/chatbubble/ChatBubbleScreen`），
Mixin 的 `MixinInfo` 解析时会做同样的 `.`→`/` 归一化，等价；`@Redirect` 的
`method_25394(Lnet/minecraft/class_332;IIF)V` 描述符（映射内的类）与部署件完全一致。

## 4. 复现步骤

1. 从客户端 mods 目录**只读**取出部署 jar（路径见上表）。
2. 解包，`*.class` 与 `META-INF/` 之外的全部资源按字节原样拷进 `src/main/resources`。
3. 用 vineflower 反编译 class（库 classpath 用实例的 `client-intermediary.jar`）到 `src/main/java`。
4. 按本文件的 `build.gradle`（loom 1.16.3 + intermediary 映射）离线构建。
5. 与部署件做 class 数 / 字节数 / 关键资源 SHA-256 对账。

## 5. 踩过的坑

通用坑（11 个恢复工程共用）：

- **用 officialMojangMappings 会需要改上千处中间名**：反编译产物里是 `class_XXXX`，
  只有 intermediary 映射能直接编译。
- **loom 版本**：`1.7-SNAPSHOT` 在配置阶段报
  `Could not create an instance of type LoomGradleExtensionImpl`，必须 `1.16.3`。
- **wrapper 版本**：gradle `9.4.1` 本地缓存有发行版，配 loom 1.16.3 可通过配置阶段。
- **jar 路径含 `[ ]`**：PowerShell 的 `Test-Path` / `Get-Item` 会当成通配符，
  必须用 `-LiteralPath`，否则报 `jar not found` 截断路径。
- **资源不要做 expand**：`processResources` 里对 `fabric.mod.json` 做 `expand`
  会改写字节；这些 mod 的 json 里没有占位符，原样拷贝才能与部署件 SHA 对齐。
- 反编译输出的“多余强转”（`(Object)` / `(class_XXX)`）要**按方法名精确剥**，
  不能全局删——日志调用的 varargs 强转是必需的。