package com.tencent.soter.soterserver;

import android.os.Parcel;
import android.os.Parcelable;

/** Generic key/value pair used by {@link ISoterService#getExtraParam}. */
public final class SoterExtraParam implements Parcelable {
    public int resultCode;
    public String value;

    public SoterExtraParam() {}

    protected SoterExtraParam(Parcel in) {
        readFromParcel(in);
    }

    public final void readFromParcel(Parcel in) {
        resultCode = in.readInt();
        value = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(resultCode);
        dest.writeString(value);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<SoterExtraParam> CREATOR =
            new Creator<SoterExtraParam>() {
                @Override
                public SoterExtraParam createFromParcel(Parcel in) {
                    return new SoterExtraParam(in);
                }

                @Override
                public SoterExtraParam[] newArray(int size) {
                    return new SoterExtraParam[size];
                }
            };
}
