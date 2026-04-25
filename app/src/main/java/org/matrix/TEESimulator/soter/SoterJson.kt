package org.matrix.TEESimulator.soter

/**
 * Helpers to build and parse the SOTER JSON payload that lives inside the SOTER export blob and
 * (in our patched flow) inside the AOSP attestation extension.
 *
 * <p>Wire format (from {@code com.tencent.soter.core.SoterCore#retrieveJsonFromExportedData}):
 *
 * <pre>
 *   exportData = LE32(jsonLen) || jsonBytes || signatureBytes
 *   jsonBytes  = '{' "pub_key":"...PEM..." ',' "counter":N ',' "cpu_id":"hex"
 *                 ',' "uid":N ',' "certs":["PEM",...] '}'
 * </pre>
 *
 * <p>{@code CertUtil.extractAttestationSequence()} also expects to find a JSON blob containing
 * {@code "counter"}, {@code "cpu_id"} and {@code "uid"} *anywhere inside the AOSP attestation
 * extension's DER bytes* (it does a substring scan, not strict ASN.1 parsing). We piggy-back on
 * that loose-parser behaviour by emitting the same shape from a couple of places.
 */
object SoterJson {

    /**
     * Build the minimal SOTER JSON object expected by {@code CertUtil.extractAttestationSequence}.
     * Order matches what the OEM SOTER applet emits, which keeps any hash-based caches sane.
     */
    fun buildMinimalBlob(uid: Int, counter: Long, cpuId: String): ByteArray {
        // Use manual concatenation rather than org.json so we keep formatting deterministic
        // (no surprise spacing differences) and stay under 256 bytes.
        require(cpuId.length == 64) { "cpu_id must be 64 hex chars, got ${cpuId.length}" }
        val sb = StringBuilder(160)
        sb.append('{')
        sb.append("\"counter\":").append(counter).append(',')
        sb.append("\"cpu_id\":\"").append(cpuId).append("\",")
        sb.append("\"uid\":").append(uid)
        sb.append('}')
        return sb.toString().toByteArray(Charsets.UTF_8)
    }
}
