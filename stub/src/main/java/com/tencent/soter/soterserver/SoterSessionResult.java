package com.tencent.soter.soterserver;

import android.os.Parcel;
import android.os.Parcelable;

/** Result of {@link ISoterService#initSign}. Marshalling order matches the on-device APK. */
public final class SoterSessionResult implements Parcelable {
    public int resultCode;
    public long session;

    public SoterSessionResult() {}

    protected SoterSessionResult(Parcel in) {
        readFromParcel(in);
    }

    public final void readFromParcel(Parcel in) {
        resultCode = in.readInt();
        session = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(resultCode);
        dest.writeLong(session);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<SoterSessionResult> CREATOR =
            new Creator<SoterSessionResult>() {
                @Override
                public SoterSessionResult createFromParcel(Parcel in) {
                    return new SoterSessionResult(in);
                }

                @Override
                public SoterSessionResult[] newArray(int size) {
                    return new SoterSessionResult[size];
                }
            };
}
