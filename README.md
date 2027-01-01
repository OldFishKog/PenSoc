# PenSoc — 手写笔电量显示（小米平板 5 Pro 12.4 / dagu, PixelOS 17）

为 dagu 的手写笔（Xiaomi Smart Pen）提供电量显示与低电量提醒的 system_ext 应用，配合：

- 内核手写笔修复：`android_kernel_xiaomi_sm8250` `dagu-24.0`（`3f3ff0b04`，原厂触控固件 + 16ms hover 去抖）
- 设备树：`android_device_xiaomi_dagu` `lineage-24.0`（`pen-soc` daemon、sepolicy、default-permissions）
- SystemUI 状态栏图标：`dagu-pixelos17` `patches/35-frameworks-base-stylus-battery.diff`
- Settings 入口：`dagu-pixelos17` `patches/36-settings-stylus-entry.diff`

## 功能

- **设置页**（设置 → 已连接的设备 → 手写笔）：MD3 Expressive 风格——Hero 电量卡（大号 %、状态胶囊、进度条）、
  动态 Material You 配色、自绘 M3 开关、MD3 单选对话框
- **始终显示电量** 开关（`Settings.System pen_always_show_battery`，默认 1）：
  开 = 状态栏常显；关 = **仅笔吸附在平板侧面充电触点 / 充电时**显示，拿起即隐藏
- **低电量提醒阈值**（`Settings.System pen_low_battery_threshold`，5/10/15/20%，默认 15%）
- **通知**：低电量（≤ 阈值）、吸附/充电（带进度条）
- **桌面小部件**：2×1 tonal 卡（笔徽 + 电量 + 状态 + 进度条），可缩小为紧凑布局
- **QS 磁贴**：手写笔电量（点击打开设置页）

## 数据来源

`pen-soc` daemon（设备树 `pen/pen-soc.c`，`u:r:pen_soc:s0`）每 5s 读 IDT 充电 IC sysfs
（`reverse_pen_soc`、`reverse_chg_hall3/4`、`reverse_chg_mode`）并发布：

- `persist.sys.pen_soc`（0–100，-1=未知）
- `persist.sys.pen_present`（1=吸附在侧面充电触点）
- `persist.sys.pen_charging`（1=反向充电中）

本应用读取这些属性，并以广播 `com.android.pensoc.action.PEN_STATE_CHANGED` 通知 SystemUI 立即刷新。

## 构建

放在 AOSP 树 `packages/apps/PenSoc`，设备树 `device.mk` 里
`PRODUCT_PACKAGES += pen-soc PenSoc`，并安装 `default-permissions/pensoc.xml`。

```
AndroidManifest.xml  platform 签名、system_ext/priv-app、android:persistent="true"
src/                 PenSocActivity / PenSocUi / PenSocState / PenSocApp / PenSocPrefs /
                     PenSocWidgetProvider / PenSocTileService / M3Switch
res/                 colors(动态 Material You)、drawables、layouts(widget)、strings(en/zh-rCN)
```

依赖 `WRITE_SETTINGS`（platform 签名授予）、`POST_NOTIFICATIONS`、`RECEIVE_BOOT_COMPLETED`。

## 已知限制
- Gboard「系统手写笔手写」停笔 1s 自动清屏提交、桌面搜索框会抢事件（Gboard/桌面行为，与本应用无关）。
