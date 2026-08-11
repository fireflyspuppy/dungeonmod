# NBT 结构建造指南

## 准备工作

1. 启动 Minecraft 1.21.1 Fabric，确认 dungeonmod 已加载
2. 创建超平坦创造世界（方便建造和结构方块操作）
3. 开启 F3 屏幕，方便看坐标

```
/give @p structure_block
/give @p jigsaw
```

## 方块规范

- **主体**: 石砖 (stone_bricks)、苔石砖 (mossy_stone_bricks)
- **装饰**: 裂石砖 (cracked_stone_bricks)、圆石 (cobblestone)、石砖楼梯/半砖
- **光源**: 火把（稀疏分布，保持低亮度）
- **标记**: 抛光安山岩 (polished_andesite) — 临时用来标 Jigsaw 连接口位置

## Jigsaw 连接口命名规范

所有房间的 Jigsaw 方块统一用以下名字：

| 方向 | Jigsaw Name | 说明 |
|------|------------|------|
| 入口（从上一层来） | `dungeon_in` | 房间的输入口 |
| 出口（去下一段） | `dungeon_out` | 房间的输出口 |
| 楼梯下行 | `stair_down` | 入口 → 楼梯井 |
| 本层开始 | `floor_start` | 楼梯井 → 走廊 |

所有 Target Name 统一填 `dungeon_in`（Jigsaw 匹配合并时匹配同名）。

## Target Pool 对应表

每个房间 NBT 内的 Jigsaw 方块 Target Pool 必须填以下值：

| Jigsaw 所在房间 | Jigsaw 方块 | Target Pool |
|----------------|------------|-------------|
| 入口 | `dungeon_out` | `dungeonmod:ruins/staircase` |
| 楼梯井 | `dungeon_out` | `dungeonmod:ruins/corridor` |
| 走廊 | `dungeon_out` (多分支) | 分支指向 `dungeonmod:ruins/treasure` / `trap` / `puzzle` / `hidden` / `corridor` / `staircase` |
| 宝藏室 | `dungeon_out` | `dungeonmod:ruins/corridor` |
| 陷阱房 | `dungeon_out` | `dungeonmod:ruins/corridor` |
| 谜题房 | `dungeon_out` | `dungeonmod:ruins/corridor` |
| 隐藏房 | `dungeon_out` | `dungeonmod:ruins/corridor` |

## 房间建造规格

### 建造流程（每个房间）

1. 在地面铺好房间（统一定向：入口朝 North -Z）
2. Jigsaw 连接口处放**抛光安山岩**做标记
3. 用结构方块框选整个房间（包含连接口方块）
4. **保存前**把抛光安山岩换成 **Jigsaw 方块**
5. 在 Jigsaw 方块中设置 Target Pool 和 Name
6. 按 SAVE 导出 NBT

### 结构方块设置要点

- **结构名称**: 如 `ruins/entrance/entrance_1`（文件夹路径会自动映射到 `data/dungeonmod/structure/`）
- **相对位置**: 结构方块的坐标 = NBT 的原点
- **包含实体**: 是（保留刷怪笼和宝箱）
- **大小**: 精确框选，不要多留空气

---

### 1. 地表入口 (entrance_1, entrance_2) — 2 个

**尺寸**: 约 7×6×7（宽×高×深），地上部分

**布局**:
- 石砖门廊，2×3 拱门入口
- 内部向下楼梯（石砖楼梯，深 5~6 格）
- 底部连接一个房间大小的空间，放 Jigsaw 方块指向 `staircase`

**Jigsaw 方块**:
- 1 个 `dungeon_in`（不设 Target Pool，作为入口接收点）
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/staircase`，Name: `stair_down`

**变体建议**: entrance_1 完整门廊，entrance_2 破损门廊（部分裂石砖/塌陷）

---

### 2. 楼梯井 (staircase_1, staircase_2, staircase_3) — 3 个

**尺寸**: 约 7×8×5（宽×高×深），向下延伸

**布局**:
- 石砖墙壁 + 3 宽螺旋或直梯向下
- 底部是一个小平台（5×5 左右），供 Jigsaw 连接下一段
- 阶梯深度 6~8 格（下降 1~2 层高度差）

**Jigsaw 方块**:
- 1 个 `dungeon_in`（在顶部，接收来自入口的 stair_down）
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`，Name: `floor_start`

**变体**: 螺旋梯、直梯、破损梯（部分塌陷有缺口）

**注意**: 楼梯井也可以包含低权重的分支——比如另一个通道指向 `dungeonmod:ruins/hidden`

---

### 3. 走廊 (corridor_straight, corridor_t, corridor_cross, corridor_l) — 4 个

**尺寸**: 5×4×长度（宽×高×长）

**布局**:
- 3 格宽走道，石砖墙壁 + 苔石砖点缀
- 天花板 4 格高
- 每端有 Jigsaw 连接口（抛光安山岩标记）
- 少量火把（保持昏暗）

**Jigsaw 方块设置**:

这是最关键的部分——走廊控制整个地城的分支逻辑。

**corridor_straight**（直廊，长约 9~11 格）:
- 1 个 `dungeon_in`（一端）
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`（另一端，延续走廊）
- 侧面可选：额外 1~2 个 `dungeon_out` → 随机指向 `treasure`/`trap`/`puzzle`

**corridor_t**（T 型，主干 + 1 侧枝）:
- 1 个 `dungeon_in`
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`（直行）
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/treasure` 或 `trap` 或 `puzzle`（侧枝）

**corridor_cross**（十字）:
- 1 个 `dungeon_in`
- 2 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`（左右）
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`（前方，但也可以在这里放 staircase 指向下一层）

**corridor_l**（L 拐角）:
- 1 个 `dungeon_in`
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`（拐弯后）

