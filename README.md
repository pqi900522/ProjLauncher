# 投影桌面

## 打包 APK
- GitHub：把本資料夾內容（含隱藏的 .github）推到新的儲存庫，到 Actions 等 APK 工作完成，下載 apk 檔案包。
- 或用 Android Studio 開啟本資料夾，選 Build > Build APK(s)。
GitHub 每次打包的除錯簽章可能不同；更新安裝失敗時請先解除安裝舊版。

## 安裝與設為桌面（投影機需開啟 USB / 網路偵錯）
    adb connect 投影機IP
    adb install -r 檔名.apk
    adb shell am start -n com.proj.launcher/.MainActivity
    adb shell cmd package set-home-activity com.proj.launcher/.MainActivity
    adb shell appops set com.proj.launcher SYSTEM_ALERT_WINDOW allow
最後兩行視 Android 版本而定，舊系統可能不支援。

## 備援（依序嘗試）
1. 設定 > 設為預設桌面
2. 設定 > 啟用 Home 鍵備援（部分機型的 Home 鍵無法攔截）
3. 停用原廠桌面。請先確認本桌面能正常開啟，且 ADB 連得上。
先查目前桌面的套件名稱（按過 Home 後執行）：
    adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
停用：
    adb shell pm disable-user --user 0 原廠套件名
還原：
    adb shell pm enable 原廠套件名
有些原廠桌面兼管訊號源或梯形校正，停用後若功能消失請立即還原。
