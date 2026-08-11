# 基础石砖遗迹 — 设计规格

日期: 2026-08-11 | 状态: 待实现

## 概述

在平原和森林群系生成一个大型地下遗迹，石砖与苔石砖构成。地表入口 → 1~3 层地下结构，Jigsaw 模块化拼接，每层随机布局。强化怪物守护宝藏，隐藏房奖励最好。

## 结构架构

### 系统

Jigsaw 模块化。走廊(connector)串联房间，房间(terminal→改为双出口)穿过后回到走廊网。

```
entrance_pool → 地表入口(NBT) → stair_down
  └→ staircase_pool → 楼梯井(NBT) → floor_start
      └→ corridor_pool → 走廊(NBT) → 分支:
          ├→ treasure_pool   (w1) → 宝藏室 → corridor
          ├→ trap_pool       (w2) → 陷阱房 → corridor
          ├→ puzzle_pool     (w2) → 谜题房 → corridor
          ├→ hidden_pool     (w0.3)→ 隐藏房 → corridor
          └→ staircase_pool  (w1) → 下一层
```

### 楼层

| 楼层 | 生成概率 | 说明 |
|------|---------|------|
| B1   | 100%    | 必定生成 |
| B2   | 50%     | 从B1的楼梯井分支 |
| B3   | 50%     | 从B2的楼梯井分支（综合概率25%） |

每层走廊限制 max_depth 3~5 段，防止无限扩张。

### 生成位置

- 群系: `#minecraft:is_plains` + `#minecraft:is_forest`（经 biome tag 引用）
- 地形适应: `beard_thin`
- 起始高度: 地表入口在地面，地下部分向下延伸
- 间距: spacing 40, separation 28（大型结构，比村庄稀）

## 房间设计

### 全部 NBT 片段（15~20 个）

| 类型 | Jigsaw 角色 | 变体数 | 入口 | 出口 |
|------|------------|--------|------|------|
| 地表入口 | start | 1~2 | — | stair_down |
| 楼梯井 | bridge | 2~3 | floor_start | floor_start(下一层) |
| 走廊 | connector | 3~4 | floor_start | 多分支 |
| 宝藏室 | connector | 2~3 | corridor_in | corridor_out |
| 陷阱房 | connector | 2~3 | corridor_in | corridor_out |
| 谜题房 | connector | 2 | corridor_in | corridor_out |
| 隐藏房 | connector | 1~2 | corridor_in(伪装) | corridor_out |

所有房间双出口（in + out），穿过后回到走廊网，避免死胡同。

### 室内暗格

宝藏室和谜题房的 NBT 内部直接嵌入隐藏隔间（不单独做成 jigsaw 房间）。伪装手段：地毯下、画后面、水下通道。

## 怪物

### 类型

原版洞穴怪：僵尸、骷髅、蜘蛛、洞穴蜘蛛。

### 强化方式

刷怪笼 NBT——`SpawnData` 写装备和属性。结构内部保持低亮度（无火把区域）引发自然刷怪。

### 分层

| 楼层 | 血量倍率 | 伤害 | 装备 |
|------|---------|------|------|
| B1   | 1x      | 1x   | 皮革 / 无甲 |
| B2   | 1.2x    | 1x   | 皮革 / 锁链 |
| B3   | 1.4x    | 1x   | 锁链 / 铁 |

不添加药水效果，伤害不增，只微调血量和装备。

## 宝藏

使用原版 loot table JSON，每层独立文件。

| 楼层 | 品质 | 典型奖励 |
|------|------|---------|
| B1   | 基础 | 铁锭、金锭、煤炭、面包、火把、箭 |
| B2   | 进阶 | 铁装备、低级附魔书、金苹果、青金石 |
| B3   | 稀有 | 钻石1~3、钻石装备(无附魔)、中级附魔书 |
| 隐藏房 | 特殊 | 本层品质 + 音乐唱片、命名物品、鞍 |

B3 首次出现钻石，隐藏房是真正的奖励甜点。

## 文件清单（预估）

### Java 代码
- 无需新增 Java 代码（纯 JSON + NBT 结构）

### 资源文件
```
data/dungeonmod/
├── worldgen/
│   ├── structure/
│   │   ├── entrance.ruins.nbt          (地表入口)
│   │   ├── staircase.ruins.nbt         (楼梯井)
│   │   ├── corridor_*.nbt ×4           (走廊变体)
│   │   ├── treasure_room_*.nbt ×3      (宝藏室)
│   │   ├── trap_room_*.nbt ×3          (陷阱房)
│   │   ├── puzzle_room_*.nbt ×2        (谜题房)
│   │   └── hidden_room_*.nbt ×2        (隐藏房)
│   ├── structure/
│   │   ├── entrance.ruins.json
│   │   ├── staircase.ruins.json
│   │   ├── corridor.json
│   │   ├── treasure_room.json
│   │   ├── trap_room.json
│   │   ├── puzzle_room.json
│   │   └── hidden_room.json
│   ├── structure_set/
│   │   └── ruins.json
│   └── template_pool/
│       ├── entrance.json
│       ├── staircase.json
│       ├── corridor.json
│       ├── treasure.json
│       ├── trap.json
│       ├── puzzle.json
│       └── hidden.json
├── loot_table/chests/
│   ├── ruins_b1.json
│   ├── ruins_b2.json
│   ├── ruins_b3.json
│   └── ruins_hidden.json
└── tags/worldgen/biome/
    └── has_ruins.json
```

## 实现顺序

1. 在创造模式中用结构方块逐一建造并导出各房间 .nbt
2. 编写 structure JSON（每个 .nbt 文件对应一个）
3. 编写 template_pool JSON（按权重抽房间）
4. 编写 structure_set（控制生成频率和间距）
5. 编写 loot table JSON（4 个等级）
6. 编写 biome tag
7. 游戏中测试生成效果
8. 调整权重和参数

## 未涵盖

- 本规格不包含自定义方块、物品或实体，全部使用原版内容
- Boss 房暂不加入，留待后续迭代
