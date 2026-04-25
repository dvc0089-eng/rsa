// ISoterService.aidl
//
// SOTER server AIDL interface as decompiled from the on-device APK at
// /system_ext/app/SoterService/SoterService.apk (com.tencent.soter.soterserver,
// versionCode 10001, versionName 1.0.1, signed by OnePlus).
//
// Method ordering and signatures must match the device APK exactly so that
// transaction codes (FIRST_CALL_TRANSACTION + N) line up. A re-decompile from
// the user's device confirmed:
//   1  generateAppSecureKey(int)              -> int
//   2  getAppSecureKey(int)                   -> SoterExportResult
//   3  hasAskAlready(int)                     -> boolean
//   4  generateAuthKey(int, String)           -> int
//   5  getAuthKey(int, String)                -> SoterExportResult
//   6  hasAuthKey(int, String)                -> boolean
//   7  removeAuthKey(int, String)             -> boolean
//   8  removeAllAuthKey(int)                  -> boolean
//   9  initSign(int, String, String)          -> SoterSessionResult
//  10  finishSign(long)                       -> SoterSignResult
//  11  getVersion()                           -> int
//  12  getDeviceId()                          -> SoterDeviceResult
//  13  getExtraParam(String)                  -> SoterExtraParam
//
// Note: upstream Tencent open-source SDK declares some of these slightly
// differently (e.g. removeAuthKey returning int, initSigh typo); we follow
// the device APK because that's what TEESimulator must talk to.
package com.tencent.soter.soterserver;

import com.tencent.soter.soterserver.SoterExportResult;
import com.tencent.soter.soterserver.SoterSessionResult;
import com.tencent.soter.soterserver.SoterSignResult;
import com.tencent.soter.soterserver.SoterDeviceResult;
import com.tencent.soter.soterserver.SoterExtraParam;

interface ISoterService {
    int                  generateAppSecureKey(int uid);
    SoterExportResult    getAppSecureKey(int uid);
    boolean              hasAskAlready(int uid);
    int                  generateAuthKey(int uid, String name);
    SoterExportResult    getAuthKey(int uid, String name);
    boolean              hasAuthKey(int uid, String name);
    boolean              removeAuthKey(int uid, String name);
    boolean              removeAllAuthKey(int uid);
    SoterSessionResult   initSign(int uid, String name, String challenge);
    SoterSignResult      finishSign(long session);
    int                  getVersion();
    SoterDeviceResult    getDeviceId();
    SoterExtraParam      getExtraParam(String key);
}
