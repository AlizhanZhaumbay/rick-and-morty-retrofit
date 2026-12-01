# Rick and Morty Characters

Android app that loads characters from the [Rick and Morty API](https://rickandmortyapi.com/) with Retrofit and shows them in a Jetpack Compose grid.

## Screenshots

| Catalog | Status filter | Error state |
|:---:|:---:|:---:|
| <img src="docs/screenshots/catalog.png" width="250"> | <img src="docs/screenshots/filter.png" width="250"> | <img src="docs/screenshots/error.png" width="250"> |
| Character grid with infinite scroll | Filtering by status (Dead) | No connection, with Retry |

## Features

- Character grid (`LazyVerticalGrid`) with photo, status, species, last known location and episode count
- Infinite scroll: next page loads as you approach the end of the list
- Filter by status: All / Alive / Dead / Unknown
- Loading, success and error states with Retry, both full-screen and for the next page
- In-memory page cache and automatic retry on HTTP 429 (the API is rate-limited)

## Architecture

```
UI (Compose)  →  ViewModel (StateFlow)  →  Repository  →  Retrofit API
```

- `data/remote`: Retrofit interface and DTOs
- `data/model`: domain models and error types
- `data/CharacterRepository`: calls the API, maps DTOs to models, classifies errors, caches pages
- `ui/characters`: ViewModel, `CharactersUiState` (Loading / Error / Success) and screens

The UI layer never touches Retrofit, it only observes state from the ViewModel.

## Tech stack

Kotlin, Coroutines, Jetpack Compose, Material 3, Retrofit + Gson, Coil, AndroidX ViewModel
