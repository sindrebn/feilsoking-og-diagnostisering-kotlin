package no.bekk.todo.tasks

import java.util.UUID

data class TaskCriteria(
    val projectId: UUID? = null,
    val assigneeEmail: String? = null,
)
