package no.bekk.todo.tasks

import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class TaskRepository {
    private val tasks = ConcurrentHashMap<UUID, Task>()

    fun find(id: UUID): Task? = tasks[id]

    fun save(task: Task): Task {
        tasks[task.id] = task
        return task
    }

    fun findAllByProjectId(projectId: UUID): List<Task> =
        tasks.values.filter { it.projectId == projectId }.sortedBy { it.id.toString() }

    fun search(criteria: TaskCriteria): List<Task> =
        tasks.values
            .filter {
                it.status == TaskStatus.TODO &&
                    (criteria.projectId == null || it.projectId == criteria.projectId) &&
                    (criteria.assigneeEmail == null || it.assigneeEmail == criteria.assigneeEmail)
            }.sortedBy { it.id.toString() }
}
