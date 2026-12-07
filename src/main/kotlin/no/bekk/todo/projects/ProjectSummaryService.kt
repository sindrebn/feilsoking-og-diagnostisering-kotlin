package no.bekk.todo.projects

import no.bekk.todo.tasks.TaskRepository
import no.bekk.todo.tasks.TaskStatus
import org.springframework.stereotype.Service
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Service
class ProjectSummaryService(
    private val projects: ProjectService,
    private val tasks: TaskRepository,
) {
    private val summaries = ConcurrentHashMap<UUID, ProjectSummary>()

    fun get(projectId: UUID): ProjectSummary {
        projects.get(projectId)

        val cached = summaries[projectId]
        if (cached != null) {
            return cached
        }

        val calculated = calculate(projectId)
        summaries[projectId] = calculated

        return calculated
    }

    fun invalidate(projectId: UUID) {
        summaries.remove(projectId)
    }

    private fun calculate(projectId: UUID): ProjectSummary {
        val projectTasks = tasks.findAllByProjectId(projectId)
        val total = projectTasks.size
        val completed = projectTasks.count { it.status == TaskStatus.COMPLETED }
        return ProjectSummary(
            projectId = projectId,
            totalTasks = total,
            completedTasks = completed,
            openTasks = total - completed,
            completionPercentage = if (total == 0) 0.0 else completed * 100.0 / total,
        )
    }
}
