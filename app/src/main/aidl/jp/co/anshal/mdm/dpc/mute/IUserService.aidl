package jp.co.anshal.mdm.dpc.mute;

interface IUserService {
    boolean isMasterVolumeMuted() = 21;
    boolean toggleMasterVolumeMuted() = 22;
    void setMasterVolumeMuted(boolean muted) = 23;
}
