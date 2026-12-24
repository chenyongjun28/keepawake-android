package com.cyj.keepawake;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int[] HOURS = {1,2,4,8,12,24};
    private int idx = -1;
    private TextView status;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(60,60,60,60);
        root.setBackgroundColor(0xFF101010);
        TextView title = new TextView(this);
        title.setText("防息屏 KeepAwake"); title.setTextSize(28); title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);
        status = new TextView(this);
        status.setText("点按钮开始，屏幕会变暗但不灭\nTap a button to keep the screen on");
        status.setTextColor(0xFFAAAAAA); status.setGravity(Gravity.CENTER);
        status.setPadding(0,30,0,60);
        Button always = new Button(this);
        always.setText("一直亮屏 Keep awake"); always.setTextSize(22);
        always.setOnClickListener(v -> start(0));
        Button timed = new Button(this);
        timed.setText("定时息屏 Timed"); timed.setTextSize(22);
        timed.setOnClickListener(v -> {
            idx = (idx + 1) % HOURS.length;
            timed.setText("定时息屏 Timed: " + HOURS[idx] + " h");
            start(HOURS[idx]);
        });
        Button stop = new Button(this);
        stop.setText("停止 Stop"); stop.setTextSize(18);
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, OverlayService.class));
            status.setText("已停止 Stopped");
        });
        root.addView(title); root.addView(status);
        root.addView(always); root.addView(timed); root.addView(stop);
        setContentView(root);
    }

    private void start(int hours) {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "先允许悬浮窗权限 Allow overlay permission first", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        Intent i = new Intent(this, OverlayService.class);
        i.putExtra("hours", hours);
        startService(i);
        status.setText(hours == 0 ? "一直亮屏中 Keeping awake; tap overlay to exit"
                : "定时 " + hours + " 小时后息屏 Timed; tap overlay to exit");
        moveTaskToBack(true);
    }
}
