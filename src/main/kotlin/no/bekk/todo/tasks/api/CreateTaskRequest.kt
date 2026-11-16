package no.bekk.todo.tasks.api

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.util.UUID

data class CreateTaskRequest(
    @field:NotBlank
    @field:Size(max = 200)
    val title: String,
    val projectId: UUID,
    @field:Size(max = 5000)
    val description: String? = null,
    @field:Email
    @field:Pattern(regexp = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
    @field:Size(max = 254)
    val assigneeEmail: String? = null,
    val dueDate: LocalDate? = null,
)
