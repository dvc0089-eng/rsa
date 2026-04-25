package com.tencent.soter.soterserver;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * SOTER export result.
 *
 * <p>The on-device APK serializes this as: {@code int resultCode}, {@code byte[] exportData}. The
 * {@code exportData} payload follows the SOTER wire format documented in {@code
 * com.tencent.soter.core.SoterCore#retrieveJsonFromExportedData}: a 4-byte little-endian length
 * prefix, the UTF-8 JSON containing {@code pub_key}, {@code counter}, {@code cpu_id}, {@code uid},
 * {@code certs[]}, followed by the raw signature bytes.
 *
 * <p>This stub mirrors the device APK so that we can {@link #readFromParcel(Parcel)} replies before
 * they reach the SOTER client and re-marshal them after rewriting the certificate chain.
 */
public final class SoterExportResult implements Parcelable {
    public int resultCode;
    public byte[] exportData;

    public SoterExportResult() {}

    protected SoterExportResult(Parcel in) {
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

    public static final Creator<SoterExportResult> CREATOR =
            new Creator<SoterExportResult>() {
                @Override
                public SoterExportResult createFromParcel(Parcel in) {
                    return new SoterExportResult(in);
                }

                @Override
                public SoterExportResult[] newArray(int size) {
                    return new SoterExportResult[size];
                }
            };
}
