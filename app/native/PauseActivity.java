package io.github.huru03ai.happyledger;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

/** Full-screen pause: "행복하자" with a 20-second countdown before it can be closed. */
public class PauseActivity extends AppCompatActivity {
    private static final int SECONDS = 20;
    private boolean canClose = false;
    private Ringtone ringtone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean sound = getIntent().getBooleanExtra("sound", true);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(sound);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(Color.parseColor("#0a0a0b"));
        getWindow().setNavigationBarColor(Color.parseColor("#0a0a0b"));

        float dp = getResources().getDisplayMetrics().density;
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0a0a0b"));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("행복하자");
        title.setTextColor(Color.parseColor("#ededef"));
        title.setTextSize(40);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        col.addView(title);

        TextView count = new TextView(this);
        count.setTextColor(Color.parseColor("#7ee0cf"));
        count.setTextSize(18);
        count.setGravity(Gravity.CENTER);
        count.setPadding(0, (int) (24 * dp), 0, 0);
        col.addView(count);

        Button close = new Button(this);
        close.setText("닫기");
        close.setAllCaps(false);
        close.setTextSize(16);
        close.setTextColor(Color.parseColor("#0a0a0b"));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#ededef"));
        bg.setCornerRadius(12 * dp);
        close.setBackground(bg);
        close.setVisibility(View.INVISIBLE);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams((int) (200 * dp), (int) (52 * dp));
        blp.topMargin = (int) (40 * dp);
        col.addView(close, blp);
        close.setOnClickListener(v -> finish());

        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(col, clp);
        setContentView(root);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (canClose) finish();
            }
        });

        if (sound) {
            try {
                ringtone = RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
                if (ringtone != null) ringtone.play();
            } catch (Exception ignored) {}
        }

        new CountDownTimer(SECONDS * 1000L, 250) {
            @Override
            public void onTick(long left) {
                count.setText(((left + 999) / 1000) + "");
            }

            @Override
            public void onFinish() {
                canClose = true;
                count.setText("");
                close.setVisibility(View.VISIBLE);
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        if (ringtone != null && ringtone.isPlaying()) ringtone.stop();
        super.onDestroy();
    }
}
