package no.bekk.todo.tasks

import no.bekk.todo.projects.ProjectService
import no.bekk.todo.projects.ProjectSummaryService
import no.bekk.todo.shared.NotFound
import no.bekk.todo.tasks.api.CreateTaskRequest
import no.bekk.todo.tasks.api.UpdateTaskRequest
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TaskService(
    private val repository: TaskRepository,
    private val projects: ProjectService,
    private val summaries: ProjectSummaryService,
) {
    fun list(criteria: TaskCriteria): List<Task> {
        criteria.projectId?.let { projects.get(it) }
        return repository.search(criteria)
    }

    fun get(id: UUID) = repository.find(id) ?: throw NotFound("Task not found")

    fun create(input: CreateTaskRequest): Task {
        projects.get(input.projectId)
        return repository.save(
            Task(
                UUID.randomUUID(),
                input.title.trim(),
                input.description,
                input.projectId,
                input.assigneeEmail,
                input.dueDate,
            ),
        ).also { summaries.invalidate(it.projectId) }
    }

    fun update(
        id: UUID,
        patch: UpdateTaskRequest,
    ): Task {
        val task = get(id)
        return repository.save(
            task.copy(
                title = patch.title?.trim() ?: task.title,
                description = if (patch.hasDescription) patch.description else task.description,
                assigneeEmail =
                    if (patch.hasAssigneeEmail) patch.assigneeEmail else task.assigneeEmail,
                dueDate = if (patch.hasDueDate) patch.dueDate else task.dueDate,
            ),
        )
    }

    fun complete(id: UUID) = repository.save(get(id).copy(status = TaskStatus.COMPLETED))
}
