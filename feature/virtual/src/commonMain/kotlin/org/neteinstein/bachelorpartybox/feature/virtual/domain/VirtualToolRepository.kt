package org.neteinstein.bachelorpartybox.feature.virtual.domain

import org.neteinstein.bachelorpartybox.core.model.VirtualTool

interface VirtualToolRepository {
    /** Every tool, in the order the section lists them, described in the current content language. */
    suspend fun tools(): List<VirtualTool>

    suspend fun tool(id: String): VirtualTool?
}

class GetVirtualToolsUseCase(
    private val repository: VirtualToolRepository,
) {
    suspend operator fun invoke(): List<VirtualTool> = repository.tools()
}

class GetVirtualToolUseCase(
    private val repository: VirtualToolRepository,
) {
    suspend operator fun invoke(id: String): VirtualTool? = repository.tool(id)
}
