package com.cyj.keepawake;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager wm;
    private View view;
    private PowerManager.WakeLock lock;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        int hours = intent != null ? intent.getIntExtra("hours", 0) : 0;
        handler.removeCallbacksAndMessages(null);
        if (view == null) {
            wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            TextView tv = new TextView(this);
            tv.setText("亮屏中·退出 Exit");
            tv.setTextColor(0xFF888888); tv.setTextSize(12);
            tv.setGravity(Gravity.CENTER);
            tv.setBackgroundColor(Color.argb(90, 0, 0, 0)); tv.setPadding(16,8,16,8);
            tv.setOnClickListener(v -> stopSelf());
            view = tv;
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                            | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.TOP | Gravity.END;
            wm.addView(view, p);
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            lock = pm.newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK, "keepawake:dim");
            lock.setReferenceCounted(false);
        }
        if (lock != null && !lock.isHeld()) lock.acquire();
        if (hours > 0) handler.postDelayed(this::stopSelf, hours * 3600_000L);
        return START_STICKY;
    }

    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (view != null && wm != null) { wm.removeView(view); view = null; }
        if (lock != null && lock.isHeld()) lock.release();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
