package no.bekk.todo.tasks

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.UUID

class TaskRepositoryTest {
    private val repository = TaskRepository()
    private val renovationId = UUID.randomUUID()
    private val gardenId = UUID.randomUUID()
    private val contract = Task(
        id = UUID.randomUUID(),
        title = "Review contract",
        description = null,
        projectId = renovationId,
        assigneeEmail = "ada@example.com",
        dueDate = LocalDate.of(2027, 2, 1),
    )
    private val paint = contract.copy(
        id = UUID.randomUUID(),
        title = "Order paint",
        assigneeEmail = "bo@example.com",
    )
    private val plants = contract.copy(
        id = UUID.randomUUID(),
        title = "Choose plants",
        projectId = gardenId,
    )
    private val completed = contract.copy(
        id = UUID.randomUUID(),
        title = "Measure kitchen",
        status = TaskStatus.COMPLETED,
    )

    @BeforeEach
    fun setUp() {
        listOf(contract, paint, plants, completed).forEach(repository::save)
    }

    @Test
    fun `search without criteria returns open tasks across projects`() {
        val result = repository.search(TaskCriteria())

        assertEquals(setOf(contract, paint, plants), result.toSet())
    }

    @Test
    fun `project filter excludes other projects and completed tasks`() {
        val result = repository.search(TaskCriteria(projectId = renovationId))

        assertEquals(setOf(contract, paint), result.toSet())
    }

    @Test
    fun `assignee filter returns open tasks across projects`() {
        val result = repository.search(TaskCriteria(assigneeEmail = "ada@example.com"))

        assertEquals(setOf(contract, plants), result.toSet())
    }

    @Test
    fun `project and assignee filters are combined and hide completed tasks`() {
        val result = repository.search(TaskCriteria(projectId = renovationId, assigneeEmail = "ada@example.com"))

        assertEquals(listOf(contract), result)
    }

    @Test
    fun `individual lookup finds completed task`() {
        val result = repository.find(completed.id)

        assertEquals(completed, result)
    }
}
