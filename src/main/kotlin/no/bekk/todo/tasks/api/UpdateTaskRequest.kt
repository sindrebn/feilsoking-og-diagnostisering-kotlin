package no.bekk.todo.tasks.api

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonSetter
import com.fasterxml.jackson.annotation.Nulls
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDate

class UpdateTaskRequest {
    @field:Pattern(regexp = "(?s).*\\S.*")
    @field:Size(min = 1, max = 200)
    @set:JsonSetter(nulls = Nulls.FAIL)
    var title: String? = null

    @get:JsonIgnore
    var hasDescription = false
        private set

    @get:JsonIgnore
    var hasAssigneeEmail = false
        private set

    @get:JsonIgnore
    var hasDueDate = false
        private set

    @field:Size(max = 5000)
    var description: String? = null
        set(value) {
            field = value
            hasDescription = true
        }

    @field:Email
    @field:Pattern(regexp = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
    @field:Size(max = 254)
    var assigneeEmail: String? = null
        set(value) {
            field = value
            hasAssigneeEmail = true
        }

    var dueDate: LocalDate? = null
        set(value) {
            field = value
            hasDueDate = true
        }
}
