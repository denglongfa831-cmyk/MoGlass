# 上游核对与复用边界

| 来源 | 实际检查的版本与提交 | 用途 |
|---|---|---|
| [Glasmio](https://github.com/NEORUAA/Glasmio/tree/ee1e02054de7e70339ee43f25a3efb5885c18350) | v0.1.8 / ee1e020 | 组件分层、轨道算法与原版对照 |
| [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass/tree/28df770f7a7b4e5aec58b3a27e4e242c72739625) | backdrop 2.0.2 / 28df770 | 图层录制、局部坐标与透镜法线 |
| [Cloudy](https://github.com/skydoves/Cloudy/tree/5112ba3ca36745d0c3d2aa0dea70106539904e33) | Configuration 1.0.0 / 5112ba3 | GPU 模糊、渐进过滤和资源复用 |

三者源码许可证均为 Apache-2.0。授权范围与随附的第三方素材分开判断。详见 [NOTICE](../NOTICE)。

## Glasmio

检查官方 Release 的 Glasmio-demo.apk 清单，包名 io.github.neoruaa.glasmio.sample，versionCode 9，versionName 0.1.8，target 37。检查 Sample 的 MainActivity、组件目录、控件手势测试和文本编辑示例。没有运行上游 APK 做目测。Sample 将导航、模态、内容的采样层分开。MoGlass 在内容外包一层 GlassScene 给悬浮栏，实验舞台单独录制。DampedDragAnimation 把输入目标与弹簧进度分开，MoGlass 也让位移立即生效，形变独立回弹。

正式库复用刻度与范围算法，保留 Tick、SliderScale 和相关计算。Demo 用 Maven Central 发布的 GlassSurface 默认光学参数和 layerBackdrop，尺寸与位置由同一舞台控制。剔除 glasmio-icons 后检查 classes.jar 对 icons 包的唯一引用，保留布尔配置 LocalSfToolbarSymbols。没有引入 glasmio-ui 的资源包。

## 重复实现与选择

Glasmio 的 render/NOTICE.md 指出其采样基础设施移植自 Backdrop 2.0.1，光学材质已有替换。核对 Kyant 的 LayerBackdrop 与 Lens 后，MoGlass 只使用 Compose GraphicsLayer 录制背景，按窗口内相对位移重放。AGSL 从隐式边界差分计算法线，按厚度衰减折射，在边缘偏移红蓝采样。双圆使用平滑最小值。暂不支持任意三维变换的逆矩阵。

Cloudy 的 BlurStrategy.android.kt 将图层和模糊半径缓存分离，旧平台另走 CPU 路径。MoGlass 最低 API 33，只使用 RenderEffect 和 RuntimeShader。渐进模式在低半径高斯预滤后叠加沿纵轴扩大采样区的九点加权核，属于近似算法。库不打包 Cloudy、Backdrop 或 Glasmio AAR。
