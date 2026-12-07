package no.bekk.todo.projects.api

import com.fasterxml.jackson.databind.ObjectMapper
import no.bekk.todo.support.ApiTestClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProjectSummaryControllerTest @Autowired constructor(private val mvc: MockMvc, mapper: ObjectMapper) {
    private val api = ApiTestClient(mvc, mapper)

    private fun assertSummary(project: String, total: Int, completed: Int, percentage: Double) {
        val summary = api.read("/projects/$project/summary")
        assertEquals(project, summary["projectId"].asText())
        assertEquals(total, summary["totalTasks"].asInt())
        assertEquals(completed, summary["completedTasks"].asInt())
        assertEquals(total - completed, summary["openTasks"].asInt())
        assertEquals(percentage, summary["completionPercentage"].asDouble(), 0.000001)
    }

    @Test
    fun `empty project has zero progress and missing project returns 404`() {
        assertSummary(api.createProject(), 0, 0, 0.0)
        mvc.perform(get("/projects/${UUID.randomUUID()}/summary")).andExpect(status().isNotFound)
    }

    @Test
    fun `summary includes completed tasks and excludes other projects`() {
        val project = api.createProject()
        val tasks = (1..4).map { api.createTask(project, "Task $it") }
        tasks.take(2).forEach(api::completeTask)
        api.createTask(api.createProject("Other"))
        assertSummary(project, 4, 2, 50.0)
        assertSummary(project, 4, 2, 50.0)
    }

    @Test
    fun `creation refreshes an existing summary`() {
        val project = api.createProject()
        assertSummary(project, 0, 0, 0.0)
        val task = api.createTask(project)
        api.completeTask(task)
        assertSummary(project, 1, 1, 100.0)
        api.createTask(project)
        assertSummary(project, 2, 1, 50.0)
    }

    @Test
    fun `metadata edits preserve progress and fractions are retained`() {
        val project = api.createProject()
        val tasks = (1..3).map { api.createTask(project, "Task $it") }
        api.completeTask(tasks.first())
        assertSummary(project, 3, 1, 100.0 / 3)
        mvc.perform(patch("/tasks/${tasks.first()}").contentType("application/json")
            .content("""{"title":"Updated"}""")).andExpect(status().isOk)
        assertSummary(project, 3, 1, 100.0 / 3)
    }
}
