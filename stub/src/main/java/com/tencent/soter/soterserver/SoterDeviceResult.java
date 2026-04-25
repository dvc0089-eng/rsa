package com.tencent.soter.soterserver;

import android.os.Parcel;
import android.os.Parcelable;

/** Result of {@link ISoterService#getDeviceId}: a SOTER-managed unique device identifier. */
public final class SoterDeviceResult implements Parcelable {
    public int resultCode;
    public String deviceId;

    public SoterDeviceResult() {}

    protected SoterDeviceResult(Parcel in) {
        readFromParcel(in);
    }

    public final void readFromParcel(Parcel in) {
        resultCode = in.readInt();
        deviceId = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(resultCode);
        dest.writeString(deviceId);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<SoterDeviceResult> CREATOR =
            new Creator<SoterDeviceResult>() {
                @Override
                public SoterDeviceResult createFromParcel(Parcel in) {
                    return new SoterDeviceResult(in);
                }

                @Override
                public SoterDeviceResult[] newArray(int size) {
                    return new SoterDeviceResult[size];
                }
            };
}
