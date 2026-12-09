# PDO Viewer · PDO 查看器

查看 Pepakura `.pdo` 文件的三维模型和二维展开图。文件在设备上解析，不会上传。

**作者：冰雨不菜 · 优化：lningningl**

## 下载与安装

**[⬇ 下载安卓 APK v1.0.1](downloads/PDO-Viewer-Android-v1.0.1.apk?raw=true)** · Android 6.0 及以上 · 已签名 · 可离线使用

1. 在安卓手机上登录有权访问此仓库的 GitHub 账号，点上方链接下载 APK。若链接打开的是文件详情页，点 **Download raw file**（下载原始文件）。
2. 从浏览器下载列表或系统「文件」中打开 APK。若系统询问是否允许该来源安装应用，只对你正在使用的浏览器或文件管理器授权，装完可关闭该权限。
3. 打开「PDO 查看器」→「打开文件」，选择已保存到本机的 `.pdo` 文件。建议使用更新后的 Android System WebView。

## Safari / 电脑网页版

- **iPhone / iPad**：用 Safari 打开已部署的 GitHub Pages 链接。当前网页未提供断网启动功能；微信或「文件」的附件预览也不一定能运行脚本。
- **Mac / Windows**：下载 [单文件网页版](docs/index.html?raw=true)，保存后用现代浏览器打开即可离线使用。如果下载链接打开源码页，请用 **Download raw file** 保存，不要直接在 GitHub 的代码预览中运行。

如果还没部署 Pages，仓库维护者可在 **Settings → Pages → Deploy from a branch** 选择 `main` 和 `/docs`，保存后以设置页面显示的访问链接为准。私有仓库是否支持 Pages 取决于账户套餐；不要仅为开启 Pages 就把尚未确认拥有公开发布权限的仓库改成公开。

## 怎么看模型

| 操作 | 电脑 | 手机 |
|---|---|---|
| 旋转三维模型 | 鼠标拖动三维画布 | 单指拖动三维画布 |
| 缩放 | 鼠标滚轮 | 双指捏合或张开 |
| 对照零件 | 点击三维模型或展开图中的零件 | 轻点对应零件 |
| 查看整张展开图 | 点「全览」；「放大」让展开图占满视图 | 同左 |

「贴边」切换展开图的粘贴边显示；「自动排版」重新布置展开零件。若文件本身没有包含展开数据，仍可查看三维模型。

## 开发与构建

网页版入口是 [docs/index.html](docs/index.html)，安卓 WebView 使用同一份 HTML。本机需要 JDK 17、Gradle 8.9、Android SDK Platform 35 和 Build Tools 34.0.0。也可使用 Android Studio 打开 [Android 项目](android/settings.gradle)。

```bash
gradle -p android :app:assembleDebug
```

产物：`android/app/build/outputs/apk/debug/app-debug.apk`。[GitHub Actions](.github/workflows/android.yml) 也可生成调试包。调试包不能覆盖已安装的正式签名版；正式更新须沿用签名密钥并提升 `versionCode`。不要提交签名密钥、密码或私有模型。

## 许可与发布

内嵌的 [Three.js r149](https://github.com/mrdoob/three.js/tree/r149) 使用 MIT 许可，见 [THREE-LICENSE.txt](docs/THREE-LICENSE.txt)。查看器其余源码未在这里另行授予开源许可；设为公开仓库或选择许可证前，请确认你有权发布。项目不附带私有模型文件。
