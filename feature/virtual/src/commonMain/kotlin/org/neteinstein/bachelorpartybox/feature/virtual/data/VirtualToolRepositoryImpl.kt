package org.neteinstein.bachelorpartybox.feature.virtual.data

import org.neteinstein.bachelorpartybox.core.model.LanguageProvider
import org.neteinstein.bachelorpartybox.core.model.VirtualTool
import org.neteinstein.bachelorpartybox.feature.virtual.domain.VirtualToolRepository

class VirtualToolRepositoryImpl(
    private val languageProvider: LanguageProvider,
) : VirtualToolRepository {
    override suspend fun tools(): List<VirtualTool> = VirtualToolCatalog.tools(languageProvider.current())

    override suspend fun tool(id: String): VirtualTool? = tools().firstOrNull { it.id == id }
}
