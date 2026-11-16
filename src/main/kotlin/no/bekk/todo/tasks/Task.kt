package no.bekk.todo.tasks

import java.time.LocalDate
import java.util.UUID

data class Task(
    val id: UUID,
    val title: String,
    val description: String?,
    val projectId: UUID,
    val assigneeEmail: String?,
    val dueDate: LocalDate?,
    val status: TaskStatus = TaskStatus.TODO,
)
