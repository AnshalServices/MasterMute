package jp.co.anshal.mdm.dpc.mute;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.UserManager;
import android.widget.Toast;

import com.rosan.dhizuku.api.Dhizuku;
import com.rosan.dhizuku.api.DhizukuRequestPermissionListener;
import com.rosan.dhizuku.api.DhizukuUserServiceArgs;
import com.rosan.dhizuku.shared.DhizukuVariables;

import java.util.ArrayList;
import java.util.List;

final class MasterMute {
    interface Callback {
        void onResult(boolean muted, boolean available);
    }
    private interface ServiceCallback {
        void onService(IUserService service);
    }
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String DHIZUKU_PACKAGE = DhizukuVariables.OFFICIAL_PACKAGE_NAME;
    private static final String MARKET_URI = "market://details?id=" + DHIZUKU_PACKAGE;
    private static final String GITHUB_URI = "https://github.com/iamr0s/Dhizuku/releases/latest";
    private static final String DISALLOW_UNMUTE_DEVICE = "disallow_unmute_device";
    private static final long BIND_TIMEOUT_MS = 10_000L;
    private static IUserService sService;
    private static boolean sBinding;
    private static final List<ServiceCallback> sPending = new ArrayList<>();
    private static volatile boolean sHasLastKnownMuted;
    private static volatile boolean sLastKnownMuted;

    private MasterMute() {
    }

