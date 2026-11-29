# 战争判罚手册：组件 JSON 格式 v1

这是 Mod 内置的客户端书本系统，不需要额外手册前置。

当前首页为 `nodes/root.json`：左页是 TaCZ MORE LEVEL Logo、群英海报和简介，右页是序章、生物、盔甲、道具、枪械升级五个入口。生物页再链接到常规生物和 Boss。分类页暂保留简介与返回链接，详细条目后续填写。

## 打开与资源目录

手册物品：`tacz_morelevel:guide_book`，在本模组创造栏中。
也可使用 `/give @s tacz_morelevel:guide_book` 获取；右键打开。

默认绑定书本 ID：`tacz_morelevel:war_judgment`。

```text
assets/<namespace>/guidebook/books/<book_path>.json
assets/<namespace>/guidebook/nodes/<node_path>.json
assets/<namespace>/guidebook/animations/<animation_path>.json
```

ID 由命名空间和对应目录内的相对文件路径组成，不包含 `.json`。
例如 `assets/tacz_morelevel/guidebook/nodes/npc/bosses.json` 对应 `tacz_morelevel:npc/bosses`。
图片资源 ID 则包含实际路径及 `.png` 后缀。

资源包可以添加、覆盖这些文件。F3+T 重载后正在打开的手册也会刷新。
删除外部覆盖文件会重新露出内置资源；需要屏蔽内置节点时用同路径文件 `{ "enabled": false }`。
根节点缺失时仍可打开空白首页。JSON 没有父子关系字段：按钮直接连接节点。

## 坐标与页面

每个节点对应整张展开的书，没有自动列表、历史记录或内部分页。
默认设计画布为 `480 × 320`，`x/y` 从整本书左上角开始。
窗口和 GUI 缩放变化时等比缩放整本书，点击坐标同步换算。
建议文字范围：左页 x=40..216，右页 x=264..440，y=40..276。
下一页也创建单独节点，用按钮链接。返回按钮写明确的目标节点即可。
组件按数组顺序绘制，后绘制的可点击组件优先。

## 节点

下面是格式示例，不是已经发布的内容：

```json
{
  "schema_version": 1,
  "title": "Boss",
  "components": [
    {
      "type": "button",
      "x": 40, "y": 60, "width": 160, "height": 20,
      "text": "狂化战争机器",
      "target": "tacz_morelevel:npc/berserk_war_machine"
    },
    {
      "type": "link",
      "x": 40, "y": 260, "width": 80, "height": 16,
      "text": "返回目录",
      "target": "tacz_morelevel:root"
    }
  ]
}
```

`title` 可省略；存在时在左页上部绘制。页面完全自排版时改用 text 组件。
文本支持直接字符串，或 `{ "translate": "翻译键" }`、`{ "literal": "直接文字" }`。
所有组件可设置 `visible: false`，可选 `tooltip`；位置也可简写为 `bounds: [x,y,width,height]`。

## 组件

### button / link

`target` 是唯一跳转操作。目标不存在时显示禁用状态，点击无效。
button 默认画边框和底色；link 只绘制可点击文字。
可选 `texture`、`hover_texture`、`disabled_texture` 替换按钮背景；
可选 `color` 和 `hover_color` 设置文字颜色，例如 `"#55FFFF"`。
鼠标左键操作；ESC 关闭。

### image

```json
{"type":"image","x":40,"y":55,"width":160,"height":100,
 "texture":"tacz_morelevel:textures/guidebook/example.png","crop":[0,0,320,200]}
```

`crop` 可省略，表示完整图片；四个数是源图像素的 x、y、宽、高。
图片拉伸到指定宽高，不会自动保持比例。PNG 尺寸自动读取，不要求 256×256。

### text

```json
{"type":"text","x":40,"y":60,"width":170,"height":180,"line_height":12,
 "color":"#49352A",
 "spans":[
   {"text":"挑战前可以查看"},
   {"text":"盔甲说明","target":"tacz_morelevel:armor","color":"#305F94"},
   {"text":"。","bold":true}
 ]}
```

简单正文使用 `text`，富文本使用 `spans`，两者选一。
span 支持 `text`、`color`、`bold`、`italic`、`target`。
按 MC 字体实际宽度换行，超过 height 的行不绘制；链接换行后仍可点击。
没有自动滚动，长内容请拆成多个节点。

### item

```json
{"type":"item","x":40,"y":70,"size":32,
 "item":{"id":"minecraft:diamond_sword","count":1,"nbt":"{Damage:5}"}}
```

item 也可简写成 `"minecraft:diamond_sword"`。
使用真实物品渲染和原版悬停说明。TaCZ 枪械的具体枪 ID、配件等通过其原有 NBT 表达；
只有物品注册 ID 而没有枪械数据时不会自动生成完整枪械配置。

### entity

