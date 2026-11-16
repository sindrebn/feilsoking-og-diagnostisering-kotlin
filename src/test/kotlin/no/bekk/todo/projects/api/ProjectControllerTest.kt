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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProjectControllerTest @Autowired constructor(private val mvc: MockMvc, mapper: ObjectMapper) {
    private val api = ApiTestClient(mvc, mapper)

    @Test
    fun `new application has no projects`() {
        assertEquals(0, api.read("/projects").size())
    }

    @Test
    fun `created project appears in project list`() {
        val projectId = api.createProject("Office renovation")

        val projects = api.read("/projects")

        assertEquals(1, projects.size())
        assertEquals(projectId, projects[0]["id"].asText())
        assertEquals("Office renovation", projects[0]["name"].asText())
    }

    @Test
    fun `blank project name returns bad request`() {
        mvc.perform(post("/projects").contentType("application/json").content("""{"name":" "}"""))
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `project task list only contains tasks belonging to that project`() {
        val projectId = api.createProject()
        val otherProjectId = api.createProject("Garden")
        val taskId = api.createTask(projectId)
        api.createTask(otherProjectId, "Choose plants")

        assertEquals(setOf(taskId), api.taskIds("/projects/$projectId/tasks"))
    }

    @Test
    fun `project task list hides completed tasks`() {
        val projectId = api.createProject()
        val openTaskId = api.createTask(projectId)
        val completedTaskId = api.createTask(projectId, "Measure kitchen")
        api.completeTask(completedTaskId)

        assertEquals(setOf(openTaskId), api.taskIds("/projects/$projectId/tasks"))
    }

    @Test
    fun `project assignee filter hides completed tasks and tasks from other projects`() {
        val projectId = api.createProject()
        val assignedTaskId = api.createTask(projectId)
        api.createTask(projectId, "Order paint", "bo@example.com")
        val completedTaskId = api.createTask(projectId, "Measure kitchen")
        api.completeTask(completedTaskId)
        api.createTask(api.createProject("Garden"), "Choose plants")

        assertEquals(
            setOf(assignedTaskId),
            api.taskIds("/projects/$projectId/tasks?assigneeEmail=ada@example.com"),
        )
    }

    @Test
    fun `task list for missing project returns not found`() {
        mvc.perform(get("/projects/${UUID.randomUUID()}/tasks")).andExpect(status().isNotFound)
    }
}
