package org.matrix.TEESimulator.soter

import android.os.SystemProperties
import java.io.File
import java.security.MessageDigest
import org.matrix.TEESimulator.config.ConfigurationManager
import org.matrix.TEESimulator.logging.SystemLogger

/**
 * Stable, deterministic identity used in the SOTER JSON blob ({@code cpu_id} field).
 *
 * <p>Tencent's real OEM SOTER applet derives {@code cpu_id} from a per-chip fused secret inside
 * the TrustZone / Trustonic TEE — we cannot reproduce that exactly. What we *can* do is produce a
 * value that is:
 * <ul>
 *   <li><b>Stable per device</b> — the server-side replay/binding logic must see the same id on
 *       every request, otherwise it will refuse to upload the ASK or invalidate the user's
 *       enrollment.</li>
 *   <li><b>Unique per device</b> — collisions across users would break the per-user binding.</li>
 *   <li><b>Opaque</b> — Tencent only checks shape (64-char hex) and stability, not derivation.</li>
 * </ul>
 *
 * <p>Derivation: {@code SHA-256(ro.serialno || "|" || /proc/cpuinfo MD5)}. The first run persists
 * the result to {@code /data/adb/tricky_store/soter_cpu_id}; subsequent runs read that file so
 * even if the underlying inputs change (e.g. another module spoofs serialno) the SOTER server keeps
 * seeing the original id.
 */
object SoterIdentity {

    private const val FILE_NAME = "soter_cpu_id"

    /** 64-character lowercase hex SHA-256, persisted on first access. */
    val cpuId: String by lazy {
        try {
            val file = File(ConfigurationManager.CONFIG_PATH, FILE_NAME)
            if (file.exists()) {
                val cached = file.readText().trim()
                if (cached.length == 64 && cached.all { it.isLetterOrDigit() }) {
                    SystemLogger.debug("SoterIdentity loaded cached cpu_id")
                    return@lazy cached
                }
                SystemLogger.warning("SoterIdentity cache had unexpected shape, regenerating")
            }

            val computed = computeCpuId()
            file.parentFile?.mkdirs()
            file.writeText(computed)
            SystemLogger.info("SoterIdentity persisted new cpu_id")
            computed
        } catch (t: Throwable) {
            SystemLogger.error("SoterIdentity initialization failed; using volatile fallback", t)
            computeCpuId()
        }
    }

    private fun computeCpuId(): String {
        val serial = SystemProperties.get("ro.serialno", "")
        val cpuInfoMd5 =
            try {
                val data = File("/proc/cpuinfo").readBytes()
                MessageDigest.getInstance("MD5").digest(data).joinToString("") { "%02x".format(it) }
            } catch (_: Throwable) {
                ""
            }

        val raw = "$serial|$cpuInfoMd5"
        val sha = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return sha.joinToString("") { "%02x".format(it) }
    }
}
