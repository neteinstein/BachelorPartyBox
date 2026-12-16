package org.neteinstein.bachelorpartybox.feature.digital

import org.neteinstein.bachelorpartybox.feature.digital.data.DigitalCatalogCache

class MemoryCache(
    var raw: String? = null,
) : DigitalCatalogCache {
    var writes = 0

    override fun read(): String? = raw

    override fun write(raw: String) {
        this.raw = raw
        writes++
    }
}
