# VBoard

Android 经典蓝牙 HID 键盘模拟器。将 Android 设备变为蓝牙键盘，远程控制主机（PC、平板、电视等）。

## 技术栈

- 纯 Java，Groovy DSL Gradle 构建
- Android 15 (API 35)，minSdk 28 (Android 9)
- `BluetoothHidDevice` 公开 API（Android 9+）

## 为什么用经典蓝牙而非 BLE

非 root 设备上，BLE HID Peripheral（UUID 0x1812）的广播会被 Android 蓝牙协议栈过滤，导致主机无法发现设备。经典蓝牙的 `BluetoothHidDevice` API 是 Android 9+ 公开接口，无需 root 即可可靠工作。

## 项目架构

```
vboard/
├── bthid-lib/              # HID 连接库（可独立复用）
│   └── HidManager          # 主入口：初始化/连接/发送按键
│   └── HidProfileProxy     # BluetoothHidDevice 代理管理
│   └── HidDeviceCallbackImpl # 蓝牙回调实现
│   └── HidReportSender     # HID 报告发送
│   └── HidReportMap        # HID 报告描述符
│   └── KeyCodeMapper       # ASCII → HID 键码映射
│   └── HidAppRegistrar     # SDP 注册
│   └── HidConnectionService# 前台服务
│   └── HidState            # 状态枚举
│   └── HidCallback         # 回调接口
│   └── util/HidConstants   # HID 常量
│   └── util/PermissionHelper# 权限工具
│
├── bthid-app/              # 应用 UI
│   └── MainActivity        # 三标签页主界面
│   ├── ConnectionFragment  # 连接管理
│   ├── KeyboardFragment    # 虚拟键盘
│   ├── TextInputFragment   # 文本批量发送
│   └── HidViewModel        # ViewModel 桥接
```

## 核心流程

```
getProfileProxy(HID_DEVICE)
  → registerApp(SDPSettings, subclass=0xC0键盘)
  → connect(pairedDevice)
  → sendReport(8字节键盘报告)
```

HID 键盘报告格式（8字节）：

| 字节 | 内容 |
|------|------|
| 0 | 修饰键位掩码（Ctrl/Shift/Alt/GUI 左右各1位） |
| 1 | 保留（0x00） |
| 2-7 | 最多6个同时按下的键码 |

## 库 API（HidManager）

| 方法 | 说明 |
|------|------|
| `initialize()` | 获取蓝牙代理，启动注册 |
| `startConnectionService()` | 启动前台服务 |
| `connect(BluetoothDevice)` | 连接配对主机 |
| `disconnect()` | 断开当前主机 |
| `sendKey(int)` | 单次按键（按下+释放） |
| `sendKeyWithModifier(int, int)` | 按键+修饰键 |
| `sendAsciiString(String)` | 批量发送文本（异步） |
| `sendKeyPress(byte, byte[])` | 原始按下报告（不自动释放） |
| `sendKeyRelease()` | 释放所有键 |
| `registerCallback(HidCallback)` | 注册状态回调 |
| `shutdown()` | 关闭代理和注册 |

## 状态流转

```
IDLE → REGISTERING → REGISTERED → CONNECTING → CONNECTED
                                    ↑           ↓
                                    └── DISCONNECTED
```

## 虚拟键盘布局

```
 Shift | Ctrl | Alt
   1   |  2  |  3  |  4  |  5  |  6  |  7  |  8  |  9  |  0
   Q   |  W  |  E  |  R  |  T  |  Y  |  U  |  I  |  O  |  P
   A   |  S  |  D  |  F  |  G  |  H  |  J  |  K  |  L  |  ;
   Z   |  X  |  C  |  V  |  B  |  N  |  M  |  ,  |  .  |  /
  Esc  | Tab |      Space      | Del | Enter
```

修饰键（Shift/Ctrl/Alt）为切换模式：点击激活，发送按键后自动复位。

## 权限

| 权限 | 用途 | API 级别 |
|------|------|----------|
| `BLUETOOTH` | 经典蓝牙（旧版） | < 31 |
| `BLUETOOTH_ADMIN` | 蓝牙管理（旧版） | < 31 |
| `BLUETOOTH_CONNECT` | 蓝牙操作 | 31+ |
| `FOREGROUND_SERVICE` | 前台服务 | 全版本 |
| `FOREGROUND_SERVICE_CONNECTED_DEVICE` | 连接设备服务类型 | 14+ |

## 使用步骤

1. 在 Android 设备上安装 App
2. 授权蓝牙权限（Android 12+ 需运行时授权）
3. 切到「连接」标签页，点击「开始」
4. 在主机端通过蓝牙配对并连接「VBoard」键盘
5. 切到「键盘」标签页发送按键，或「文本」标签页批量输入

## 构建

```bash
./gradlew assembleDebug
```

需要 JDK 17、Android SDK 35。