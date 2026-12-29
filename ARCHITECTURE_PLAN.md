# ARCHITECTURE PLAN — Plenum Nation Movies

## Phase 1: Enhance & Structure Prompt
- **App Name:** Plenum Nation Movies
- **Package ID:** `com.nh.plenumnationmovies`
- **Product:** An offline-first, professional movie catalog, watchlist, and review journal with a curated 30-film library, user-created movies, personal ratings/reviews, and rich statistics.
- **Theme Palette:** Warm Light (cream `#FCF8F2`, warm sand surfaces, espresso `#6D3B2A`, terracotta `#9C4A2F`) and Deep Dark (`#171311`, toasted espresso surfaces, apricot accents). Five selectable accent presets (Terracotta, Amber, Teal, Plum, Cinema Red). Warm editorial typography, crisp elevated cards, procedural gradient poster art, smooth Compose animations.
- **Navigation Routes:** `home`, `discover`, `watchlist`, `journal`, `settings`, `movie/{movieId}` (bottom navigation on top-level destinations; detail screen pushed onto the same back stack).
- **Data Models:** `Movie`, `WatchEntry`, `AppPreferences`, `SortOption`, `StatusFilter`, `Priority`.
- **Storage:** SharedPreferences (`plenum_nation_movies_prefs`) with `org.json.JSONObject`/`JSONArray` serialization only (`optLong`, `optInt`, `optString`, `optBoolean`, `optDouble`). Keys: `entries`, `preferences`, `custom_movies`. JSON export/import + reset + demo seed.
- **ViewModels:** `MovieViewModel` (`AndroidViewModel`) exposing `StateFlow<AppState>` and `SharedFlow<String>` messages; all CRUD, filtering, sorting, validation, and derived statistics.
- **Screens:** HomeScreen (Dashboard), DiscoverScreen (Catalog/Search/Filters), WatchlistScreen (Priority queue), JournalScreen (Watch history & reviews), MovieDetailScreen (Full detail + actions), SettingsScreen (Appearance, data management, custom catalog, about). Shared components: PosterArt, MovieCard, EmptyState, StatCard, RatingBar, Dialogs, SectionHeader.

## Phase 2: Architecture & Package Mapping
All sources live in `app/src/main/java/com/nh/plenumnationmovies/`:

| File | Package | Depends on |
|---|---|---|
| `model/Movie.kt` | `.model` | org.json, androidx.compose.ui.graphics.Color (none - pure Kotlin + JSON) |
| `model/WatchEntry.kt` | `.model` | org.json |
| `model/AppPreferences.kt` | `.model` | org.json |
| `data/CatalogData.kt` | `.data` | `.model.Movie` |
| `data/MovieStore.kt` | `.data` | `.model.*`, SharedPreferences, org.json |
| `repository/MovieRepository.kt` | `.repository` | `.data.*`, `.model.*`, Context |
| `viewmodel/MovieViewModel.kt` | `.viewmodel` | `.repository.*`, `.model.*`, AndroidViewModel, StateFlow |
| `ui/theme/Color.kt` | `.ui.theme` | androidx.compose.ui.graphics.Color |
| `ui/theme/Typography.kt` | `.ui.theme` | androidx.compose.material3.Typography, androidx.compose.ui.text.* |
| `ui/theme/Theme.kt` | `.ui.theme` | `.ui.theme.Color/Typography`, MaterialTheme, isSystemInDarkTheme |
| `ui/components/PosterArt.kt` | `.ui.components` | `.model.Movie`, Compose foundation/material3/graphics |
| `ui/components/MovieCard.kt` | `.ui.components` | `.model.*`, `.ui.components.PosterArt`, Compose |
| `ui/components/Common.kt` | `.ui.components` | `.model.*`, Compose (SectionHeader, StatCard, EmptyState, RatingBar, GenreChip) |
| `ui/components/Dialogs.kt` | `.ui.components` | `.model.*`, Compose (ReviewDialog, AddMovieDialog, ConfirmDialog, ImportDialog, SortDialog) |
| `ui/screens/HomeScreen.kt` | `.ui.screens` | `.viewmodel.MovieViewModel`, `.model.*`, `.ui.components.*`, `.ui.theme.*` |
| `ui/screens/DiscoverScreen.kt` | `.ui.screens` | same + AddMovieDialog, SortDialog |
| `ui/screens/WatchlistScreen.kt` | `.ui.screens` | same + ReviewDialog, ConfirmDialog |
| `ui/screens/JournalScreen.kt` | `.ui.screens` | same + ReviewDialog |
| `ui/screens/MovieDetailScreen.kt` | `.ui.screens` | same + ReviewDialog |
| `ui/screens/SettingsScreen.kt` | `.ui.screens` | same + AddMovieDialog, ImportDialog, ConfirmDialog |
| `navigation/AppNavigation.kt` | `.navigation` | `.viewmodel.*`, `.ui.screens.*`, `.ui.theme.*`, navigation-compose |
| `MainActivity.kt` | `.` | `.navigation.AppNavigation`, `.viewmodel.MovieViewModel`, `.ui.theme.*` |

## Phase 3: Strict Bottom-Up Build List
1. `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`, `app/proguard-rules.pro`, `AndroidManifest.xml`, `res/values/*`, `res/mipmap-anydpi-v26/*`, `res/drawable/*`
2. `model/*`, `data/*`, `repository/*`
3. `viewmodel/*`
4. `ui/theme/*`, `ui/components/*`
5. `ui/screens/*`, `navigation/*`
6. `MainActivity.kt`

## Phase 4: Pre-Upload Self-Verify
- [x] Gradle/JDK/Compose versions match zero-error guardrails; `buildConfig = true`, `android.enableR8.fullMode=false`, lint non-blocking, `material-icons-extended`, `fragment-ktx:1.8.4` present.
- [x] Every `KEY_*` constant defined in companion object before use; every `optLong`/`optInt`/`optString`/`optBoolean`/`optDouble` has a default.
- [x] Every `AnimatedVisibility` fully qualified as `androidx.compose.animation.AnimatedVisibility`.
- [x] Every imported icon (`Icons.Rounded.*`), screen, model, and component exists with matching package.
- [x] All XML resources well-formed; launcher mipmaps and drawables exist; no `.github/workflows/*.yml` created.
