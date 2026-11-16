package no.bekk.todo.projects

import java.util.UUID

data class Project(
    val id: UUID,
    val name: String,
    val description: String?,
)
