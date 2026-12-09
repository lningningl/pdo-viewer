# PDO Viewer · PDO 查看器

用于本地查看 Pepakura `.pdo` 文件的三维模型与二维展开图。网页版和安卓端使用同一份 HTML；选择的文件在设备上解析，不会上传。

## 使用

- **桌面**：用现代浏览器打开 [网页版](docs/index.html)，点击「打开文件」或拖入 `.pdo`。拖动三维画布旋转，滚轮缩放。
- **手机**：单指拖动旋转，双指捏合缩放，轻点选零件。iPhone/iPad 建议用 Safari 打开 GitHub Pages 的 HTTPS 链接，而不是在微信或「文件」里预览附件。
- **安卓**：最低 Android 6，建议使用已更新的 Android System WebView。已签名的安装包可作为 GitHub Release 附件单独上传。

## 上传到 GitHub

1. 在 GitHub 创建一个名为 `pdo-viewer` 的空仓库；若暂未确认源码发布权限，先选 **Private**。不要勾选自动添加 README、`.gitignore` 或许可证。
2. 在本项目根目录运行下面的命令，把 `YOUR-USERNAME` 换成你的 GitHub 用户名。如果使用 GitHub Desktop，也可以添加这个本地项目并选择 **Publish repository**。

   ```bash
   git init -b main
   git add .
   git commit -m "Initial PDO Viewer project"
   git remote add origin https://github.com/YOUR-USERNAME/pdo-viewer.git
   git push -u origin main
   ```

   若 Git 提示未设置提交身份，按提示设置自己的 `user.name` 和 `user.email` 后重试提交。网页上传时要上传解压后的文件和目录，而不是把 ZIP 当作源码上传；用 Git 推送可确保隐藏文件也被包含。

3. 要发布网页，在仓库 **Settings → Pages → Build and deployment** 中选择 **Deploy from a branch**，分支选 `main`、目录选 `/docs`，保存后等待部署。项目网址通常为 `https://YOUR-USERNAME.github.io/pdo-viewer/`。私有仓库能否使用 Pages 取决于账户套餐；开启前请确认页面公开范围。
4. 要提供正式安装包，在仓库 **Releases → Draft a new release** 建立 `v1.0.0`，附上之前交付的 `PDO-Viewer-Android.apk`。**不要上传签名密钥、签名密码、私有 PDO 模型或原始聊天附件。**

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
