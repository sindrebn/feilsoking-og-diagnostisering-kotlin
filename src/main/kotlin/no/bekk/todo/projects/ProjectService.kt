package no.bekk.todo.projects

import no.bekk.todo.projects.api.CreateProjectRequest
import no.bekk.todo.shared.NotFound
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ProjectService(
    private val repository: ProjectRepository,
) {
    fun list(): List<Project> = repository.all()

    fun get(id: UUID) = repository.find(id) ?: throw NotFound("Project not found")

    fun create(input: CreateProjectRequest) = repository.save(Project(UUID.randomUUID(), input.name.trim(), input.description))
}
