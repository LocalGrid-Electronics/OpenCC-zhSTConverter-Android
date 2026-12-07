<img width="200" alt="icon-rounded" src="https://github.com/LocalGrid-Electronics/OpenCC-zhSTConverter-Android/blob/1/images-readmes/LocalGrid-STC-icon-Rounded.png" />

# LocalGrid OpenCC 簡繁轉換 (STC)

> 此倉庫是爲 Android 編寫的 Kotlin 版本, Windows 版將會在未來推出, 請期待 STC for Windows.

> 此倉庫所含所有內容遵循 Apache2.0

若需查看簡體中文 README: [[點擊]](https://github.com/LocalGrid-Electronics/OpenCC-zhSTConverter-Android/blob/1/images-readmes/README_zhCN.md)

### 功能:

1. 在支援 AOSP 長按文字選單的應用中, 可以在選單選擇 "簡繁互換", 將目前選中文字複製到剪切板, 需要您自行貼上或取代原文

2. 不支援的應用中, 可選擇開啓懸浮窗轉換, 也可以將懸浮窗開啓/關閉按鈕添加至快速設定 (下拉控制中心), 複製文字並點擊懸浮按鈕即可選擇將轉換完成之內容複製至剪切板
3. 若以上兩種都不喜歡, 也可以開啓應用, 在最上方的輸入框中輸入文字, 下方選取轉換方向和方案, 點擊轉換即可

### 目的:

- STC 旨在希望以非系統組件形式儘可能實現 IOS 在選中中文時的 "簡->繁 / 繁->簡" 功能, 但由於 Android 部份應用適配, 所以直至目前只實現 "將複製的文字轉換並將轉換完成之內容複製到剪切板" 一功能

### 使用:

- 系統版本需要在 android 7.0 (minAPI 24) -> 低於 Android 7 無法安裝, 不過可以由你自行編譯
- 目標版本 android 16 (minAPI 36) -> 普通用戶不用管這項

1. 下載並安裝你喜歡的版本, 每個 Release 在功能或介面也許會有差異, 選擇您喜歡的即可

---

2. 您已經可以開始使用:

- 在應用內轉換
- 設定 OpenCC 轉換方案
- 設定介面顯示語言
- 更改懸浮球相關設定

<img height="1000" alt="Screenshot_20261207_224950_STConverter" src="https://github.com/user-attachments/assets/59d88e62-bea0-4149-a0cd-0e26990a378f" />

---

- 在支援的應用中, 長按選中中文字並轉換 (支援測試應用:Chrome)

<img height="600" alt="Screenshot_20261207_225552_Chrome" src="https://github.com/user-attachments/assets/238f75e4-3a66-431c-b476-bbc86c10f939" />

---

3. 如果您要使用懸浮窗轉換, 請點擊應用中的 "開啟懸浮窗"

- 若您首次使用, 會將您跳轉至權限管理頁, 請授予 "顯示在應用上層" 權限, 然後返回並再次點擊開啟即可
- 懸浮球會在您的熒幕中顯示, 如果您覺得它在中間阻礙視野, 在應用中調整其透明度 (關閉並重啓懸浮球生效), 也可以將其拖拽到熒幕邊緣, 它會隱藏一半並減少透明度
- 懸浮球輕點開啓轉換面板, 再次輕點關閉面板, 長按懸浮球則會關閉懸浮球
- 現在您可以複製一段中文字, 並點擊懸浮球, 在喚出的面板中查看轉換內容是否正確, 隨後按下右下角"複製並關閉"按鈕, 轉換的內容會複製到您的剪切板, 面板會關閉, 您只需要手動貼上剪切板內文字即可

<img height="600" alt="Screenshot_20261207_225119_Simplenote" src="https://github.com/user-attachments/assets/588875bf-8772-42f9-8023-1021234e7728" />

---

4. 您可以設定有關懸浮轉換的提示和開啓方式

- 在快速面板中找到 "簡繁翻譯" (不同語言或許有差異), 將磁貼添加至android快速設定, 當您需要時下來面板點一下, 懸浮球就會出現, 再次點擊懸浮球便會關閉
- 如果您不清楚自己是否複製成功, 可以在應用中啓用 "Toast 提示", 若您發現 Toast 有時出現有時沒有, 可以將下方 "啓用自繪 Toast" 開關也開啓, 這樣便會使用應用創建的 Toast

> 這受到某些應用的影響, 某些應用無法正確顯示 Android 系統提供的 Toast, 所以才以 "自繪 Toast" 作爲兼容選項

---

這是一個功能相當簡單的應用, 上述便是全部使用方法.

願你今日愉快 ^^).












