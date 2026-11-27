package jp.co.anshal.mdm.dpc.mute;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.TileService;

public class BootReceiver extends BroadcastReceiver {
    private static final long SYNC_DELAY_MS = 5_000L;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }
        Context app = context.getApplicationContext();
        PendingResult pendingResult = goAsync();
        Handler handler = new Handler(Looper.getMainLooper());
        try {
            MasterMute.syncState(app);
        } catch (Throwable ignored) {
        }
        handler.postDelayed(() -> {
            try {
                MasterMute.syncState(app);
                try {
                    TileService.requestListeningState(app, new ComponentName(app, MuteTileService.class));
                } catch (Throwable ignored) {
                }
            } finally {
                pendingResult.finish();
            }
        }, SYNC_DELAY_MS);
    }
}
