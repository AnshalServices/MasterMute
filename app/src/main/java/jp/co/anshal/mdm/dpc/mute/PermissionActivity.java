package jp.co.anshal.mdm.dpc.mute;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class PermissionActivity extends Activity {
    private static final int REQUEST_NOTIFICATIONS = 1;
    private static final long TIMEOUT_MS = 18_000L; // Dhizuku:15sec + 3sec
    private boolean mProceeded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        new Handler(Looper.getMainLooper()).postDelayed(this::finishAndRemoveTask, TIMEOUT_MS);
        if (NotificationHelper.shouldAskPermission(this)) {
            NotificationHelper.markPermissionAsked(this);
            try {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
            } catch (RuntimeException ignored) {
                proceed();
            }
        } else {
            proceed();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATIONS) {
            proceed();
        }
    }

    private void proceed() {
        if (mProceeded) {
            return;
        }
        mProceeded = true;
        MasterMute.requestPermissions(this, this::finishAndRemoveTask);
    }
}
