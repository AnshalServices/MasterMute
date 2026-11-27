package jp.co.anshal.mdm.dpc.mute;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

public class MuteService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MasterMute.toggle(getApplicationContext(), true, (muted, available) -> stopSelf(startId));
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
