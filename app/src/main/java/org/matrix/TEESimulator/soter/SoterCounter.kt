package org.matrix.TEESimulator.soter

import java.io.File
import java.io.RandomAccessFile
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import org.matrix.TEESimulator.config.ConfigurationManager
import org.matrix.TEESimulator.logging.SystemLogger

/**
 * Monotonic counter persisted to disk and used as the {@code counter} field of the SOTER JSON
 * payload (see {@code com.tencent.soter.core.model.SoterPubKeyModel} on-device).
 *
 * Tencent's server-side parser uses this value to detect replay attacks: every ASK / AuthKey
 * generation must produce a strictly larger counter than the previous one. We therefore:
 *
 *   1. Persist the value to {@code /data/adb/tricky_store/soter_counter} so it survives reboots
 *      and module re-installs.
 *   2. Use {@link RandomAccessFile} + {@code FileChannel.tryLock()} to make the increment safe
 *      against multiple injected processes (Zygisk shim + keystore2 interceptor) racing.
 *   3. Initialize from {@code System.currentTimeMillis() / 1000} on first run rather than 0,
 *      so that a fresh install does not look suspiciously like the very first device boot.
 */
object SoterCounter {

    private const val FILE_NAME = "soter_counter"
    private val lock = ReentrantLock()

    /** Returns the next monotonic counter value and persists it. */
    fun nextValue(): Long =
        lock.withLock {
            try {
                val file = File(ConfigurationManager.CONFIG_PATH, FILE_NAME)
                if (!file.exists()) {
                    file.parentFile?.mkdirs()
                    val seed = System.currentTimeMillis() / 1000L
                    file.writeText(seed.toString())
                    SystemLogger.info("SoterCounter initialized at $seed")
                    return@withLock seed + 1L.also { file.writeText((seed + 1L).toString()) }
                }
                RandomAccessFile(file, "rws").use { raf ->
                    raf.channel.lock().use { _ ->
                        val current = raf.readLine()?.trim()?.toLongOrNull() ?: 0L
                        val next = current + 1L
                        raf.setLength(0)
                        raf.seek(0)
                        raf.writeBytes(next.toString())
                        next
                    }
                }
            } catch (t: Throwable) {
                SystemLogger.error("SoterCounter increment failed; falling back to wall clock", t)
                System.currentTimeMillis() / 1000L
            }
        }

    /** Returns the most-recently-issued counter without incrementing it (for diagnostics). */
    fun peek(): Long =
        lock.withLock {
            runCatching {
                File(ConfigurationManager.CONFIG_PATH, FILE_NAME).readText().trim().toLong()
            }.getOrElse { 0L }
        }
}
