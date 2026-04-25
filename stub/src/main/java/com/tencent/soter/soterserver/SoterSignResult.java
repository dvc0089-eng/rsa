package com.tencent.soter.soterserver;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Result of {@link ISoterService#finishSign}. {@code exportData} contains the same length-prefixed
 * JSON + signature wire format as {@link SoterExportResult#exportData}.
 */
public final class SoterSignResult implements Parcelable {
    public int resultCode;
    public byte[] exportData;

    public SoterSignResult() {}

    protected SoterSignResult(Parcel in) {
        readFromParcel(in);
    }

    public final void readFromParcel(Parcel in) {
        resultCode = in.readInt();
        exportData = in.createByteArray();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(resultCode);
        dest.writeByteArray(exportData);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<SoterSignResult> CREATOR =
            new Creator<SoterSignResult>() {
                @Override
                public SoterSignResult createFromParcel(Parcel in) {
                    return new SoterSignResult(in);
                }

                @Override
                public SoterSignResult[] newArray(int size) {
                    return new SoterSignResult[size];
                }
            };
}
