# TF Storage (TF存储)

![License](https://img.shields.io/badge/License-LGPLv3-blue.svg)
![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1%20%7C%201.21.1-green.svg)
![Version](https://img.shields.io/badge/Version-0.2.1--beta-blue.svg)

> **⚠️ Notice / 声明**
>
> This project is a **derivative work** based on [Ender Utilities](https://github.com/maruohon/enderutilities).
> 本项目是基于 [Ender Utilities](https://github.com/maruohon/enderutilities) 的派生作品。
>
> Original code is Copyright (C) maruohon and contributors.
> Refactored and modified by **TinyFish3714**.

> 📥 **Download / 下载**: [Modrinth](https://modrinth.com/mod/tf-storage) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/tf-storage)

---

## 📦 Version Branches / 版本分支

| Minecraft | Loader / 加载器 | Version / 版本 | Branch / 分支 | Status / 状态 |
|-----------|-----------------|----------------|---------------|---------------|
| 1.20.1 | Forge 47.x | `0.2.1-beta` | [`1.20.1`](https://github.com/TinyFish3714/TF-Storage/tree/1.20.1) | 🟢 Active |
| 1.21.1 | NeoForge 21.1.x | `0.2.1-beta` | [`1.21.1`](https://github.com/TinyFish3714/TF-Storage/tree/1.21.1) | 🟢 Active |
| 1.12.2 | Forge | Legacy | [`1.12.2`](https://github.com/TinyFish3714/TF-Storage/tree/1.12.2) | 🔴 Legacy |

---

## 📖 Introduction / 简介

**TF Storage** is a high-capacity storage mod centered around TF Bags, TF Chests, Junk Storage Units, and swappable TF Units.

**TF Storage (TF存储)** 是一个大容量存储模组，核心是 TF 背包、TF 箱子、杂物箱和可插拔的 TF 存储单元。

---

## ✨ Features / 主要内容

* **🎒 TF Bags (TF 背包)**
  Modular portable storage with swappable TF Units, a built-in **3×3 crafting grid**, auto-pickup (matching/all), and auto-restock.
  支持可插拔 TF 单元的便携背包，内置 **3×3 合成栏**，支持自动拾取（匹配/全部）和自动补货。

* **📦 TF Chests (TF 箱子)**
  Four capacity tiers: Small (3×9, 27 slots), Normal (6×9, 54 slots), Large (7×12, 84 slots), and Huge (12×12, 144 slots, scrollable).
  提供四档容量：小（3×9，27 格）、正常（6×9，54 格）、大（7×12，84 格）、超大（12×12，144 格，带滚动条）。

* **🗃️ Junk Storage Unit (杂物箱)** *(New in 0.2.0-beta)*
  **22×12 (264 slots)** bulk storage block with a 7×12 scrollable view. No TF Unit cards required—place and use directly, with quick-sort and move actions.
  **22×12 = 264 格**大容量杂物箱，界面显示 7×12 并带滚动条；无需插 TF 卡，放下即用，保留整理与快捷移动操作。

* **🧩 TF Units (TF 存储单元)**
  Four stack-size tiers: **6B / 8B / 10B / 12B** (max 64 / 256 / 1024 / 4096 items per slot). Counts ≥ 100 render at half scale for readability.
  提供 **6B / 8B / 10B / 12B** 四档（单格上限 64 / 256 / 1024 / 4096），数量 ≥ 100 时自动缩小字号显示。

---

## 🔗 Compatibility / 兼容与联动

* **JEI**: One-click recipe transfer into the TF Bag's 3×3 crafting grid. / 配方一键填入 TF 背包 3×3 合成栏。
* **Curios**: Equip TF Bags directly in Curios slots. / TF 背包可直接装备到饰品栏。
* **Polymorph**: Multi-recipe selection button in the TF Bag's 3×3 crafting grid. / TF 背包 3×3 合成支持多配方切换。
* **Inventory Sort / Inventory Profiles Next (IPN)**: In TF Storage screens, IPN's sorting/move buttons are hidden by default (`hideIpnButtons = true` in the client config) because TF Storage already has its own quick-action buttons and IPN's buttons hurt the layout; IPN's top-left settings/profile buttons and keyboard shortcuts are untouched. When sorting via shortcuts, TF storage content, card slots, armor slots, and crafting output are excluded. / TF 存储界面默认隐藏 IPN 的排序/移动按钮（客户端配置 `hideIpnButtons = true`），模组自带的快捷操作按钮已足够，IPN 按钮会影响美观和布局；IPN 左上角的设置/配置按钮和快捷键不受影响。通过快捷键整理时，TF 存储内容、卡槽、盔甲槽和合成结果槽会被排除。

---

## 💾 Storage Format / 存储方式

Contents of TF Bags, TF Chests, Junk Storage Units, and TF Units are stored in the world save (`<world>/data/tfstorage_cells.dat`) indexed by UUID rather than in item NBT, preventing NBT bloat and lag.

TF 背包、TF 箱子、杂物箱和 TF 单元的物品保存在世界存档 `<world>/data/tfstorage_cells.dat` 中（按 UUID 索引），物品本身仅保留 UUID 和摘要，避免 NBT 膨胀导致卡顿或打不开界面。

> **Note**: Old saves that stored `Items` directly inside card NBT are not auto-migrated. Take items out with an older version first or start a new world.
> **注意**：旧版本直接存放在卡 NBT 里的 `Items` 数据不会自动迁移，升级前请先取出物品或开新存档。

---

## 🛠️ Building / 构建

* **1.20.1**: Forge 47.x / Java 17
* **1.21.1**: NeoForge 21.1.x / Java 21

```bash
./gradlew build
```

Output jar is in `build/libs/`. / 成品在 `build/libs/`。

---

## 📄 License / 许可协议

Licensed under **LGPLv3**. See [`LICENSE.txt`](https://github.com/TinyFish3714/TF-Storage/blob/main/LICENSE.txt) for full text.
本项目遵循 **LGPLv3** 开源协议，完整文本见 [`LICENSE.txt`](https://github.com/TinyFish3714/TF-Storage/blob/main/LICENSE.txt)。

## 👥 Credits / 致谢

* **Original Author**: [maruohon](https://github.com/maruohon) (Ender Utilities)
* **TF Storage**: [TinyFish3714](https://github.com/TinyFish3714)
* All contributors to Ender Utilities.
