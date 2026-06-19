package com.weatherwise.util

// Wraps the result of an async operation (a network request or a database read).
// It is always in one of three states: Loading, Success (holds the data) or Error (holds a message).
// The UI reads resource.status with a when() block and updates the screen accordingly.
class Resource<out T> private constructor(val status: Status<T>) {
    companion object {
        fun <T> loading() = Resource(Status.Loading<T>())
        fun <T> success(data: T) = Resource(Status.Success(data))
        fun <T> error(message: String) = Resource(Status.Error<T>(message))
    }
}

sealed class Status<out T> {
    class Loading<T> : Status<T>()
    class Success<T>(val data: T) : Status<T>()
    class Error<T>(val message: String) : Status<T>()
}
