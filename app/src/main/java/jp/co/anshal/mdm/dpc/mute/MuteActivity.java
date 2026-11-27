package jp.co.anshal.mdm.dpc.mute;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

public class MuteActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context app = getApplicationContext();
        if (!MasterMute.isInstalled(app)) {
            MasterMute.showToast(app, R.string.toast_dhizuku_not_installed);
            MasterMute.openStore(app);
            finish();
            return;
        }
        if (!MasterMute.isActivated(app)) {
            MasterMute.showToast(app, R.string.toast_not_activated);
            finish();
            return;
        }
        if (!MasterMute.canToggle(app)) {
            MasterMute.showToast(app, R.string.toast_permission_required);
            startActivity(new Intent(this, PermissionActivity.class));
            finish();
            return;
        }
        if (NotificationHelper.shouldAskPermission(app)) {
            startActivity(new Intent(this, PermissionActivity.class));
            finish();
            return;
        }
        startMuteService();
        finish();
    }

    private void startMuteService() {
        try {
            startService(new Intent(this, MuteService.class));
        } catch (RuntimeException ignored) {
            MasterMute.toggle(getApplicationContext(), false, null);
        }
    }
}
