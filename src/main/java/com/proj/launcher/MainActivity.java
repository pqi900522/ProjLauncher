package com.proj.launcher;
import android.animation.*;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.*;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
  static class App { String pkg, label; Intent intent; Drawable art; boolean banner; int color; }
  private static final int[][] BG = {{0xFF0F1B3D,0xFF05060D},{0xFF3A1C4A,0xFF0B0713},{0xFF0D3B3A,0xFF040D10},{0xFF4A2A1E,0xFF0F0807}};
  private static final String[] BG_NAMES = {"深海藍","暮光紫","極光綠","暖夕橙"};
  private final List<App> apps = new ArrayList<>();
  private SharedPreferences prefs;
  private ImageView wallpaper;
  private View glow;
  private LinearLayout row;
  private TextView greet, clock, date, net, title;
  private float u;
  private int tint = 0xFF335599;
  private ValueAnimator tintAnim;
  private String focusPkg;

  private final BroadcastReceiver status = new BroadcastReceiver() {
    @Override public void onReceive(Context c, Intent i) { refreshStatus(); }
  };
  private final BroadcastReceiver packages = new BroadcastReceiver() {
    @Override public void onReceive(Context c, Intent i) { loadApps(); }
  };

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    prefs = getSharedPreferences("p", 0);
    u = getResources().getDisplayMetrics().heightPixels / 1080f;
    FrameLayout root = new FrameLayout(this);
    wallpaper = new ImageView(this);
    wallpaper.setScaleType(ImageView.ScaleType.CENTER_CROP);
    root.addView(wallpaper, -1, -1);
    glow = new View(this);
    root.addView(glow, -1, -1);

    LinearLayout left = new LinearLayout(this);
    left.setOrientation(LinearLayout.VERTICAL);
    greet = text(40); clock = text(132); date = text(32);
    clock.setTypeface(Typeface.create("sans-serif-light", 0));
    left.addView(greet); left.addView(clock); left.addView(date);
    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT);
    lp.setMargins(px(96), px(64), 0, 0);
    root.addView(left, lp);

    LinearLayout right = new LinearLayout(this);
    net = pill(new View.OnClickListener() { public void onClick(View v) { open(Settings.ACTION_WIFI_SETTINGS); } });
    TextView set = pill(new View.OnClickListener() { public void onClick(View v) { settings(); } });
    set.setText("設定");
    right.addView(net); right.addView(set);
    lp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.RIGHT);
    lp.setMargins(0, px(64), px(96), 0);
    root.addView(right, lp);

    title = text(56);
    lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.LEFT);
    lp.setMargins(px(96), 0, 0, px(370));
    root.addView(title, lp);

    HorizontalScrollView scroll = new HorizontalScrollView(this);
    scroll.setHorizontalScrollBarEnabled(false);
    scroll.setBackground(round(0x26FFFFFF, 44));
    scroll.setClipToPadding(false);
    scroll.setClipChildren(false);
    scroll.setPadding(px(40), px(40), px(40), px(40));
    row = new LinearLayout(this);
    row.setClipChildren(false);
    scroll.addView(row);
    lp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
    lp.setMargins(px(56), 0, px(56), px(56));
    root.addView(scroll, lp);
    setContentView(root);

    applyWallpaper();
    setGlow(tint);
    IntentFilter f = new IntentFilter(Intent.ACTION_TIME_TICK);
    f.addAction(Intent.ACTION_TIME_CHANGED);
    f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
    f.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
    registerReceiver(status, f);
    f = new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
    f.addAction(Intent.ACTION_PACKAGE_REMOVED);
    f.addAction(Intent.ACTION_PACKAGE_CHANGED);
    f.addDataScheme("package");
    registerReceiver(packages, f);
    loadApps();
  }

  @Override protected void onResume() {
    super.onResume();
    getWindow().getDecorView().setSystemUiVisibility(5894); // 沉浸全螢幕
    refreshStatus();
  }
  @Override protected void onDestroy() {
    unregisterReceiver(status); unregisterReceiver(packages);
    super.onDestroy();
  }
  @Override public void onBackPressed() {} // 桌面不退出
  @Override public boolean onKeyUp(int k, KeyEvent e) {
    if (k == KeyEvent.KEYCODE_MENU || k == KeyEvent.KEYCODE_SETTINGS) { settings(); return true; }
    return super.onKeyUp(k, e);
  }

  private int px(float v) { return Math.round(v * u); }
  private TextView text(float size) {
    TextView t = new TextView(this);
    t.setTextColor(Color.WHITE);
    t.setTextSize(0, px(size));
    t.setShadowLayer(px(8), 0, px(2), 0x80000000);
    return t;
  }
  private GradientDrawable round(int color, float r) {
    GradientDrawable d = new GradientDrawable();
    d.setColor(color); d.setCornerRadius(px(r));
    d.setStroke(Math.max(1, px(2)), 0x33FFFFFF);
    return d;
  }
  private TextView pill(View.OnClickListener click) {
    final TextView t = text(28);
    t.setPadding(px(32), px(16), px(32), px(16));
    t.setBackground(round(0x26FFFFFF, 40));
    t.setFocusable(true);
    t.setOnClickListener(click);
    t.setOnFocusChangeListener(new View.OnFocusChangeListener() {
      public void onFocusChange(View v, boolean on) { t.setBackground(round(on ? 0x80FFFFFF : 0x26FFFFFF, 40)); }
    });
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
    p.leftMargin = px(20);
    t.setLayoutParams(p);
    return t;
  }

  private void refreshStatus() {
    Date now = new Date();
    int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
    greet.setText(h >= 5 && h < 11 ? "早安" : h >= 11 && h < 18 ? "午安" : "晚安");
    clock.setText(new SimpleDateFormat("HH:mm", Locale.TAIWAN).format(now));
    date.setText(new SimpleDateFormat("M月d日 EEEE", Locale.TAIWAN).format(now));
    NetworkInfo n = ((ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE)).getActiveNetworkInfo();
    net.setText(n == null || !n.isConnected() ? "未連線"
        : n.getType() == ConnectivityManager.TYPE_WIFI ? "Wi-Fi 已連線"
        : n.getType() == ConnectivityManager.TYPE_ETHERNET ? "有線網路" : "已連線");
  }

  private void loadApps() {
    new Thread(new Runnable() { public void run() {
      PackageManager pm = getPackageManager();
      final Map<String, App> found = new HashMap<>();
      for (String cat : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
        for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(cat), 0)) {
          ActivityInfo ai = r.activityInfo;
          if (ai.packageName.equals(getPackageName()) || found.containsKey(ai.packageName)) continue;
          App a = new App();
          a.pkg = ai.packageName;
          a.label = r.loadLabel(pm).toString();
          a.intent = new Intent(Intent.ACTION_MAIN).addCategory(cat).setClassName(a.pkg, ai.name)
              .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
          a.art = ai.loadBanner(pm);
          a.banner = a.art != null;
          if (!a.banner) a.art = r.loadIcon(pm);
          a.color = colorOf(a.art);
          found.put(a.pkg, a);
        }
      }
      runOnUiThread(new Runnable() { public void run() {
        apps.clear(); apps.addAll(found.values()); render();
      }});
    }}).start();
  }

  private int colorOf(Drawable d) {
    Bitmap b = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
    d = d.getConstantState() == null ? d : d.getConstantState().newDrawable().mutate();
    d.setBounds(0, 0, 16, 16);
    d.draw(new Canvas(b));
    float r = 0, g = 0, bl = 0, total = 0;
    float[] hsv = new float[3];
    for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) {
      int c = b.getPixel(x, y);
      if (Color.alpha(c) < 128) continue;
      Color.colorToHSV(c, hsv);
      float w = 0.05f + hsv[1] * hsv[2];
      r += Color.red(c) * w; g += Color.green(c) * w; bl += Color.blue(c) * w; total += w;
    }
    b.recycle();
    return total == 0 ? 0xFF335599 : Color.rgb((int) (r / total), (int) (g / total), (int) (bl / total));
  }

  private List<String> pins() {
    List<String> l = new ArrayList<>();
    for (String s : prefs.getString("pins", "").split(",")) if (!s.isEmpty()) l.add(s);
    return l;
  }
  private void savePins(List<String> l) {
    StringBuilder s = new StringBuilder();
    for (String p : l) s.append(p).append(',');
    prefs.edit().putString("pins", s.toString()).apply();
    render();
  }

  private void render() {
    final List<String> pins = pins();
    final Collator zh = Collator.getInstance(Locale.TAIWAN);
    Collections.sort(apps, new Comparator<App>() { public int compare(App a, App b) {
      int i = pins.indexOf(a.pkg), j = pins.indexOf(b.pkg);
      if (i >= 0 || j >= 0) return i < 0 ? 1 : j < 0 ? -1 : i - j;
      return zh.compare(a.label, b.label);
    }});
    String keep = focusPkg;
    row.removeAllViews();
    View target = null;
    for (final App a : apps) {
      final LinearLayout card = new LinearLayout(this);
      card.setOrientation(LinearLayout.VERTICAL);
      card.setGravity(Gravity.CENTER);
      card.setFocusable(true);
      card.setBackground(round(0x26FFFFFF, 28));
      ImageView icon = new ImageView(this);
      icon.setImageDrawable(a.art);
      card.addView(icon, a.banner ? px(256) : px(120), a.banner ? px(144) : px(120));
      TextView name = text(24);
      name.setText((pins.contains(a.pkg) ? "★ " : "") + a.label);
      name.setSingleLine();
      name.setEllipsize(android.text.TextUtils.TruncateAt.END);
      name.setGravity(Gravity.CENTER);
      name.setPadding(px(12), px(12), px(12), 0);
      card.addView(name, -1, -2);
      card.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
        try { startActivity(a.intent); } catch (Exception e) { toast("無法啟動 " + a.label); }
      }});
      card.setOnLongClickListener(new View.OnLongClickListener() { public boolean onLongClick(View v) {
        List<String> l = pins();
        boolean removed = l.remove(a.pkg);
        if (!removed) l.add(a.pkg);
        focusPkg = a.pkg;
        savePins(l);
        toast(removed ? "已取消置頂" : "已置頂");
        return true;
      }});
      card.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean on) {
        v.animate().scaleX(on ? 1.14f : 1).scaleY(on ? 1.14f : 1).translationZ(on ? px(24) : 0).setDuration(160).start();
        v.setBackground(round(on ? 0x66FFFFFF : 0x26FFFFFF, 28));
        if (on) { focusPkg = a.pkg; title.setText(a.label); fadeTo(a.color); }
      }});
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(px(288), px(216));
      p.setMargins(px(16), 0, px(16), 0);
      row.addView(card, p);
      if (a.pkg.equals(keep) || target == null) target = card;
    }
    if (target != null) target.requestFocus();
  }

  private void setGlow(int c) {
    tint = c;
    GradientDrawable d = new GradientDrawable();
    d.setGradientType(GradientDrawable.RADIAL_GRADIENT);
    d.setGradientRadius(px(1300));
    d.setGradientCenter(0.7f, 0.35f);
    d.setColors(new int[]{(c & 0xFFFFFF) | 0x70000000, c & 0xFFFFFF});
    glow.setBackground(d);
  }
  private void fadeTo(int c) {
    if (tintAnim != null) tintAnim.cancel();
    tintAnim = ValueAnimator.ofObject(new ArgbEvaluator(), tint, c);
    tintAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
      public void onAnimationUpdate(ValueAnimator v) { setGlow((Integer) v.getAnimatedValue()); }
    });
    tintAnim.setDuration(350).start();
  }

  private void applyWallpaper() {
    int i = prefs.getInt("bg", 0);
    if (i < 0) {
      BitmapFactory.Options o = new BitmapFactory.Options();
      String path = new File(getFilesDir(), "bg").getPath();
      o.inJustDecodeBounds = true;
      BitmapFactory.decodeFile(path, o);
      o.inSampleSize = 1;
      while (o.outWidth / o.inSampleSize > 1920 || o.outHeight / o.inSampleSize > 1920) o.inSampleSize *= 2;
      o.inJustDecodeBounds = false;
      Bitmap b = BitmapFactory.decodeFile(path, o);
      if (b != null) { wallpaper.setImageBitmap(b); return; }
      i = 0;
    }
    wallpaper.setImageDrawable(new GradientDrawable(GradientDrawable.Orientation.TL_BR, BG[i]));
  }

  private void settings() {
    final String[] items = {"更換內建背景", "使用自己的圖片", "置頂應用排序", "設為預設桌面", "啟用 Home 鍵備援（無障礙）", "允許開機啟動（顯示在上層）", "系統設定"};
    new AlertDialog.Builder(this).setTitle("設定").setItems(items, new DialogInterface.OnClickListener() {
      public void onClick(DialogInterface d, int w) {
        if (w == 0) chooseBg();
        else if (w == 1) {
          try { startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 1); }
          catch (Exception e) { toast("找不到圖片選擇器，請先安裝檔案管理器"); }
        } else if (w == 2) sortPins();
        else if (w == 3) open(Settings.ACTION_HOME_SETTINGS);
        else if (w == 4) open(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        else if (w == 5) {
          if (android.os.Build.VERSION.SDK_INT >= 23) open(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
          else toast("此系統版本不需要");
        } else open(Settings.ACTION_SETTINGS);
      }
    }).show();
  }
  private void chooseBg() {
    new AlertDialog.Builder(this).setTitle("背景").setItems(BG_NAMES, new DialogInterface.OnClickListener() {
      public void onClick(DialogInterface d, int w) { prefs.edit().putInt("bg", w).apply(); applyWallpaper(); }
    }).show();
  }
  private void sortPins() {
    final List<String> l = new ArrayList<>(), names = new ArrayList<>();
    for (App a : apps) if (pins().contains(a.pkg)) { l.add(a.pkg); names.add(a.label); }
    if (l.isEmpty()) { toast("請先長按應用卡片置頂"); return; }
    new AlertDialog.Builder(this).setTitle("選擇要往前移的應用").setItems(names.toArray(new String[0]), new DialogInterface.OnClickListener() {
      public void onClick(DialogInterface d, int w) {
        if (w > 0) { Collections.swap(l, w, w - 1); savePins(l); }
        sortPins();
      }
    }).setNegativeButton("完成", null).show();
  }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (req != 1 || res != RESULT_OK || data == null || data.getData() == null) return;
    File tmp = new File(getFilesDir(), "bg.tmp");
    try (InputStream in = getContentResolver().openInputStream(data.getData()); OutputStream out = new FileOutputStream(tmp)) {
      byte[] buf = new byte[65536];
      for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
    } catch (Exception e) { toast("圖片讀取失敗"); return; }
    if (tmp.renameTo(new File(getFilesDir(), "bg"))) { prefs.edit().putInt("bg", -1).apply(); applyWallpaper(); }
  }

  private void open(String action) {
    Intent i = new Intent(action);
    if (Settings.ACTION_MANAGE_OVERLAY_PERMISSION.equals(action)) i.setData(Uri.parse("package:" + getPackageName()));
    try { startActivity(i); }
    catch (Exception e) { toast("此投影機沒有這個設定頁，請看 README 的 ADB 方法"); }
  }
  private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
