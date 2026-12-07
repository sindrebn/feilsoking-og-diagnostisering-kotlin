package no.bekk.todo.projects.api

import com.fasterxml.jackson.databind.ObjectMapper
import no.bekk.todo.projects.ProjectSummary
import no.bekk.todo.support.ApiTestClient
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReproduceSummaryBugExercise
    @Autowired
    constructor(
        mvc: MockMvc,
        private val mapper: ObjectMapper,
    ) {
        private val api = ApiTestClient(mvc, mapper)

        @Test
        fun `project summary reflects completed tasks`() {
            val projectId = api.createProject("Kontorflytting")

            val tasks =
                (1..4).map { number ->
                    api.createTask(projectId, "Oppgave $number")
                }

            val firstTask = tasks[0]
            val secondTask = tasks[1]
            val thirdTask = tasks[2]

            api.completeTask(firstTask)
            api.completeTask(secondTask)

            val summaryAfterTwoCompletions = getSummary(projectId)

            api.completeTask(thirdTask)

            val completedTask = api.read("/tasks/$thirdTask")
            val summaryAfterThreeCompletions = getSummary(projectId)

            api.createTask(projectId, "Oppgave 5")

            val summaryAfterAddingTask = getSummary(projectId)

            assertAll(
                {
                    assertEquals(
                        ProjectSummary(projectId.asUuid(), 4, 2, 2, 50.0),
                        summaryAfterTwoCompletions,
                        "Fremdriften skal være 50 % etter to fullførte oppgaver",
                    )
                },
                {
                    assertEquals(
                        "COMPLETED",
                        completedTask["status"].asText(),
                        "Den tredje oppgaven skal være fullført",
                    )
                },
                {
                    assertEquals(
                        ProjectSummary(projectId.asUuid(), 4, 3, 1, 75.0),
                        summaryAfterThreeCompletions,
                        "Fremdriften skal være 75 % etter tre fullførte oppgaver",
                    )
                },
                {
                    assertEquals(
                        ProjectSummary(projectId.asUuid(), 5, 3, 2, 60.0),
                        summaryAfterAddingTask,
                        "Fremdriften skal være 60 % etter at en ny oppgave opprettes",
                    )
                },
            )
        }

        private fun getSummary(projectId: String): ProjectSummary =
            mapper.treeToValue(
                api.read("/projects/$projectId/summary"),
                ProjectSummary::class.java,
            )

        private fun String.asUuid() = UUID.fromString(this)
    }
