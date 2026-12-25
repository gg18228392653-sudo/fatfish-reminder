# 大肥鱼提醒

Android 课表、待办与提醒应用。源码位于 `patch/src`，APK 组装与 DEX 补丁位于 `ui-refresh`。

## 构建环境

- JDK 17
- Android SDK Platform 34
- Python 3
- Android SDK build-tools 34

本地签名材料保存在工作区外的 `../signing`，不纳入本仓库。

首次重建需设置 `BASE_APK`，指向原始 1.3 APK 基线。仓库默认查找本地的 `baseline/base-local.apk` 和区外集中归档；公开仓库不包含基线 APK。

## 构建

```powershell
./ui-refresh/scripts/build.ps1
```

可用环境变量覆盖工具位置：`JAVA_HOME`、`ANDROID_HOME`、`FATFISH_TOOLS`、`PYTHON`、`BASE_APK` 与 `SIGNING_DIR`。

APK 默认生成至 `ui-refresh/build/release.apk`。仓库推送由 `tools/publish-release.py` 完成，Release 仅上传已签名 APK 与 SHA-256 文件。

## 应用内更新

更新检查读取 `release.json` 中的 GitHub 仓库。正式发布需要 `versionName` 和 `versionCode` 与 APK 清单一致，Git tag 使用 `v版本名-code版本号`，APK 资产使用 `fatfish-reminder.apk`。用户确认后下载并完成完整性、包名、版本和签名校验，再打开系统安装器。
