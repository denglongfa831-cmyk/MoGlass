# 组件与参数

## 场景与材质

在 GlassScene 的 background 插槽绘制可采样内容。在 content 插槽放 Glass。每个场景使用同一个 GraphicsLayer，采样位置通过 positionInRoot 对齐。需要上层玻璃看到下层控件时，再建立一个场景，把下层放在它的 background 内。请给场景明确的可用尺寸，背景不参与父级测量。

Glass(modifier, style, onClick) 的内容是 BoxScope，独立于被模糊层。无内容透镜需要指定 size。first、second 是本地像素坐标，radius 大于零时启用双圆平滑并集，radius 使用像素。LocalGlassStyle 提供默认值。LocalFastScroll 为 true 时按正常半径的 18% 做预滤。LocalGlassMeter 统计已挂载的表面，包含导航和控件，不等同于 GPU 绘制次数。

GlassStyle.Clear、Frosted、Liquid 可通过 copy 修改。实验室导出的 JSON 是定长数组，按下列顺序排列，最后附 progressive 布尔值。导入会检查长度和范围。

| 参数顺序 | 可调范围 | 含义 |
|---|---|---|
| blur | 0–32 dp | 高斯半径 |
| tint | 0–1 | 明暗底色混入量，越大越遮挡背景 |
| bend | 0–26 dp | 法线方向采样偏移 |
| dispersion | 0–5 dp | 红蓝通道分离 |
| zoom | 1–2 | 放大倍率 |
| shine | 0–1.4 | 边缘与指针高光 |
| thickness | 1–40 dp | 折射带宽度 |
| shadow | 0–1 | 内侧压暗和投影 |
| corner | 0–100 dp | 曲率区域半径 |
| stiffness | 50–1200 | 弹簧刚度 |
| damping | 0.2–1.4 | 阻尼比 |
| stretch | 0–0.35 | 拖动时的轴向形变幅度 |
| join | 0–110 dp | 双圆平滑并集宽度 |

## 可复用控件

GlassButton 接收文字与点击事件。GlassSlider 输入 0 到 1 的值，ticks 大于 1 启用等距档位。GlassSwitch、GlassStepper、GlassField 分别回传布尔、整数、字符串。GlassGroup 和 Segment 传入标题列表与选中下标，回传新下标。GlassWheel 返回可见选项索引。GlassBar 支持自定义图标和选中项回调。

## Demo 目录

43 个入口共享控件、Compose Foundation 和 Material 3。部分是示例组合，尚无独立的库 API。

| 分组 | 可操作示例 |
|---|---|
| 基础 | 玻璃按钮、图标按钮、胶囊按钮、浮动按钮、展开卡片、分组列表、徽标 |
| 控件 | 开关、连续滑杆、音量、亮度、分段、步进器、进度播放、加载暂停 |
| 导航 | 底部栏、浮动工具栏、顶部栏、滑动标签、页面指示器、滚动标题、悬浮搜索 |
| 弹窗 | 菜单、长按、多级菜单、对话框、下滑抽屉、操作面板、Popover、Toast |
| 输入 | 搜索、文本、平台文本选择放大镜、滚轮、日期、时间、HSV 颜色 |
| 列表 | 下拉刷新、过度滚动、左滑删除、长按排序、滚动玻璃、气泡长按菜单 |

长按排序按相邻行交换，未实现边缘自动滚屏。消息操作在本地更新气泡状态。文本放大镜由 Compose 和设备系统决定。日期、时间采用 Material 控件。弹窗在场景内绘制，Toast 是短时浮层。无系统设置写入或真实消息发送。
