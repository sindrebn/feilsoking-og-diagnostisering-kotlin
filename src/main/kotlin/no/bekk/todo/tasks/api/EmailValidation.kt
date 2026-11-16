package no.bekk.todo.tasks.api

fun validateEmail(value: String?): String? {
    require(value == null || (value.length <= 254 && Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+").matches(value))) {
        "Invalid email"
    }
    return value
}
