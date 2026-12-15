package app.twistcubee.data

/** Persisted state of one cube size. */
class GameSave(
    val n: Int,
    val colors: ByteArray,
    val scramble: IntArray,
    val user: IntArray,
    val redo: IntArray,
    val status: Int,
    val assisted: Boolean,
    val elapsedMs: Long,
    /** Index into [user] at which the cube was last solved, or -1 (use the whole history). */
    val solvedMark: Int,
    /** The game was started from a checkpoint: untimed and never ranked. */
    val checkpointGame: Boolean = false,
    /** When a checkpoint was saved (System.currentTimeMillis), 0 for a normal save. */
    val savedAt: Long = 0L,
)
