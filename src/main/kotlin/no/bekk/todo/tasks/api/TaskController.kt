package no.bekk.todo.tasks.api

import jakarta.validation.Valid
import no.bekk.todo.tasks.Task
import no.bekk.todo.tasks.TaskCriteria
import no.bekk.todo.tasks.TaskService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class TaskController(
    private val tasks: TaskService,
) {
    @GetMapping("/tasks")
    fun list(
        @RequestParam(required = false) projectId: UUID?,
        @RequestParam(required = false) assigneeEmail: String?,
    ): List<Task> {
        val criteria = TaskCriteria(projectId = projectId, assigneeEmail = validateEmail(assigneeEmail))
        return tasks.list(criteria)
    }

    @GetMapping("/tasks/{id}")
    fun get(
        @PathVariable id: UUID,
    ) = tasks.get(id)

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody input: CreateTaskRequest,
    ) = tasks.create(input)

    @PatchMapping("/tasks/{id}")
    fun update(
        @PathVariable id: UUID,
        @Valid @RequestBody patch: UpdateTaskRequest,
    ) = tasks.update(id, patch)

    @PostMapping("/tasks/{id}/complete")
    fun complete(
        @PathVariable id: UUID,
    ) = tasks.complete(id)
}
