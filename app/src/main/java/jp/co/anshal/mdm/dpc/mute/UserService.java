package jp.co.anshal.mdm.dpc.mute;

import android.app.admin.DevicePolicyManager;
import android.content.Context;

import com.rosan.dhizuku.shared.DhizukuVariables;

public class UserService extends IUserService.Stub {
    private final DevicePolicyManager devicePolicyManager;

    public UserService(Context context) {
        devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
    }

    @Override
    public boolean isMasterVolumeMuted() {
        return devicePolicyManager.isMasterVolumeMuted(DhizukuVariables.COMPONENT_NAME);
    }

    @Override
    public boolean toggleMasterVolumeMuted() {
        boolean muted = !devicePolicyManager.isMasterVolumeMuted(DhizukuVariables.COMPONENT_NAME);
        devicePolicyManager.setMasterVolumeMuted(DhizukuVariables.COMPONENT_NAME, muted);
        return muted;
    }

    @Override
    public void setMasterVolumeMuted(boolean muted) {
        devicePolicyManager.setMasterVolumeMuted(DhizukuVariables.COMPONENT_NAME, muted);
    }
}
