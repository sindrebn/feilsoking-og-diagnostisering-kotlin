package no.bekk.todo.projects.api

import jakarta.validation.Valid
import no.bekk.todo.projects.Project
import no.bekk.todo.projects.ProjectService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class ProjectController(
    private val projects: ProjectService,
) {
    @GetMapping("/projects")
    fun list(): List<Project> = projects.list()

    @PostMapping("/projects")
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody input: CreateProjectRequest,
    ): Project = projects.create(input)
}
