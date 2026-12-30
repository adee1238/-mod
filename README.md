# 蛋糕切片（CakeCut）

Minecraft Java 1.21.1 · NeoForge 21.1.235

一个偏生存向的陶瓷与饮食模组：可以把原版蛋糕切片装盘分着吃，烧制白瓷和 12 种彩瓷，搭建古代窑炉，也能把食物装进瓷碗、摆在木板上做装饰。

## 主要玩法

- **蛋糕切片**：用蛋糕刀把放置的蛋糕切成片，切片可装进瓷盘，吃完返还盘子。
- **白瓷窑与彩瓷**：制作模具、湿坯，入窑烧成白瓷盘/碗/杯/瓶；用 12 种釉料烧出不同彩瓷，烧制有概率得到对应残片。
- **古代窑炉**：在平原、草甸、樱花林、沙漠等开阔地表群系生成的遗迹；用古代窑砖搭 3×3×3 窑炉，把中间层侧墙的一块砖换成风箱，可以手动鼓风升温。
- **瓷碗装食物**：空瓷碗 + 任意食物（带食物属性的物品）可以做成“瓷碗·食物名”，吃法/效果沿用原食物，吃完返还空瓷碗；也能摆在木板上展示。

## 可选联动

### 机械动力（Create）

安装适配 1.21.1 NeoForge 的 Create 6.x 后，风箱可以接 Create 传动轴，转速 ≥ 1 RPM 且不过载时每转一圈自动鼓风一次（+220 炉温）。没装 Create 时风箱仍是普通手动鼓风方块。

### 农夫乐事（Farmer's Delight）

安装适配 1.21.1 NeoForge 的 Farmer's Delight 后，可以直接把它的米饭料理装进瓷碗：

- 普通米饭 `farmersdelight:cooked_rice`（纯米饭，只放稻米煮成）
- 炒饭 `farmersdelight:fried_rice`
- 蘑菇饭 `farmersdelight:mushroom_rice`

合成：空瓷碗 + 上述任意一碗米饭（无序合成）→ 瓷碗装对应米饭，原木碗返还。没装农夫乐事时不加载任何兼容类，不影响正常启动。

## 构建

需要 JDK 21 和 Gradle Wrapper：

```bash
./gradlew build
```

构建产物位于 `build/libs/cakecut-<version>.jar`。Create 和 Farmer's Delight 均作为可选运行期联动，不会被打进本模组 jar。

## 许可证

All Rights Reserved