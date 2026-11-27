package jp.co.anshal.mdm.dpc.mute;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class UnmuteReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        PendingResult pendingResult = goAsync();
        try {
            MasterMute.setMuted(context.getApplicationContext(), false, true, (muted, available) -> pendingResult.finish());
        } catch (Throwable ignored) {
            pendingResult.finish();
        }
    }
}
