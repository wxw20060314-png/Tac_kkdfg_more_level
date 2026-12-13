废弃车辆 NBT（Minecraft Forge 1.20.1）
========================================

四种独立结构，文件放在项目外。当前没有修改模组源码、没有接入群系或自然生成。

文件与配置（尺寸依次为 X × Y × Z）：
- abandoned_tank.nbt：废弃坦克，17 × 10 × 26；突击兵总数 6；出兵距离 6～10 格。
- crashed_helicopter.nbt：报废直升机，27 × 12 × 35；突击兵总数 6；出兵距离 7～11 格。
- abandoned_armored_car.nbt：废弃装甲车，15 × 9 × 21；突击兵总数 5；出兵距离 5～8 格。
- abandoned_jeep.nbt：废弃吉普车，13 × 8 × 16；突击兵总数 4；出兵距离 4～6 格。

车头均朝北（本地 -Z）；可由原版结构放置功能整体旋转。
每个文件只含方块与方块实体，不预先放置活实体。
Y=0 是支撑地表，车轮和外围出兵脚部通常在 Y=1。
只保存车体、少量地面支撑、散落部件和必要的内部空气，不清空整个包围盒。
建议先在平整地面查看。外围出兵采用固定高度随机坐标，不会自动贴合起伏地形。

一、刷怪笼
每辆一个 tacz_morelevel:limited_spawner。
SpawnData.entity 只有 assault_soldier 的 id，保留现有实体装备初始化流程。
SpawnCount=1，SpawnsRemaining=固定总人数；每次成功刷出一人扣一次。
首次等待 40 tick，之后每次等待 30～59 tick；玩家接近 24 格内开始工作。
MaxNearbyEntities=12，不会仅因本车已经刷出的 4～6 人而暂停。
SpawnOffsetMode=random，SpawnMinRange/SpawnMaxRange 按各车型配置。
SpawnYOffset=0，SpawnAttemptCount=-1；不启用强制回退笼子原点的找点模式。
白天可刷，和平难度不刷；成功次数耗尽后由现有代码移除笼子。
这控制累计生成数，不是击杀后自动补足存活数。

二、战利品
每辆 3 个普通单箱，LootTable 指向项目现有战利品表，不提前填入 Items 或固定随机种子。
- 坦克：supply_ammo_medium、supply_food1、supply34。
- 直升机：supply_gun34、supply_food2、supply34。
- 装甲车：supply_ammo_medium、supply_food1、supply34。
- 吉普车：supply_gun23、supply_food1、supply34。
完整资源 ID 和箱子本地坐标见 manifest.json。箱子上方留空，有支撑方块。
吉普车的宝物箱位于车底后部，其余主要在车舱内。

三、50% 辐射替换
radiation_iron_50_percent.json 是原版结构处理器清单。
规则：每个 minecraft:iron_block 独立有 0.5 概率替换为 tacz_morelevel:radiation_iron_block。
不是整辆车有 50% 概率辐射化，也不保证每辆车恰好替换一半。
少量锈蚀、铆钉、格栅等固定细节已经放入原始 NBT。
处理器不替换原版铁门、活板门和其他有状态部件。

重要：直接通过结构方块或 /place template 加载 NBT，不会自动应用上述处理器。
previews 内的图片根据真实 NBT 几何制作，额外模拟了 50% 替换；颜色为示意，并非游戏内截图。

四、之后接入的位置（目前只提供外部文件，不复制进项目）
1. 四个 NBT 对应资源目录：
   data/tacz_morelevel/structures/war_vehicle_wrecks/<文件名>.nbt
2. 处理器对应目录：
   data/tacz_morelevel/worldgen/processor_list/radiation_iron_50_percent.json
3. integration_reference/war_vehicle_wrecks_pool.json 是四车型等权的模板池参考文件。
   对应目录：data/tacz_morelevel/worldgen/template_pool/war_vehicle_wrecks.json
   pool 使用 rigid 投影，保证车体整体形状。后续还需要实际结构/放置配置才能自然生成。
   此池不负责人数随机：每辆人数已经固定。

只手动查看 NBT 时，可把文件复制到存档：
<存档>/generated/tacz_morelevel/structures/war_vehicle_wrecks/<文件名>.nbt
结构名称例如：tacz_morelevel:war_vehicle_wrecks/abandoned_tank
加载原点放在脚下地表方块的高度，而非脚部空气的高度。
结构方块首次读取可能只显示范围，需按原版操作再次加载。

五、检查情况
已检查 gzip/NBT 二进制格式、DataVersion=3465、坐标边界、调色板注册 ID、箱子上方与支撑、
12 个战利品表引用、4 个限次刷怪笼、固定人数和 50% 处理器配置。
外围在平地假设下有足够无车体阻挡的出兵位置。
未启动 Minecraft，未做游戏内放置和实刷验证。
未运行或修改 Gradle、gradlew、bin、build，也未修改项目文件。

build_wrecks.py 是本目录的可复现制作脚本，运行后重建 NBT、预览、清单和替换处理器。
