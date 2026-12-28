package com.proj.launcher;
import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
public class HomeKeyService extends AccessibilityService {
  private void home() { startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
  @Override protected void onServiceConnected() { home(); }
  @Override protected boolean onKeyEvent(KeyEvent e) {
    if (e.getKeyCode() != KeyEvent.KEYCODE_HOME) return false;
    if (e.getAction() == KeyEvent.ACTION_UP) home();
    return true;
  }
  @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
  @Override public void onInterrupt() {}
}
