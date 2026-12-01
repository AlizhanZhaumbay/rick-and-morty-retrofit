package com.example.myapplication.data

import com.example.myapplication.data.model.Character
import com.example.myapplication.data.model.CharacterStatus
import com.example.myapplication.data.model.CharactersPage
import com.example.myapplication.data.model.LoadError
import com.example.myapplication.data.model.LoadException
import com.example.myapplication.data.remote.CharacterDto
import com.example.myapplication.data.remote.RickAndMortyApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

class CharacterRepository(private val api: RickAndMortyApi) {

    // The API is rate-limited per IP, so switching back to a filter must not refetch.
    private val cache = ConcurrentHashMap<Pair<CharacterStatus?, Int>, CharactersPage>()

    suspend fun getCharacters(page: Int, status: CharacterStatus?): Result<CharactersPage> {
        cache[status to page]?.let { return Result.success(it) }
        return try {
            val response = withRateLimitRetry { api.getCharacters(page, status?.apiValue) }
            val result = CharactersPage(
                characters = response.results.map { it.toDomain() },
                nextPage = if (response.info.next != null) page + 1 else null,
            )
            cache[status to page] = result
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(LoadException(e.toLoadError(), e))
        }
    }
}

private const val HTTP_TOO_MANY_REQUESTS = 429
private const val RATE_LIMIT_RETRIES = 2
private const val RATE_LIMIT_BASE_DELAY_MS = 2_000L

private suspend fun <T> withRateLimitRetry(block: suspend () -> T): T {
    repeat(RATE_LIMIT_RETRIES) { attempt ->
        try {
            return block()
        } catch (e: HttpException) {
            if (e.code() != HTTP_TOO_MANY_REQUESTS) throw e
            delay(RATE_LIMIT_BASE_DELAY_MS * (attempt + 1))
        }
    }
    return block()
}

private fun Exception.toLoadError(): LoadError = when (this) {
    is IOException -> LoadError.NETWORK
    is HttpException if code() == HTTP_TOO_MANY_REQUESTS -> LoadError.RATE_LIMIT
    is HttpException -> LoadError.SERVER
    else -> LoadError.UNKNOWN
}

private fun CharacterDto.toDomain() = Character(
    id = id,
    name = name,
    status = CharacterStatus.fromApi(status),
    species = species,
    gender = gender,
    location = location.name,
    imageUrl = image,
    episodeCount = episode.size,
)
