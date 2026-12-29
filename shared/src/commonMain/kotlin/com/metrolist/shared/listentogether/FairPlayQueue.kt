package com.metrolist.shared.listentogether

/**
 * Fair-Play DJ Queue helper: interleaves queued items round-robin across requesters
 * so no single room member can dominate the queue with back-to-back picks.
 */
object FairPlayQueue {
    fun <T> interleave(
        items: List<T>,
        requesterKey: (T) -> String,
    ): List<T> {
        if (items.size <= 2) return items
        val buckets = LinkedHashMap<String, ArrayDeque<T>>()
        for (item in items) {
            val key = requesterKey(item).ifBlank { "_unknown" }
            buckets.getOrPut(key) { ArrayDeque() }.addLast(item)
        }
        if (buckets.size <= 1) return items

        val result = ArrayList<T>(items.size)
        var addedAny = true
        while (addedAny) {
            addedAny = false
            for (queue in buckets.values) {
                if (queue.isNotEmpty()) {
                    result.add(queue.removeFirst())
                    addedAny = true
                }
            }
        }
        return result
    }
}
