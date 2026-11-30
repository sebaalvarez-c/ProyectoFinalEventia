package com.example.proyecto_final_eventia

import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.proyecto_final_eventia.domain.model.Category
import com.example.proyecto_final_eventia.domain.model.Event
import com.example.proyecto_final_eventia.domain.model.User
import com.example.proyecto_final_eventia.domain.model.VenueSummary
import com.example.proyecto_final_eventia.domain.repository.AuthRepository
import com.example.proyecto_final_eventia.domain.repository.EventDetailResult
import com.example.proyecto_final_eventia.domain.repository.EventRepository
import com.example.proyecto_final_eventia.domain.repository.EventsResult
import com.example.proyecto_final_eventia.ui.eventdetail.EventDetailViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException
import retrofit2.Response

@RunWith(AndroidJUnit4::class)
class AttendanceConflictViewModelTest {
    @Test
    fun conflictShowsServerMessageAndReloadsEvent() = runBlocking {
        val events = ConflictEventRepository()
        val viewModel = EventDetailViewModel(
            SavedStateHandle(mapOf("eventId" to 42)),
            events,
            TestAuthRepository()
        )
        delay(250)
        assertEquals(1, events.detailRequests)

        viewModel.attendEvent()
        delay(500)

        assertEquals("No quedan cupos", viewModel.uiState.value.attendanceMessage)
        assertEquals(2, events.detailRequests)
    }
}

private class ConflictEventRepository : EventRepository {
    var detailRequests = 0

    override fun getEvents(query: String?, categoryId: Int?) = flowOf(EventsResult(emptyList()))

    override suspend fun getEventById(id: Int): Result<EventDetailResult> {
        detailRequests++
        return Result.success(EventDetailResult(sampleEvent()))
    }

    override suspend fun attendEvent(id: Int): Result<Event> = Result.failure(
        HttpException(
            Response.error<Any>(
                409,
                """{"code":"NO_SPOTS","message":"No quedan cupos"}"""
                    .toResponseBody("application/json".toMediaType())
            )
        )
    )

    override suspend fun cancelAttendance(id: Int) = Result.success(sampleEvent())
    override suspend fun getMyAttendances() = Result.success(emptyList<Event>())
    override suspend fun getCategories() = Result.success(emptyList<Category>())
    override fun getFavorites(): Flow<List<Event>> = flowOf(emptyList())
    override suspend fun toggleFavorite(event: Event) = Unit
    override fun isFavorite(eventId: Int): Flow<Boolean> = flowOf(false)
}

private class TestAuthRepository : AuthRepository {
    override val token = MutableStateFlow<String?>("test-token")
    override val currentUser = MutableStateFlow<User?>(User(1, "Prueba", "prueba@eventia.test"))
    override suspend fun login(email: String, password: String) = Result.failure<User>(UnsupportedOperationException())
    override suspend fun register(name: String, email: String, password: String) = Result.failure<User>(UnsupportedOperationException())
    override suspend fun logout() = Unit
    override suspend fun getMe() = Result.failure<User>(UnsupportedOperationException())
}

private fun sampleEvent() = Event(
    id = 42,
    title = "Evento de prueba",
    summary = "Resumen",
    description = "Detalle",
    startsAt = "2026-12-01T18:00:00-04:00",
    category = Category(1, "Arte"),
    imageUrl = null,
    venue = VenueSummary(1, "Casa", "Calle 1", null, null),
    capacity = 10,
    availableSpots = 0,
    isAttending = false
)
