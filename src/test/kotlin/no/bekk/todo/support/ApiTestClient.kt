package no.bekk.todo.support

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class ApiTestClient(
    private val mvc: MockMvc,
    private val mapper: ObjectMapper,
) {
    fun createProject(name: String = "Office renovation"): String = create("/projects", mapOf("name" to name))["id"].asText()

    fun createTask(
        projectId: String,
        title: String = "Review contract",
        assigneeEmail: String = "ada@example.com",
        description: String? = null,
    ): String =
        create(
            "/tasks",
            mapOf(
                "projectId" to projectId,
                "title" to title,
                "description" to description,
                "assigneeEmail" to assigneeEmail,
                "dueDate" to "2027-02-01",
            ),
        )["id"].asText()

    fun completeTask(id: String) {
        mvc.perform(post("/tasks/$id/complete")).andExpect(status().isOk)
    }

    fun read(path: String): JsonNode =
        mapper.readTree(
            mvc
                .perform(get(path))
                .andExpect(status().isOk)
                .andReturn()
                .response.contentAsString,
        )

    fun taskIds(path: String): Set<String> = read(path).map { it["id"].asText() }.toSet()

    private fun create(
        path: String,
        body: Any,
    ): JsonNode =
        mapper.readTree(
            mvc
                .perform(post(path).contentType("application/json").content(mapper.writeValueAsString(body)))
                .andExpect(status().isCreated)
                .andReturn()
                .response.contentAsString,
        )
}