**关键**: 在 T 型和十字走廊的侧枝 Jigsaw 方块上，实际选择哪个 Target Pool 可以通过**在同一个位置放多个 Jigsaw 方块**来实现——Minecraft 会按 Jigsaw 方块的优先级（selection_priority）随机选取。但更方便的做法是让**侧枝统一指向 `corridor` pool**，然后在走廊间的过渡中自然分支。

**简化方案**: 所有走廊的 dungeon_out 统一指向 `dungeonmod:ruins/corridor`。走廊 NBT 内部只在墙壁上开"暗门"（2×1 缺口），缺口处放 Jigsaw 方块指向房间 pool。这样房间是走廊上的"突起"，不是必经之路。

---

### 4. 宝藏室 (treasure_1, treasure_2, treasure_3) — 3 个

**尺寸**: 9×6×9

**布局**:
- 中央或壁龛放宝箱（1~2 个）
- 刷怪笼在房间角落（僵尸/骷髅）
- 宝箱的 LootTable: `dungeonmod:chests/ruins_b1`（B1）/ `ruins_b2`（B2）/ `ruins_b3`（B3）
- 装饰：书架、铁栏杆装饰、地毯

**Jigsaw 方块**:
- 1 个 `dungeon_in`（入口）
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`

**暗格**: 一面墙后藏有 2×1 小凹室（不单独 jigsaw，内嵌在 NBT 里），里面有额外宝箱指向 `ruins_hidden`

**宝箱设置**: 用 NBT 数据模式把宝箱的 `LootTable` 设为 `dungeonmod:chests/ruins_b{n}`

---

### 5. 陷阱房 (trap_1, trap_2, trap_3) — 3 个

**尺寸**: 9×6×9

**变体**:

| 变体 | 陷阱类型 | 说明 |
|------|---------|------|
| trap_1 | 箭雨走廊 | 触发绊线 → 发射器射箭 |
| trap_2 | 岩浆通道 | 地板间有岩浆格，需要跳跃 |
| trap_3 | 掉落陷阱 | 底部是尖刺（蜘蛛网+仙人掌）或深坑 |

**Jigsaw 方块**:
- 1 个 `dungeon_in`
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`

---

### 6. 谜题房 (puzzle_1, puzzle_2) — 2 个

**尺寸**: 9×6×9

**变体**:
- puzzle_1: 拉杆解谜——3~4 个拉杆，正确组合打开活塞门通往出口
- puzzle_2: 物品展示框——把正确物品放入展示框触发比较器开门

**Jigsaw 方块**:
- 1 个 `dungeon_in`
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`（初始被活塞门挡住）

---

### 7. 隐藏房 (hidden_1) — 1 个

**尺寸**: 7×5×7

**布局**:
- 入口面是完整的石砖墙（看起来是死胡同）
- 墙后是宝藏空间：金块装饰、附魔台、最好的宝箱（`ruins_hidden`）
- 宝箱的 LootTable: `dungeonmod:chests/ruins_hidden`

**Jigsaw 方块**:
- 1 个 `dungeon_in`（在伪装墙外）
- 1 个 `dungeon_out` → Target Pool: `dungeonmod:ruins/corridor`（玩家挖穿后到达）

---

## 导出 NBT 后

### 文件放置

导出的 NBT 文件放到以下路径：

```
src/main/resources/data/dungeonmod/structure/ruins/
├── entrance/
│   ├── entrance_1.nbt
│   └── entrance_2.nbt
├── staircase/
│   ├── staircase_1.nbt
│   ├── staircase_2.nbt
│   └── staircase_3.nbt
├── corridor/
│   ├── corridor_straight.nbt
│   ├── corridor_t.nbt
│   ├── corridor_cross.nbt
│   └── corridor_l.nbt
├── treasure/
│   ├── treasure_1.nbt
│   ├── treasure_2.nbt
│   └── treasure_3.nbt
├── trap/
│   ├── trap_1.nbt
│   ├── trap_2.nbt
│   └── trap_3.nbt
├── puzzle/
│   ├── puzzle_1.nbt
│   └── puzzle_2.nbt
└── hidden/
    └── hidden_1.nbt
```

### 验证

1. `./gradlew build deploy`
2. 创建新世界，传送到平原
3. `/locate structure dungeonmod:ruins`
4. 检查结构生成是否正确
5. 多试几次确认布局随机变化

---

## 宝箱 LootTable 设置

在创造模式中放好宝箱后，用 Ctrl+中键 复制带 NBT 的宝箱，然后在结构方块保存前用 data 命令设置：

```
/data merge block <x> <y> <z> {LootTable:"dungeonmod:chests/ruins_b1"}
```

B2 用 `ruins_b2`，B3 用 `ruins_b3`，隐藏房用 `ruins_hidden`。

## 刷怪笼设置

刷怪笼的刷怪类型和属性在 NBT 中设置。保存结构时确保刷怪笼在结构框选范围内。

B1 僵尸: `{SpawnData:{id:"minecraft:zombie",HandItems:[{},{id:"minecraft:leather_chestplate",count:1}]}}`
B2 僵尸: `{SpawnData:{id:"minecraft:zombie",HandItems:[{},{id:"minecraft:iron_chestplate",count:1}],Health:24}}`
B3 僵尸: `{SpawnData:{id:"minecraft:zombie",HandItems:[{},{id:"minecraft:iron_chestplate",count:1}],Health:28}}`

(可以用命令调整，保存时状态会被写入 NBT)
