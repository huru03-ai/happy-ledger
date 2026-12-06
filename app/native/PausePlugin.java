package io.github.huru03ai.happyledger;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONArray;
import org.json.JSONObject;

/** Schedules the 20-second "pause" screen at the times the web page sends. */
@CapacitorPlugin(name = "Pause")
public class PausePlugin extends Plugin {
    static final String PREFS = "pause";
    static final int MAX = 14;

    @PluginMethod
    public void schedule(PluginCall call) {
        JSArray items = call.getArray("items", new JSArray());
        Context ctx = getContext();
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("items", items.toString()).apply();
        setAlarms(ctx, items);
        call.resolve();
    }

    @PluginMethod
    public void status(PluginCall call) {
        JSObject r = new JSObject();
        r.put("overlay", Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(getContext()));
        call.resolve(r);
    }

    @PluginMethod
    public void openOverlaySettings(PluginCall call) {
        Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getContext().getPackageName()));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(i);
        call.resolve();
    }

    @PluginMethod
    public void test(PluginCall call) {
        Intent i = new Intent(getContext(), PauseActivity.class);
        i.putExtra("sound", call.getBoolean("sound", true));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(i);
        call.resolve();
    }

    /** Writes the records to Downloads/HappyLedger so they survive uninstalling the app. */
    @PluginMethod
    public void backup(PluginCall call) {
        String name = call.getString("name", "happy-ledger-backup.json");
        String json = call.getString("json", "");
        if (Build.VERSION.SDK_INT < 29) { call.reject("old android"); return; }
        try {
            ContentResolver cr = getContext().getContentResolver();
            Uri col = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
            String dir = Environment.DIRECTORY_DOWNLOADS + "/HappyLedger/";
            Uri uri = null;
            try (Cursor c = cr.query(col, new String[]{MediaStore.Downloads._ID},
                    MediaStore.Downloads.DISPLAY_NAME + "=? AND " + MediaStore.Downloads.RELATIVE_PATH + "=?",
                    new String[]{name, dir}, null)) {
                if (c != null && c.moveToFirst()) uri = Uri.withAppendedPath(col, String.valueOf(c.getLong(0)));
            }
            if (uri == null) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.Downloads.DISPLAY_NAME, name);
                v.put(MediaStore.Downloads.MIME_TYPE, "application/json");
                v.put(MediaStore.Downloads.RELATIVE_PATH, dir);
                uri = cr.insert(col, v);
            }
            try (OutputStream os = cr.openOutputStream(uri, "wt")) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }
            call.resolve();
        } catch (Exception e) {
            call.reject(e.getMessage());
        }
    }

    static void setAlarms(Context ctx, JSONArray items) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        for (int k = 0; k < MAX; k++) am.cancel(pending(ctx, k, true));
        long now = System.currentTimeMillis();
        for (int k = 0; k < Math.min(items.length(), MAX); k++) {
            JSONObject o = items.optJSONObject(k);
            if (o == null) continue;
            long at = o.optLong("at");
            if (at <= now) continue;
            Intent intent = new Intent(ctx, PauseReceiver.class);
            intent.putExtra("sound", o.optBoolean("sound", true));
            PendingIntent pi = PendingIntent.getBroadcast(ctx, k, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }

    static PendingIntent pending(Context ctx, int k, boolean sound) {
        Intent intent = new Intent(ctx, PauseReceiver.class);
        intent.putExtra("sound", sound);
        return PendingIntent.getBroadcast(ctx, k, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void restore(Context ctx) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try { setAlarms(ctx, new JSONArray(p.getString("items", "[]"))); } catch (Exception ignored) {}
    }
}
