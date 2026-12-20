# TF Storage (TF存储) - 1.21.1

![License](https://img.shields.io/badge/License-LGPLv3-blue.svg)
![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1%20%7C%201.21.1-green.svg)
![Version](https://img.shields.io/badge/Version-0.2.0--beta-blue.svg)

> **⚠️ Notice / 声明**
>
> 本项目是基于 [Ender Utilities](https://github.com/maruohon/enderutilities) 的派生作品。
> This project is a derivative work based on Ender Utilities.
>
> 原代码版权归 maruohon 及贡献者所有，重构与修改由 **TinyFish3714** 完成。
> Original code Copyright (C) maruohon and contributors. Refactored and modified by TinyFish3714.

> 📥 **下载 / Download**: [Modrinth](https://modrinth.com/mod/tf-storage)

---

## 版本

| Minecraft | 加载器 | 版本 | 分支 |
|-----------|--------|------|------|
| 1.20.1 | Forge 47.x | `0.2.0-beta` | [`1.20.1`](https://github.com/TinyFish3714/TF-Storage/tree/1.20.1) |
| 1.21.1 | NeoForge 21.1.x | `0.2.0-beta` | [`1.21.1`](https://github.com/TinyFish3714/TF-Storage/tree/1.21.1) |
| 1.12.2 | Forge | Legacy | [`1.12.2`](https://github.com/TinyFish3714/TF-Storage/tree/1.12.2) |

---

## 简介

TF Storage 是一个大容量存储模组，核心是 TF 背包、TF 箱子和可插拔的 TF 存储单元。

它不堆砌花哨功能，重点放在几件事：装得多、拿得顺、整理不添乱。箱子容量从 27 格到 144 格，杂物箱能塞 264 格；背包自带 3×3 合成栏，配合 JEI 和 Curios 用起来比较顺手。

## 0.2.0-beta 更新

**新增：杂物箱（Junk Storage Unit）**

一个专门装杂物的大箱子：22×12，共 264 格；界面显示 7×12，其余靠滚动条。没有 TF 卡槽，放下就能用，整理、移动这些快捷操作都保留。

**容量调整**

- TF 箱子：小 3×9（27）、正常 6×9（54）、大 7×12（84）、超大 12×12（144）
- TF 单元：6B / 8B / 10B / 12B 四档
- 存储槽可以超过 64 堆叠，数量到 100 以上会缩小数字显示，避免挡住物品

**修正**

- 存储卡数据改存到世界存档 `tfstorage_cells.dat`，卡物品只留 UUID 和摘要，不再因为 NBT 太大打不开
- 左键、右键、Shift 整理和合成消耗都按原版逻辑处理
- R 键整理和 IPN 自动整理不会再动 TF 卡槽、盔甲槽和合成结果槽
- TF 包 3×3 合成栏支持 Polymorph 的多配方切换
- 兼容 JEI 配方转移和 Curios 饰品栏

## 存储方式

TF 背包、箱子和杂物箱的内容都存在世界存档里，不写进物品 NBT：

- 每个存储容器有一个 UUID
- 物品列表在 `<world>/data/tfstorage_cells.dat`
- 物品本身只保留 UUID 和小摘要
- 客户端不直接读存档，界面按槽位同步

旧版本存放在卡 NBT 里的 `Items` 不会自动迁移。升级前请先取出物品，或者开新世界。

## 构建

**1.20.1**：Forge 47.x / Java 17  
**1.21.1**：NeoForge 21.1.x / Java 21

```bash
./gradlew build
```

成品在 `build/libs/`。

## License

LGPLv3，完整文本见 [LICENSE.txt](https://github.com/TinyFish3714/TF-Storage/blob/1.20.1/LICENSE.txt)。

## Credits

- Original Author: [maruohon](https://github.com/maruohon)（Ender Utilities）
- TF Storage: [TinyFish3714](https://github.com/TinyFish3714)
- 以及 Ender Utilities 的所有贡献者

