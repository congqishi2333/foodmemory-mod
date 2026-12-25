# Food Memory（过往的记忆）

一个用于 **Minecraft 1.21.1 + NeoForge** 的附属小模组，配合 **Spice of Life: Onion (SOL Onion)** 使用。  
它不会直接恢复“进度值/里程碑快照”，而是把记录下来的食物重新补回 SOL Onion 的食物记录，从而恢复多样性（里程碑会按 SOL Onion 的正常规则自然重新生效）。

## 功能

- 新增物品：
  - **金羽毛**（`foodmemory:golden_feather`）：工具物品，不消耗
  - **过往的记忆**（`foodmemory:past_memory`）：消耗型物品，使用后补回食物记录
- 记录食物：
  - **右手**拿金羽毛，**左手**拿消耗品（默认：纸）
  - 对书架**潜行右键**（支持书架/雕纹书架/可提供附魔能量的书架方块标签）
  - 会**一次性消耗副手整组消耗品**
  - 按“每个消耗品记录 X 个食物槽位”记录最近吃过的食物（默认 `X=1`）
  - 生成一个“过往的记忆”，默认**不清空**玩家现有食物记录
- 使用记忆：
  - 手持“过往的记忆”**潜行右键**使用
  - 默认只补回玩家当前**未记录**的食物（已记录的跳过）
  - 补回后会刷新 SOL Onion 的多样性/增益并同步到客户端
  - 若没有可补回的食物，提示：`这些食物你记忆犹新`（且不消耗）

## 配方

- 金羽毛（无序合成）：`末影珍珠 + 7 金粒 + 羽毛`

## 配置（Common）

首次运行后生成 `config/foodmemory-common.toml`：

- `recording.consumeItemId`：记录时消耗的副手物品 ID（默认 `"minecraft:paper"`）
- `recording.foodsPerConsume`：每个消耗品记录多少个食物槽位（默认 `1`）
- `recording.clearPlayerRecordOnCreate`：生成记忆时是否清空玩家现有 SOL Onion 食物记录（默认 `false`）
- `restore.onlyAddMissingFoods`：使用记忆时是否只补回未记录食物（默认 `true`）

## 依赖 / 环境

- Minecraft `1.21.1`
- NeoForge `21.1+`
- [Spice of Life: Onion](https://modrinth.com/mod/spice-of-life-onion)（必需）
- Java `21`（开发构建）

## 本地构建

```powershell
$env:JAVA_HOME="D:\jdk-21.0.10"
$env:Path="D:\jdk-21.0.10\bin;"+$env:Path
.\gradlew build
```

（如果没有 wrapper，可使用本地 Gradle 8.10.2 构建）

构建产物：`build/libs/foodmemory-1.0.0.jar`

## 说明

- “食物是否已记录”的判定与 SOL Onion 的判定一致（同物品 + 同多样性值视为同一记录）。
- 这个模组用于手动留存/恢复食物多样性；如果你希望 SOL Onion 原生死亡不清空记录，请在 `config/solonion.json` 中将 `resetOnDeath` 设为 `false`（需在游戏关闭时修改）。
