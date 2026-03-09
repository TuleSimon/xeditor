package com.tule.xeditor

/**
 * Configuration for the XEditor.
 *
 * @param maxDurationMs Maximum allowed clip duration in milliseconds. Null means unlimited.
 * @param minDurationMs Minimum required clip duration in milliseconds.
 * @param outputWidth Target output width in pixels. Null preserves source width.
 * @param outputHeight Target output height in pixels. Null preserves source height.
 * @param videoBitrate Target video bitrate in bits per second. Null uses Media3 default.
 * @param audioBitrate Target audio bitrate in bits per second. Null uses Media3 default.
 */
data class XEditorConfig(
    val maxDurationMs: Long? = null,
    val minDurationMs: Long = 0L,
    val outputWidth: Int? = null,
    val outputHeight: Int? = null,
    val videoBitrate: Int? = null,
    val audioBitrate: Int? = null,
) {
    companion object {
        /** Default configuration with no constraints. */
        val Default = XEditorConfig()

        /** Preset for social media clips (60s max, 1080p). */
        val SocialMedia = XEditorConfig(
            maxDurationMs = 60_000L,
            outputWidth = 1080,
            outputHeight = 1920,
        )

        /** Preset for compressed output (720p, lower bitrates). */
        val Compressed = XEditorConfig(
            outputWidth = 1280,
            outputHeight = 720,
            videoBitrate = 2_000_000,
            audioBitrate = 128_000,
        )
    }
}