    static boolean isInstalled(Context context) {
        try {
            context.getPackageManager().getPackageInfo(DHIZUKU_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException ignored) {
            return false;
        }
    }

    static boolean isActivated(Context context) {
        Context app = context.getApplicationContext();
        return isInstalled(app) && initialize(app);
    }

    static boolean canToggle(Context context) {
        Context app = context.getApplicationContext();
        return isActivated(app) && hasPermission();
    }

    static void requestPermissions(Context context, Runnable onFinished) {
        Context app = context.getApplicationContext();
        Runnable finished = onFinished != null ? onFinished : () -> {};
        if (!isInstalled(app)) {
            showToast(app, R.string.toast_dhizuku_not_installed);
            openStore(app);
            finished.run();
            return;
        }
        if (!initialize(app)) {
            finished.run();
            return;
        }
        if (hasPermission()) {
            finished.run();
            return;
        }
        requestPermission(finished, finished);
    }

    static boolean hasLastKnownMuted() {
        return sHasLastKnownMuted;
    }

    static boolean getLastKnownMuted() {
        return sLastKnownMuted;
    }

    static boolean isMasterMuted(Context context) {
        try {
            UserManager userManager = (UserManager) context.getSystemService(Context.USER_SERVICE);
            return userManager != null && userManager.getUserRestrictions().getBoolean(DISALLOW_UNMUTE_DEVICE);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void syncState(Context context) {
        Context app = context.getApplicationContext();
        boolean muted = isMasterMuted(app);
        rememberMuted(muted);
        NotificationHelper.update(app, muted);
    }

    static void toggle(Context context, boolean announceResult, Callback callback) {
        Context app = context.getApplicationContext();
        if (!isInstalled(app)) {
            showToast(app, R.string.toast_dhizuku_not_installed);
            openStore(app);
            notifyResult(callback, false, false);
            return;
        }
        if (!initialize(app)) {
            notifyResult(callback, false, false);
            return;
        }
        if (!hasPermission()) {
            requestPermission(() -> notifyResult(callback, false, false), () -> notifyResult(callback, false, false));
            return;
        }
        withService(app, service -> {
            if (service == null) {
                if (announceResult) {
                    showToast(app, R.string.toast_failed);
                }
                notifyResult(callback, false, false);
                return;
            }
            try {
                boolean muted = service.toggleMasterVolumeMuted();
                rememberMuted(muted);
                notifyResult(callback, muted, true);
                if (announceResult) {
                    showToast(app, muted ? R.string.toast_muted : R.string.toast_unmuted);
                }
                NotificationHelper.update(app, muted);
            } catch (RemoteException | RuntimeException ignored) {
                sService = null;
                if (announceResult) {
                    showToast(app, R.string.toast_failed);
                }
                notifyResult(callback, false, false);
            }
        });
    }

    static void setMuted(Context context, boolean muted, boolean announceResult, Callback callback) {
        Context app = context.getApplicationContext();
        if (!isInstalled(app) || !initialize(app) || !hasPermission()) {
            NotificationHelper.update(app, false);
            notifyResult(callback, false, false);
            return;
        }
        withService(app, service -> {
            if (service == null) {
                NotificationHelper.update(app, false);
                if (announceResult) {
                    showToast(app, R.string.toast_failed);
                }
                notifyResult(callback, false, false);
                return;
            }
            try {
                service.setMasterVolumeMuted(muted);
                rememberMuted(muted);
                notifyResult(callback, muted, true);
                if (announceResult) {
                    showToast(app, muted ? R.string.toast_muted : R.string.toast_unmuted);
                }
                NotificationHelper.update(app, muted);
            } catch (RemoteException | RuntimeException ignored) {
                sService = null;
                NotificationHelper.update(app, false);
                if (announceResult) {
                    showToast(app, R.string.toast_failed);
                }
                notifyResult(callback, false, false);
            }
        });
    }

    static void queryMuted(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        if (!isInstalled(app) || !initialize(app) || !hasPermission()) {
            notifyResult(callback, false, false);
            return;
        }
        withService(app, service -> {
            if (service == null) {
                notifyResult(callback, false, false);
                return;
            }
            try {
                boolean muted = service.isMasterVolumeMuted();
                rememberMuted(muted);
                notifyResult(callback, muted, true);
                NotificationHelper.update(app, muted);
            } catch (RemoteException | RuntimeException ignored) {
                sService = null;
                notifyResult(callback, false, false);
            }
        });
    }

    private static boolean initialize(Context context) {
        try {
            return Dhizuku.init(context);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasPermission() {
        try {
            return Dhizuku.isPermissionGranted();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void requestPermission(Runnable onGranted, Runnable onDenied) {
        try {
            Dhizuku.requestPermission(new DhizukuRequestPermissionListener() {
                @Override
                public void onRequestPermission(int grantResult) {
                    MAIN.post(() -> {
                        if (grantResult == PackageManager.PERMISSION_GRANTED) {
                            onGranted.run();
                        } else {
                            onDenied.run();
                        }
                    });
                }
            });
        } catch (Throwable ignored) {
            onDenied.run();
        }
    }

    private static DhizukuUserServiceArgs userServiceArgs(Context context) {
        return new DhizukuUserServiceArgs(new ComponentName(context, UserService.class));
    }

    private static void withService(Context context, ServiceCallback callback) {
        IUserService service = sService;
        if (service != null && isAlive(service)) {
            callback.onService(service);
            return;
        }
        sService = null;
        sPending.add(callback);
        if (sBinding) {
            return;
        }
        sBinding = true;
        ServiceConnection connection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder binder) {
                IUserService connected = IUserService.Stub.asInterface(binder);
                sService = connected;
                sBinding = false;
                deliverPending(connected);
            }
            @Override
            public void onServiceDisconnected(ComponentName name) {
                sService = null;
                sBinding = false;
                deliverPending(null);
            }
        };
        try {
            Dhizuku.stopUserService(userServiceArgs(context));
        } catch (Throwable ignored) {
        }
        try {
            Dhizuku.bindUserService(userServiceArgs(context), connection, BIND_TIMEOUT_MS, (name, reason, cause) -> {
                sService = null;
                sBinding = false;
                deliverPending(null);
            });
        } catch (Throwable ignored) {
            sBinding = false;
            deliverPending(null);
        }
    }

    private static boolean isAlive(IUserService service) {
        try {
            return service.asBinder().isBinderAlive();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void deliverPending(IUserService service) {
        List<ServiceCallback> pending = new ArrayList<>(sPending);
        sPending.clear();
        for (ServiceCallback callback : pending) {
            callback.onService(service);
        }
    }

    private static void rememberMuted(boolean muted) {
        sLastKnownMuted = muted;
        sHasLastKnownMuted = true;
    }

    private static void notifyResult(Callback callback, boolean muted, boolean available) {
        if (callback != null) {
            callback.onResult(muted, available);
        }
    }

    static void showToast(Context context, int resId) {
        Toast.makeText(context, context.getString(resId), Toast.LENGTH_SHORT).show();
    }

    static void openStore(Context context) {
        Intent market = new Intent(Intent.ACTION_VIEW, Uri.parse(MARKET_URI));
        market.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(market);
            return;
        } catch (ActivityNotFoundException | SecurityException ignored) {
        }
        Intent github = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URI));
        github.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(github);
        } catch (ActivityNotFoundException | SecurityException ignored) {
        }
    }
}
