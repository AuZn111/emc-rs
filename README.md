# EMC × Refined Storage

> **AI 创作声明 / AI-Created**
>
> 本模组的代码、功能设计、文档与封面均由 **AI 创作并实现**。
> This mod, including its code, feature design, documentation and cover art, was **created and implemented by AI**.

一个面向 **Minecraft 1.20.1 / Forge** 的 **等价交换（ProjectE）× 精致存储（Refined Storage）** 联动模组。

- Mod ID：`emc_rs`
- 当前版本：`3.6.2`
- 前置：ProjectE `1.20.1-PE1.0.1`、Forge `47.x`
- 网络联动：Refined Storage `1.12.4` 或 Beyond Dimensions（超越维度）`0.7.27+`（0.7.30 已验证）至少安装一个
- 许可证：MIT
- 下载：[GitHub Releases](https://github.com/AuZn111/emc-rs/releases)
- 单人使用优化；无需额外方块。

![封面](docs/cover.png)

---

## 功能

### 1. 存入网络 → 自动转 EMC

- RS 网络中任何插入路径（终端 Shift 点击、导入器、接口等）都会优先经过自动回收存储。
- 有 ProjectE 回收价值的物品会立即转化为 **网络主人** 的 EMC。
- 没有 EMC 价值、回收价值为 0、或位于 **sell 黑名单** 的物品会正常进入 RS 存储。
- 第一次回收某物品会自动学习它。

> ⚠️ 默认 `sell` 黑名单为空，因此普通的有 EMC 价值物品一进网络就会变成 EMC。
> **带 NBT 的物品（附魔、耐久、药水、自定义 NBT）默认不会被自动回收**，会正常进入 RS 存储。
> 想正常存储的普通机器、存储盘、工具等，也可以加入 `sell` 黑名单。

### 附魔 / NBT 与无 EMC 物品

- 附魔、带耐久、药水、自定义 NBT 的物品默认**不会**被自动转成 EMC，附魔和 NBT 会原样保留在 RS 存储中。
- 真正没有 ProjectE EMC 价值的物品永远不会被消耗，会交给普通 RS 存储。
- 如果网络里没有可用的存储盘/存储块（或空间已满），无 EMC 物品会弹回背包；虚拟 EMC 存储本身不存储真实物品。
- 如果你想强制自动回收带 NBT 的物品，可在配置中设置 `[automation] sellNbtItems = true`；这会丢失附魔/耐久等 NBT，不建议。

### 2. 从终端取出 → 自动扣 EMC

- RS 终端里显示主人已学习、有 EMC 价值、且不在 `buy` 黑名单中的物品。
- 取出时先消耗网络真实库存；真实库存不足才按 EMC 价值扣主人 EMC。
- `buy` 黑名单里的物品不会出现在虚拟 EMC 商店，但真实库存仍可正常取出。

### 3. 进度门槛：转化桌 / 便携转化桌

- **未获得转化桌或便携转化桌（Transmutation Tablet）时，EMC 取出完全锁定**：
  - RS 终端不会显示 EMC 可购买物品；
  - 不能用 EMC 兑换/取出任何物品；
  - 默认情况下，存入只**记录知识**并把物品正常存进 RS，**不产生 EMC**。
- 获得过以下任意一项后，该玩家**永久解锁**：
  - 背包里有转化桌或便携转化桌；
  - 放置过转化桌方块；
  - 已完成 ProjectE 对应进度。
- 解锁按玩家 UUID 记录，之后放置/丢失桌子不会重新锁定。

#### 学习栏：直接打开转化桌学习界面（3.5.1）

- RS 终端左侧功能栏新增 **“学习栏”** 按钮。
- 点击直接打开 **ProjectE 原版转化桌界面**：
  - 左侧 8 格输入圈（学习区）
  - 右侧已学习物品输出
  - EMC 显示与搜索/翻页
- 与截图中的转化桌左侧红圈界面一致。
- 需要玩家已经获得转化桌/便携转化桌解锁；未解锁会提示。
- **RS 合成终端手动合成（含 Shift 连续合成）取产物时，会自动记录一次产物知识**；不额外消耗产物、不给 EMC。
- 自动合成任务不经过玩家，不会触发该学习。
- 3.5.0 的“自制物品列表 + 记录光标”界面已移除，改为直接复用转化桌界面。

#### 获得桌子后自动补结算旧库存（3.4.0）

- 玩家首次获得转化桌/便携转化桌并解锁时，会扫描该网络的**真实库存**，把符合条件的已存物品**一次性转成 EMC**。
- 默认 `convertExistingStock = true`。
- 跳过：
  - `sell` 黑名单物品
  - 带 NBT 的物品（附魔/耐久/药水/自定义 NBT）
  - 没有 EMC 价值的物品
  - 转化桌/便携转化桌本身
  - 虚拟 EMC 商品（只处理真实库存）
- 每个网络/主人只补结算一次；重复 tick 不会重复扣物品。重启后重新扫描也是幂等的，已转换的物品不会再次产生 EMC。

### 超越维度兼容（可选，3.6.0 起）

- 安装 **Beyond Dimensions（超越维度）** 后，BD 的维度网络也会接入同一套 EMC 规则；不安装 BD 时模组照常工作。
- 只安装 BD、不安装 Refined Storage 也能使用本模组的 BD 网络联动。
- **存入 BD 网络**：符合条件的物品会自动转为网络主人的 EMC，规则与 RS 相同（进度门槛、`sell` 黑名单、NBT 保护）。
  - 未获得转化桌/便携转化桌时，默认只记录知识并正常存入 BD 网络，不产生 EMC。
- **BD 终端购买**：BD 终端会显示已学习物品的虚拟 EMC 数量；取出时先消耗 BD 真实库存，不足部分扣 EMC。
- 虚拟数量同样排除 `buy` 黑名单，并在 BD 终端约每秒刷新。
- BD 网络界面右上区域显示当前 **EMC 余额**。
- JEI 配方转移判定会把虚拟 EMC 可购买数量算入库存；缺少材料提示与终端显示一致。
- 首次解锁转化桌门槛时，会扫描玩家所在 BD 网络的真实库存，把符合条件的旧库存一次性结算为 EMC。
- BD 网络的 EMC 主人使用该网络创建者/所有者（`DimensionsNet` owner）；主人离线时不会自动买卖。

### 4. EMC 余额与数量同步

- RS 终端物品栏上方右侧显示金色 **EMC 余额**。
- 虚拟可购买数量每约 1 秒按实时 EMC **增量同步**。
- 数量通过 RS 原生 `GridItemDeltaMessage` 更新，不重建缓存、不改变条目 UUID，因此数量准确的同时也不会出现“点不出来”。

### 5. EMC 侧边按钮

打开方块 RS 终端后，右侧有 EMC 控制按钮：

| 操作 | 效果 |
| --- | --- |
| 普通点击 | 查看状态；首次点击会绑定当前玩家为网络 EMC 主人 |
| Shift + 点击 | 重新绑定 EMC 主人（当前主人或 OP） |
| Ctrl + 点击 | 按终端右侧 4 个过滤槽的物品，回收网络真实库存为 EMC（跳过 sell 黑名单） |

---

## 安装

1. 安装 Minecraft 1.20.1 + Forge 47.x。
2. 将以下文件放入 `mods/`：
   - `emc_rs-3.6.2.jar`
   - `ProjectE-1.20.1-PE1.0.1.jar`
   - 二选一或都装：
     - `refinedstorage-1.12.4.jar`
     - `beyonddimensions-0.7.27.jar` 或更高（0.7.30 已验证）
3. 启动游戏，不需要合成任何新方块。

---

## 使用流程（单人）

1. 正常放置 RS 控制器，接上 RS 终端和存储。
2. 控制器由你放置时，会自动成为该网络的 EMC 主人；如果是命令/结构放置或没有记录，打开方块 RS 终端点一次 EMC 按钮绑定。
3. 打开 RS 终端：已学习物品直接显示；取出时真实库存优先，不足扣 EMC。
4. 往网络放物品：未获得转化桌/便携转化桌时，默认只记录知识并正常存储，不产 EMC；获得后恢复自动转 EMC。
5. 批量回收已有库存：把物品放入终端右侧过滤槽，Ctrl 点击 EMC 按钮。

---

## 黑名单配置

文件：**`config/emc_rs-common.toml`**（首次启动生成）

```toml
[blacklist]
    buy = []
    sell = []

[automation]
    sellNbtItems = false

[progression]
    requireTransmutationTable = true
    convertWithoutTable = false
    convertExistingStock = true

[learning]
    learnOnCraft = true
```

条目支持物品注册名或 `#tag`：

```toml
[blacklist]
buy = [
    "minecraft:bedrock",
    "#minecraft:logs"
]
sell = [
    "refinedstorage:1k_storage_disk",
    "refinedstorage:4k_storage_disk",
    "refinedstorage:16k_storage_disk",
    "refinedstorage:64k_storage_disk",
    "minecraft:netherite_pickaxe"
]
```

- `buy`：不能用 EMC 购买（不进入虚拟商店）。
- `sell`：插入网络时不会被自动转成 EMC，正常存储。
- `automation.sellNbtItems`：默认 `false`；设为 `true` 后带 NBT 的物品也会被自动回收（附魔/耐久会丢失）。
- `progression.requireTransmutationTable`：默认 `true`；未获得转化桌/便携转化桌时锁定 EMC 取出。
- `progression.convertWithoutTable`：默认 `false`；未获得桌子时存入只学习+存储、不产 EMC。设为 `true` 则仍自动转 EMC，但仍不能用 EMC 取出。
- `progression.convertExistingStock`：默认 `true`；首次解锁时一次性结算网络里已存的真实物品。
- `learning.learnOnCraft`：默认 `true`；从 RS 合成终端取产物时记录一次知识。
- 只支持物品 ID / 标签，不支持按 NBT 精确匹配。
- 修改后需要重启游戏/服务器生效。

---

## 重要说明

- **AI 创作**：本模组代码、设计、文档、封面由 AI 创作/实现。
- **单人使用优化**：当前重点是单人流程；多人共享/主人离线逻辑保留但不是优化重点。
- **网络级共享**：一个网络只有一个 EMC 主人（控制器放置者/绑定者）。
- **主人必须在线**：主人离线时终端不显示可购买物品，也不能自动回收。
- **只使用玩家面板上的基础 EMC**：转化桌输入槽或 Klein Star 里的 EMC 不会被读取。
- **自动回收会拦截网络插入**：请先把不想被回收的物品加入 `sell` 黑名单；带 NBT 的物品默认受保护。
- **进度门槛**：未获得转化桌/便携转化桌时不能用 EMC 取出；默认存入只记录知识并正常存储，不产 EMC。
- **旧库存补结算**：首次解锁会一次性把网络真实库存中符合条件的物品转成 EMC；受 sell 黑名单和 NBT 保护限制。
- **学习栏**：左侧学习按钮直接打开 ProjectE 转化桌界面（左侧输入圈）；RS 手动合成取产物自动记录知识。
- **超越维度**：BD 网络共享同一套自动买卖/黑名单/NBT 保护/进度门槛；BD 终端显示虚拟 EMC 库存与 EMC 余额，JEI 配方转移也能识别虚拟 EMC 数量。
- **Refined Storage 不再是强制依赖**：只安装 BD 时模组仍可加载并只启用 BD 联动；只安装 RS 时只启用 RS 联动；两者都装时两者都启用。
- **无 EMC 物品需要真实 RS 存储**：网络里必须有存储盘/存储块且有空间，否则物品会弹回背包。
- **EMC 按钮只加在方块 RS 终端上**；便携/无线终端仍能看到虚拟物品并按 EMC 取出，但没有按钮。
- 只处理物品，不处理流体。
- 只适用于 1.20.1 + RS 1.12.x + ProjectE 1.0.x；不兼容 RS 2.x / 1.21。

---

## 构建

需要 JDK 17。

```bash
./gradlew build
# Windows:
gradlew.bat build
```

开发依赖不随仓库分发，请把以下文件放入 `libs/`：

- `refinedstorage-1.12.4.jar`
- `projecte-1.20.1-PE1.0.1.jar`
- `beyonddimensions-0.7.30.jar`（可选；编译时用于兼容层）

详见 [libs/README.md](libs/README.md)。

产物：`build/libs/emc_rs-3.6.2.jar`。

---

## 实现简述

- Mixin `ItemStorageCacheMixin`：每次 RS 重建物品缓存时注入自动买入/自动卖出存储。
- Mixin `UnifiedStorageMixin`：BD 网络存入自动转 EMC；取出真实库存优先，不足由 EMC 补足。
- Mixin `ClientNetStorageMixin`：BD 终端客户端列表合并真实库存与虚拟 EMC 可购买数量。
- Mixin `RootNetworkNodeMixin`：记录控制器放置者为网络 EMC 主人。
- Mixin `NetworkMixin`：每约 1 秒按实时 EMC / 知识增量更新缓存数量（不重建缓存）。
- `NetworkEmcSellStorage`：INSERT-only、最高优先级，自动把有 EMC 价值的物品转成 EMC。
- `NetworkEmcBuyStorage`：EXTRACT-only、最低优先级，真实库存优先，不足扣 EMC。
- `EmcConfig` / `EmcBlacklist`：`config/emc_rs-common.toml` 的 buy/sell 黑名单。
- 所有 EMC 读写使用 ProjectE 官方 `IKnowledgeProvider` / `IEMCProxy` API。

## 致谢与声明

- 本项目是 **ProjectE** 与 **Refined Storage** 的第三方联动，不隶属于这两个项目。
- 前置模组归各自作者所有；本仓库不包含它们的二进制文件。
- 本模组为 **AI 创作**，使用 MIT 许可证。

## License

MIT
