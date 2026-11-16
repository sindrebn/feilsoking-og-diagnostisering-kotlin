package no.bekk.todo.projects

import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class ProjectRepository {
    private val projects = ConcurrentHashMap<UUID, Project>()

    fun all(): List<Project> = projects.values.sortedBy { it.id.toString() }

    fun find(id: UUID): Project? = projects[id]

    fun save(project: Project): Project {
        projects[project.id] = project
        return project
    }
}
