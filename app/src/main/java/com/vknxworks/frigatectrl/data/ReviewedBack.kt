package com.vknxworks.frigatectrl.data

/** "Reviewed" shows at once in the list. When Frigate refuses it, only the items it was about go back. */
internal object ReviewedBack {
    /** The items as they were [before], unless they were changed again since they were [set]. */
    fun undo(now: List<ReviewItem>, before: List<ReviewItem>, set: Boolean): List<ReviewItem> {
        val old = before.associate { it.id to it.reviewed }
        return now.map { r -> old[r.id]?.takeIf { r.reviewed == set }?.let { r.copy(reviewed = it) } ?: r }
    }

    /** What [server] says about the items that still are as they were [before]. */
    fun asServer(now: List<ReviewItem>, before: List<ReviewItem>, server: List<ReviewItem>): List<ReviewItem> {
        val old = before.associate { it.id to it.reviewed }
        val real = server.associate { it.id to it.reviewed }
        return now.map { r -> if (r.reviewed == old[r.id]) r.copy(reviewed = real[r.id] ?: r.reviewed) else r }
    }
}
