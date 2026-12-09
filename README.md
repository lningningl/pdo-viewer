# PDO Viewer · PDO 查看器

用于本地查看 Pepakura `.pdo` 文件的三维模型与二维展开图。网页版和安卓端使用同一份 HTML；选择的文件在设备上解析，不会上传。

## 使用

- **桌面**：用网页浏览器打开 [网页版](docs/index.html)，点击「打开文件」或拖入 `.pdo`。拖动三维画布旋转，滚轮缩放。
- **手机**：单指拖动旋转，双指捏合缩放，轻点选零件。iPhone/iPad 建议用 Safari 打开 GitHub Pages 的 HTTPS 链接，而不是在微信或「文件」里预览附件。
- **安卓**：最低 Android 6，建议使用已更新的 Android System WebView。已签名的安装包可作为 GitHub Release 附件单独上传。

## Android 构建

本机需要 JDK 17、Gradle 8.9、Android SDK Platform 35 和 Build Tools 34.0.0。也可以在 Android Studio 打开 [Android 项目](android/settings.gradle)。

```bash
gradle -p android :app:assembleDebug
```

产物：`android/app/build/outputs/apk/debug/app-debug.apk`。在 GitHub 仓库的 **Actions → Build Android debug APK** 也可构建并下载 Artifact。这里生成的是调试包，不用于覆盖原先用正式密钥签名的安装包；发布更新请用同一签名密钥并提升 `versionCode`。

## 目录

- [docs/index.html](docs/index.html)：含 Three.js 的单文件网页版，亦是 Android 打包使用的资源。
- [AndroidManifest.xml](android/app/src/main/AndroidManifest.xml)：安卓应用清单，不声明网络或广泛存储权限。
- [android.yml](.github/workflows/android.yml)：GitHub Actions 调试包构建配置。

## 许可与发布

内嵌的 [Three.js r149](https://github.com/mrdoob/three.js/tree/r149) 使用 MIT 许可，见 [THREE-LICENSE.txt](docs/THREE-LICENSE.txt)。查看器其余源码未在这里另行授予开源许可；设为公开仓库或选择许可证前，请确认你有权发布这些源码。项目不附带私有模型文件。
