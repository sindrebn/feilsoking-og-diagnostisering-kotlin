package no.bekk.todo.projects

import java.util.UUID

data class ProjectSummary(
    val projectId: UUID,
    val totalTasks: Int,
    val completedTasks: Int,
    val openTasks: Int,
    val completionPercentage: Double,
)
