package jp.co.anshal.mdm.dpc.mute;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

public class AppPrefsActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean hidden = LauncherVisibility.setVisible(this, false);
        Toast.makeText(this, hidden ? R.string.toast_launcher_hidden : R.string.toast_failed, Toast.LENGTH_SHORT).show();
        finish();
    }
}
