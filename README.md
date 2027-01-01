# MoGlass

MoQiu · 0.1.0 预发布 · Android 13+ · Kotlin / Compose / AGSL

[下载 Demo APK](https://github.com/denglongfa831-cmyk/MoGlass/releases/download/0.1.0/MoGlass-Demo-0.1.0.apk) · [组件 API](docs/api.md) · [实现与上游](docs/research.md) · [验证记录](docs/testing.md)

在「概览」拖动透镜，观察山脊或字格在边缘的折射。切换 Clear、Frosted、Liquid 观察差异。「实验室」可保存一组本机预设，或用系统文件选择器导入、导出 JSON。按「原版对比」可以在同一位置查看 Glasmio 0.1.8 的 GlassSurface。

## 接入

将五个库模块加入工程的 settings.gradle，在应用模块添加以下依赖。当前版本通过源码接入，尚未发布 Maven 制品。

```groovy
implementation project(':moglass-components')
```

```kotlin
import com.moqiu.moglass.blur.GlassScene
import com.moqiu.moglass.components.GlassButton
import com.moqiu.moglass.core.GlassStyle
import com.moqiu.moglass.core.LocalGlassStyle

GlassScene(Modifier.fillMaxSize(), background = {
    Image(painterResource(R.drawable.landscape), null, Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop)
}) {
    CompositionLocalProvider(LocalGlassStyle provides GlassStyle.Frosted) {
        GlassButton("收藏", Modifier.align(Alignment.Center)) { favorite = !favorite }
    }
}
```

背景使用宿主自己的不透明图片或 Compose 内容。组件需要硬件加速。相机、视频等独立 Surface 不在采样范围内。

## 构建

使用 JDK 21、Gradle Wrapper 9.6.0、AGP 9.4.1、Kotlin Compose 插件 2.4.21、Compose BOM 2026.09.00、Foundation 1.12.1、Material3 1.4.0。设置 ANDROID_HOME 或 local.properties 的 sdk.dir。

```sh
sdkmanager 'platforms;android-37.1' 'build-tools;37.0.0' 'platform-tools'
./gradlew testDebugUnitTest lintDebug :moglass-demo:assembleDebug :moglass-demo:assembleRelease
```

本地安装使用 moglass-demo/build/outputs/apk/debug/ 下的调试包。Release 构建默认无签名，发布包另用独立 Demo 证书签署。不同证书的同包名 APK 无法直接覆盖，卸载前请先导出预设。CI 不持有发布私钥。

## 模块

| 模块 | 范围 |
|---|---|
| moglass-core | 材质、主题入口、场景计数 |
| moglass-optics | AGSL 边界、法线、折射、色散、融合 |
| moglass-blur | 录制、重放、高斯效果缓存 |
| moglass-motion | 指针跟踪、可中断弹簧与形变 |
| moglass-components | 玻璃表面和通用控件 |
| moglass-demo | 43 个展示入口、实验室、性能与 Glasmio 对照 |

音量、亮度演示只改变示例内容。无需 Root、ADB 或无障碍权限。原创代码依照 Apache-2.0 分发。第三方归属见 [NOTICE](NOTICE)。
