package no.bekk.todo.tasks.api

import com.fasterxml.jackson.databind.ObjectMapper
import no.bekk.todo.support.ApiTestClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TaskControllerTest
    @Autowired
    constructor(
        private val mvc: MockMvc,
        mapper: ObjectMapper,
    ) {
        private val api = ApiTestClient(mvc, mapper)

        @Test
        fun `new application has no tasks`() {
            assertEquals(0, api.read("/tasks").size())
        }

        @Test
        fun `created task can be fetched with status TODO`() {
            val projectId = api.createProject()
            val taskId = api.createTask(projectId, "Review contract")

            val task = api.read("/tasks/$taskId")

            assertEquals("Review contract", task["title"].asText())
            assertEquals(projectId, task["projectId"].asText())
            assertEquals("TODO", task["status"].asText())
        }

        @Test
        fun `completion changes status and preserves task detail`() {
            val taskId = api.createTask(api.createProject(), "Measure kitchen")

            api.completeTask(taskId)

            val task = api.read("/tasks/$taskId")
            assertEquals("COMPLETED", task["status"].asText())
            assertEquals("Measure kitchen", task["title"].asText())
        }

        @Test
        fun `completing a task twice keeps it completed`() {
            val taskId = api.createTask(api.createProject())
            api.completeTask(taskId)

            api.completeTask(taskId)

            assertEquals("COMPLETED", api.read("/tasks/$taskId")["status"].asText())
        }

        @Test
        fun `task list hides completed tasks`() {
            val projectId = api.createProject()
            val openTaskId = api.createTask(projectId)
            val completedTaskId = api.createTask(projectId, "Measure kitchen")
            api.completeTask(completedTaskId)

            assertEquals(setOf(openTaskId), api.taskIds("/tasks"))
        }

        @Test
        fun `project filter excludes other projects and completed tasks`() {
            val projectId = api.createProject()
            val openTaskId = api.createTask(projectId)
            val completedTaskId = api.createTask(projectId, "Measure kitchen")
            api.completeTask(completedTaskId)
            api.createTask(api.createProject("Garden"), "Choose plants")

            assertEquals(setOf(openTaskId), api.taskIds("/tasks?projectId=$projectId"))
        }

        @Test
        fun `assignee filter finds open tasks across projects`() {
            val projectId = api.createProject()
            val assignedTaskId = api.createTask(projectId)
            val otherProjectTaskId = api.createTask(api.createProject("Garden"), "Choose plants")
            api.createTask(projectId, "Order paint", "bo@example.com")
            val completedTaskId = api.createTask(projectId, "Measure kitchen")
            api.completeTask(completedTaskId)

            assertEquals(
                setOf(assignedTaskId, otherProjectTaskId),
                api.taskIds("/tasks?assigneeEmail=ada@example.com"),
            )
        }

        @Test
        fun `project and assignee filters are combined and hide completed tasks`() {
            val projectId = api.createProject()
            val assignedTaskId = api.createTask(projectId)
            api.createTask(projectId, "Order paint", "bo@example.com")
            api.createTask(api.createProject("Garden"), "Choose plants")
            val completedTaskId = api.createTask(projectId, "Measure kitchen")
            api.completeTask(completedTaskId)

            assertEquals(
                setOf(assignedTaskId),
                api.taskIds("/tasks?projectId=$projectId&assigneeEmail=ada@example.com"),
            )
        }

        @Test
        fun `metadata update preserves omitted fields and status`() {
            val taskId = api.createTask(api.createProject())

            mvc
                .perform(
                    patch("/tasks/$taskId")
                        .contentType("application/json")
                        .content("""{"title":"Review quote","description":"Check VAT"}"""),
                ).andExpect(status().isOk)

            val task = api.read("/tasks/$taskId")
            assertEquals("Review quote", task["title"].asText())
            assertEquals("Check VAT", task["description"].asText())
            assertEquals("2027-02-01", task["dueDate"].asText())
            assertEquals("ada@example.com", task["assigneeEmail"].asText())
            assertEquals("TODO", task["status"].asText())
        }

        @Test
        fun `null clears optional metadata`() {
            val taskId = api.createTask(api.createProject(), description = "Check VAT")

            mvc
                .perform(
                    patch("/tasks/$taskId")
                        .contentType("application/json")
                        .content("""{"description":null,"assigneeEmail":null,"dueDate":null}"""),
                ).andExpect(status().isOk)

            val task = api.read("/tasks/$taskId")
            assertTrue(task["description"].isNull)
            assertTrue(task["assigneeEmail"].isNull)
            assertTrue(task["dueDate"].isNull)
            assertEquals("Review contract", task["title"].asText())
        }

        @Test
        fun `status cannot be patched`() {
            val taskId = api.createTask(api.createProject())

            mvc
                .perform(
                    patch("/tasks/$taskId")
                        .contentType("application/json")
                        .content("""{"status":"COMPLETED"}"""),
                ).andExpect(status().isBadRequest)
        }

        @Test
        fun `blank title returns bad request`() {
            val taskId = api.createTask(api.createProject())

            mvc
                .perform(
                    patch("/tasks/$taskId")
                        .contentType("application/json")
                        .content("""{"title":" "}"""),
                ).andExpect(status().isBadRequest)
        }

        @Test
        fun `invalid assignee email returns bad request`() {
            val taskId = api.createTask(api.createProject())

            mvc
                .perform(
                    patch("/tasks/$taskId")
                        .contentType("application/json")
                        .content("""{"assigneeEmail":"wrong"}"""),
                ).andExpect(status().isBadRequest)
        }

        @Test
        fun `invalid due date returns bad request`() {
            val taskId = api.createTask(api.createProject())

            mvc
                .perform(
                    patch("/tasks/$taskId")
                        .contentType("application/json")
                        .content("""{"dueDate":"2027-02-30"}"""),
                ).andExpect(status().isBadRequest)
        }

        @Test
        fun `creating task without project returns bad request`() {
            mvc
                .perform(
                    post("/tasks")
                        .contentType("application/json")
                        .content("""{"title":"Draft"}"""),
                ).andExpect(status().isBadRequest)
        }

        @Test
        fun `creating task in missing project returns not found`() {
            mvc
                .perform(
                    post("/tasks")
                        .contentType("application/json")
                        .content("""{"title":"Draft","projectId":"${UUID.randomUUID()}"}"""),
                ).andExpect(status().isNotFound)
        }

        @Test
        fun `fetching missing task returns not found`() {
            mvc.perform(get("/tasks/${UUID.randomUUID()}")).andExpect(status().isNotFound)
        }

        @Test
        fun `filtering by missing project returns not found`() {
            mvc.perform(get("/tasks?projectId=${UUID.randomUUID()}")).andExpect(status().isNotFound)
        }

        @Test
        fun `malformed task id returns bad request`() {
            mvc.perform(get("/tasks/not-an-id")).andExpect(status().isBadRequest)
        }

        @Test
        fun `invalid assignee filter returns bad request`() {
            mvc.perform(get("/tasks?assigneeEmail=invalid")).andExpect(status().isBadRequest)
        }

        @Test
        fun `completing missing task returns not found`() {
            mvc.perform(post("/tasks/${UUID.randomUUID()}/complete")).andExpect(status().isNotFound)
        }

        @Test
        fun `updating missing task returns not found`() {
            mvc
                .perform(patch("/tasks/${UUID.randomUUID()}").contentType("application/json").content("{}"))
                .andExpect(status().isNotFound)
        }
    }
