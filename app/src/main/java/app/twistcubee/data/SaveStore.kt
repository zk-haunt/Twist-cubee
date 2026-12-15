package app.twistcubee.data

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * One small binary file per cube size (a few KB even for 20x20), plus one file per size for its
 * checkpoints. Writes go to a temp file that is renamed into place, so a crash mid-write can never
 * corrupt a save.
 */
class SaveStore(private val dir: File) {

    fun save(s: GameSave) {
        write(File(dir, "cube_${s.n}.sav")) { out ->
            out.writeInt(MAGIC)
            out.writeInt(VERSION)
            writeGame(out, s)
        }
    }

    fun load(n: Int): GameSave? = read(File(dir, "cube_$n.sav")) { inp ->
        if (inp.readInt() != MAGIC) return@read null
        val version = inp.readInt()
        if (version != 1 && version != VERSION) return@read null
        readGame(inp, n, version)
    }

    fun delete(n: Int) {
        File(dir, "cube_$n.sav").delete()
    }

    /** Checkpoints saved for size [n], oldest first. */
    fun loadCheckpoints(n: Int): List<GameSave> = read(File(dir, "checkpoints_$n.sav")) { inp ->
        if (inp.readInt() != CHECKPOINT_MAGIC || inp.readInt() != VERSION) return@read null
        val count = inp.readInt()
        require(count in 0..MAX_CHECKPOINTS)
        List(count) { readGame(inp, n, VERSION) ?: return@read null }
    } ?: emptyList()

    fun saveCheckpoints(n: Int, list: List<GameSave>) {
        val f = File(dir, "checkpoints_$n.sav")
        if (list.isEmpty()) {
            f.delete()
            return
        }
        write(f) { out ->
            out.writeInt(CHECKPOINT_MAGIC)
            out.writeInt(VERSION)
            out.writeInt(list.size)
            for (s in list) writeGame(out, s)
        }
    }

    private fun write(target: File, body: (DataOutputStream) -> Unit) {
        val tmp = File(dir, target.name + ".tmp")
        try {
            DataOutputStream(BufferedOutputStream(FileOutputStream(tmp))).use(body)
            if (!tmp.renameTo(target)) tmp.delete()
        } catch (e: Exception) {
            tmp.delete()
        }
    }

    private fun <T> read(f: File, body: (DataInputStream) -> T?): T? {
        if (!f.isFile) return null
        return try {
            DataInputStream(BufferedInputStream(FileInputStream(f))).use(body)
        } catch (e: Exception) {
            null
        }
    }

    private fun writeGame(out: DataOutputStream, s: GameSave) {
        out.writeInt(s.n)
        out.writeInt(s.colors.size)
        out.write(s.colors)
        out.writeInt(s.status)
        out.writeBoolean(s.assisted)
        out.writeLong(s.elapsedMs)
        out.writeInt(s.solvedMark)
        writeInts(out, s.scramble)
        writeInts(out, s.user)
        writeInts(out, s.redo)
        out.writeBoolean(s.checkpointGame)
        out.writeLong(s.savedAt)
    }

    /** Reads one game of size [n]; [version] 1 files end before the checkpoint fields. */
    private fun readGame(inp: DataInputStream, n: Int, version: Int): GameSave? {
        val size = inp.readInt()
        val count = inp.readInt()
        if (size != n || count != 6 * n * n) return null
        val colors = ByteArray(count)
        inp.readFully(colors)
        if (colors.any { it < 0 || it > 5 }) return null
        val status = inp.readInt()
        val assisted = inp.readBoolean()
        val elapsed = inp.readLong()
        val solvedMark = inp.readInt()
        val scramble = readInts(inp)
        val user = readInts(inp)
        val redo = readInts(inp)
        val checkpointGame = if (version >= 2) inp.readBoolean() else false
        val savedAt = if (version >= 2) inp.readLong() else 0L
        return GameSave(n, colors, scramble, user, redo, status, assisted, elapsed, solvedMark, checkpointGame, savedAt)
    }

    private fun writeInts(out: DataOutputStream, a: IntArray) {
        out.writeInt(a.size)
        for (v in a) out.writeInt(v)
    }

    private fun readInts(inp: DataInputStream): IntArray {
        val size = inp.readInt()
        require(size in 0..1_000_000)
        return IntArray(size) { inp.readInt() }
    }

    companion object {
        /** Checkpoints kept per cube size; saving one more drops the oldest. */
        const val MAX_CHECKPOINTS = 10
        private const val MAGIC = 0x43334D44 // "C3MD"
        private const val CHECKPOINT_MAGIC = 0x43334350 // "C3CP"
        private const val VERSION = 2
    }
}
