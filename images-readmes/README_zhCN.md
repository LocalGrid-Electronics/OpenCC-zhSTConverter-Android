<img width="200" alt="icon-rounded" src="https://github.com/LocalGrid-Electronics/OpenCC-zhSTConverter-Android/blob/1/images-readmes/LocalGrid-STC-icon-Rounded.png" />

# LocalGrid OpenCC 简繁转换 (STC)

> 此仓库是为 Android 编写的 Kotlin 版本, Windows 版将会在未来推出, 请期待 STC for Windows.

> 此仓库所含所有内容遵循 Apache2.0

返回繁體中文 README: [[點擊]](https://github.com/LocalGrid-Electronics/OpenCC-zhSTConverter-Android)

### 功能:

1. 在支援 AOSP 长按文字选单的应用中, 可以在选单选择 "简繁互换", 将目前选中文字复制到剪切板, 需要您自行贴上或取代原文

2. 不支援的应用中, 可选择开启悬浮窗转换, 也可以将悬浮窗开启/关闭按钮添加至快速设定 (下拉控制中心), 复制文字并点击悬浮按钮即​​可选择将转换完成之内容复制至剪切板
3. 若以上两种都不喜欢, 也可以开启应用, 在最上方的输入框中输入文字, 下方选取转换方向和方案, 点击转换即可

### 目的:

- STC 旨在希望以非系统组件形式尽可能实现 IOS 在选中中文时的 "简->繁 / 繁->简" 功能, 但由于 Android 部份应用适配, 所以直至目前只实现 "将复制的文字转换并将转换完成之内容复制到剪切板" 一功能

### 使用:

- 系统版本需要在 android 7.0 (minAPI 24) -> 低于 Android 7 无法安装, 不过可以由你自行编译
- 目标版本 android 16 (minAPI 36) -> 普通用户不用管这项

1. 下载并安装你喜欢的版本, 每个 Release 在功能或介面也许会有差异, 选择您喜欢的即可

---

2. 您已经可以开始使用:

- 在应用内转换
- 设定 OpenCC 转换方案
- 设定介面显示语言
- 更改悬浮球相关设定

<img height="1000" alt="Screenshot_20261207_224950_STConverter" src="https://github.com/user-attachments/assets/59d88e62-bea0-4149-a0cd-0e26990a378f" />

---

- 在支援的应用中, 长按选中中文字并转换 (支援测试应用:Chrome)

<img height="600" alt="Screenshot_20261207_225552_Chrome" src="https://github.com/user-attachments/assets/238f75e4-3a66-431c-b476-bbc86c10f939" />

---

3. 如果您要使用悬浮窗转换, 请点击应用中的 "开启悬浮窗"

- 若您首次使用, 会将您跳转至权限管理页, 请授予 "显示在应用上层" 权限, 然后返回并再次点击开启即可
- 悬浮球会在您的荧幕中显示, 如果您觉得它在中间阻碍视野, 在应用中调整其透明度 (关闭并重启悬浮球生效), 也可以将其拖拽到荧幕边缘, 它会隐藏一半并减少透明度
- 悬浮球轻点开启转换面板, 再次轻点关闭面板, 长按悬浮球则会关闭悬浮球
- 现在您可以复制一段中文字, 并点击悬浮球, 在唤出的面板中查看转换内容是否正确, 随后按下右下角"复制并关闭"按钮, 转换的内容会复制到您的剪切板, 面板会关闭, 您只需要手动贴上剪切板内文字即可

<img height="600" alt="Screenshot_20261207_225119_Simplenote" src="https://github.com/user-attachments/assets/588875bf-8772-42f9-8023-1021234e7728" />

---

4. 您可以设定有关悬浮转换的提示和开启方式

- 在快速面板中找到 "简繁翻译" (不同语言或许有差异), 将磁贴添加至android快速设定, 当您需要时下来面板点一下, 悬浮球就会出现, 再次点击悬浮球便会关闭
- 如果您不清楚自己是否复制成功, 可以在应用中启用 "Toast 提示", 若您发现 Toast 有时出现有时没有, 可以将下方 "启用自绘 Toast" 开关也开启, 这样便会使用应用创建的 Toast

> 这受到某些应用的影响, 某些应用无法正确显示 Android 系统提供的 Toast, 所以才以 "自绘 Toast" 作为兼容选项

---

这是一个功能相当简单的应用, 上述便是全部使用方法.

愿你今日愉快 ^^).
