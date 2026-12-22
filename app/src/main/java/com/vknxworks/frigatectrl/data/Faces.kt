package com.vknxworks.frigatectrl.data

/** One person in Frigate's face library: a name and the pictures the server learnt it from. */
data class FacePerson(val name: String, val images: List<String>)

/**
 * A face Frigate saw and tried to recognise (its "Recent recognitions"). The picture is kept on the server so you
 * can say who it is; [guess] and [score] are what Frigate made of it at the time.
 */
data class FaceAttempt(val file: String, val eventId: String?, val time: Double?, val guess: String?, val score: Double?)

data class FaceLibrary(val people: List<FacePerson>, val attempts: List<FaceAttempt>) {
    val isEmpty: Boolean get() = people.isEmpty() && attempts.isEmpty()
}

/**
 * Frigate's face library (0.16 and newer): reading `/api/faces` and building the requests that change it.
 * Pure, so it can be tested. Names and file names come from the server and go back into request paths, so both
 * are checked before use.
 */
object Faces {
    /** The folder Frigate keeps unrecognised faces in; it comes back from `/api/faces` like a person. */
    const val TRAIN = "train"

    /** A name the server may use as a folder: no path characters, not the reserved folder, a sensible length. */
    fun nameOk(name: String): Boolean =
        name.isNotBlank() && name.length <= 64 && name == name.trim() && name != TRAIN && name != "." && name != ".." &&
            name.none { it == '/' || it == '\\' || it == '#' || it == '?' || it == '%' || it.isISOControl() }

    /** A picture's file name as the server lists it: one path segment with a picture extension. */
    fun fileOk(file: String): Boolean =
        file.length in 5..200 && file != "." && file != ".." && !file.startsWith(".") &&
            file.none { it == '/' || it == '\\' || it == '?' || it == '#' || it == '%' || it.isISOControl() } &&
            listOf(".webp", ".png", ".jpg", ".jpeg").any { file.endsWith(it, ignoreCase = true) }

    /** `/api/faces` as a map of folder name to file names → people by name, newest attempts first. */
    fun library(folders: Map<String, List<String>>): FaceLibrary {
        val people = folders.filterKeys { it != TRAIN && nameOk(it) }
            .map { (name, files) -> FacePerson(name, files.filter(::fileOk).sorted()) }
            .sortedBy { it.name.lowercase() }
        val attempts = folders[TRAIN].orEmpty().filter(::fileOk).map(::attempt)
            .sortedWith(compareByDescending<FaceAttempt> { it.time ?: 0.0 }.thenBy { it.file })
        return FaceLibrary(people, attempts)
    }

    /**
     * What an attempt's file name says: Frigate writes `<event id>-<time>-<guess>-<score>.webp`, where the event id
     * is itself `<time>-<letters>` and the guess is "unknown" when it recognised nobody. A name in another form is
     * still an attempt, just without those details.
     */
    fun attempt(file: String): FaceAttempt {
        val stem = file.substringBeforeLast('.')
        val m = Regex("""^(\d+\.\d+-[A-Za-z0-9]+)-(\d+(?:\.\d+)?)-(.+)-(\d+(?:\.\d+)?)$""").matchEntire(stem)
            ?: return FaceAttempt(file, null, null, null, null)
        val (event, time, guess, score) = m.destructured
        return FaceAttempt(
            file = file,
            eventId = event.takeIf { ExploreRequests.idOk(it) },
            time = time.toDoubleOrNull(),
            guess = guess.takeIf { it != "unknown" && nameOk(it) },
            score = score.toDoubleOrNull()?.takeIf { it in 0.0..1.0 },
        )
    }

    private fun enc(s: String) = java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20")

    /** Where the server serves a person's picture (or, with [TRAIN], an attempt). Null for a name or file it shouldn't be asked for. */
    fun imagePath(folder: String, file: String): String? =
        if ((folder == TRAIN || nameOk(folder)) && fileOk(file)) "/clips/faces/${enc(folder)}/${enc(file)}" else null

    fun createPath(name: String): String = "/api/faces/${enc(checked(name))}/create"
    fun renamePath(old: String): String = "/api/faces/${enc(checked(old))}/rename"
    fun deletePath(name: String): String = "/api/faces/${enc(if (name == TRAIN) name else checked(name))}/delete"
    /** Says an attempt is [name]: the picture moves into that person's folder and the server learns from it. */
    fun classifyPath(name: String): String = "/api/faces/train/${enc(checked(name))}/classify"

    private fun checked(name: String): String {
        require(nameOk(name)) { "Not a usable name" }
        return name
    }
}