```json
{"type":"entity","x":264,"y":50,"width":170,"height":210,
 "entity":"minecraft:zombie","scale":75,"rotation":150,
 "auto_rotate":false,"follow_mouse":true,
 "equipment":{
   "head":"minecraft:iron_helmet",
   "chest":"minecraft:iron_chestplate",
   "legs":"minecraft:iron_leggings",
   "feet":"minecraft:iron_boots",
   "mainhand":{"id":"minecraft:iron_sword"}
 }}
```

仅支持 LivingEntity。equipment 槽位是 head/chest/legs/feet/mainhand/offhand，
值使用和 item 相同的格式。可选 `nbt` 字符串设置展示实体的原有数据，随后应用 equipment。
scale 是每世界单位对应的设计画布像素；省略时根据预览框和实体高度估算。
rotation 为度数。follow_mouse 增加水平朝向变化，auto_rotate 持续旋转。
实体只存在于界面缓存，不加入世界、不执行正常 tick、AI 或生成装备流程。
因此需要显示的皮肤变种、武器和盔甲应明确配置，不能依赖服务端自然生成初始化。
同种实体的不同装备分别缓存；换节点、资源重载及关闭界面时清理缓存。

### recipe（手册内配方示意）

材料与产物直接写在当前节点内，组件不读取配方管理器，也不引用其他配方 JSON。
使用物品图标、数量标记与槽位框绘制；输入与产物可悬停查看物品说明。
这只是展示，不注册配方、不触发真实合成。玩家修改游戏配方后，可自行同步修改手册节点。
改好后用资源包覆盖并按 F3+T 重载即可，不需要为内容修改重新编译。

```json
{
  "type": "recipe",
  "x": 40, "y": 80, "width": 170, "height": 66,
  "columns": 2, "rows": 2,
  "slot_size": 20, "gap": 2,
  "ingredients": [
    ["minecraft:oak_planks", "minecraft:birch_planks"], "minecraft:oak_planks",
    "minecraft:oak_planks", "minecraft:oak_planks"
  ],
  "result": {"id": "minecraft:crafting_table", "count": 1}
}
```

- `ingredients` 按从左到右、从上到下填写；`null` 或空数组表示空槽。
- 每个槽可填物品 ID、与 item 组件相同的 `{id,count,nbt}` 对象，或一组候选物品。显式列出的候选物品每秒轮换；不会自动查询材料标签。
- `result` 必填，使用物品 ID 或 `{id,count,nbt}`。枪械可在 NBT 中填写 `GunId`。
- `columns` 默认 3，`rows` 默认按原料数量推算；两者范围 1..3，不能多填导致原料被截掉。
- `slot_size` 默认 18，范围 18..36；`gap` 默认 2，范围 0..12。物品图标随槽位缩放。
- `result_x/result_y` 可调整产物位置，坐标相对组件左上角；默认在原料右侧并垂直居中。`show_arrow: false` 可隐藏箭头。
- `width/height` 定义显示和悬停裁剪范围，默认 160×64。放大槽位后请相应增加显示范围。
- 锻造可用 3 列 1 行，依次填写模板、原装备和追加材料；其他工作台也可手动布置原料与产物。
- 旧的 `"recipe": "namespace:id"` 查询方式已移除，请改为上述内联材料与产物。

现有护甲条目的“配方”链接采用这种格式，包含普通合成与锻造升级。

## 书本和动画

books/war_judgment.json 控制 root、canvas、background、transition、animations、sounds 和 buttons。
buttons 数组使用同样的 button/link 组件，作为所有节点都出现的导航按钮，仍只写 target。
`animations: false` 可关闭翻页过渡。所有跳转默认使用同一方向的过渡，不根据历史推断方向。
打开书和节点切换分别播放 sounds.open / sounds.turn，一次事件播放一次；空字符串关闭该声音。
sounds.close 默认关闭。调整窗口尺寸不会重新播放打开声。

```json
{
  "schema_version":1,
  "texture":"tacz_morelevel:textures/guidebook/book_flip.png",
  "x":0,"y":-80,"width":480,"height":480,
  "frames":[
    {"rect":[0,0,444,444],"duration_ms":40}
  ]
}
```

每帧 rect 是源图像素区域，duration_ms 是帧时长。全部帧播完后切换到目标节点。
过渡期间不显示正文、不接受新的链接点击，避免正文透过空白纸页或连续点击排队。
丢失动画配置时直接跳转；坏动画中止过渡后显示目标页面。
当前使用项目外制作的 8 帧原图，物品和 UI 图片也保留源图分辨率。
这些素材仍需游戏内视觉校准，并非已逐帧对齐的最终像素资产。

## 容错和限制

坏 JSON 单文件隔离；坏组件显示问号；缺失贴图显示占位框；缺失目标禁用。
未知字段允许保留，未知 schema_version 或组件类型写日志，不执行脚本、命令或任意 Java 类。
修复资源后 F3+T 清理错误和缓存。重载时当前节点失效则回根节点。
运行时日志前缀 Guide，包含节点或文件线索。
目前内容是客户端资源；多人游戏中服务器修改过的 Boss 数值不自动插入正文。
系统没有新增手册合成配方或首次入服发书逻辑，内容节点留给下一步编写。
