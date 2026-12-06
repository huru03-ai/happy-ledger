package io.github.huru03ai.happyledger;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class PauseReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            PausePlugin.restore(ctx);
            return;
        }
        Intent i = new Intent(ctx, PauseActivity.class);
        i.putExtra("sound", intent.getBooleanExtra("sound", true));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try { ctx.startActivity(i); } catch (Exception ignored) {}
    }
}
