package no.bekk.todo.projects.api

import jakarta.validation.Valid
import no.bekk.todo.projects.Project
import no.bekk.todo.projects.ProjectService
import no.bekk.todo.projects.ProjectSummary
import no.bekk.todo.projects.ProjectSummaryService
import no.bekk.todo.tasks.Task
import no.bekk.todo.tasks.TaskCriteria
import no.bekk.todo.tasks.TaskService
import no.bekk.todo.tasks.api.validateEmail
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class ProjectController(
    private val projects: ProjectService,
    private val tasks: TaskService,
    private val summaries: ProjectSummaryService,
) {
    @GetMapping("/projects")
    fun list(): List<Project> = projects.list()

    @PostMapping("/projects")
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody input: CreateProjectRequest,
    ): Project = projects.create(input)

    @GetMapping("/projects/{id}/summary")
    fun summary(@PathVariable id: UUID): ProjectSummary = summaries.get(id)

    @GetMapping("/projects/{id}/tasks")
    fun tasks(
        @PathVariable id: UUID,
        @RequestParam(required = false) assigneeEmail: String?,
    ): List<Task> {
        val criteria = TaskCriteria(projectId = id, assigneeEmail = validateEmail(assigneeEmail))
        return tasks.list(criteria)
    }
}
