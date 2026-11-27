-keep class jp.co.anshal.mdm.dpc.mute.UserService {
    public <init>(android.content.Context);
}

-keep class jp.co.anshal.mdm.dpc.mute.IUserService { *; }
-keep class jp.co.anshal.mdm.dpc.mute.IUserService$* { *; }
-keep class jp.co.anshal.mdm.dpc.mute.LauncherAlias { *; }

-dontwarn android.app.ActivityThread