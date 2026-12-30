# Plan 001: Daily percentage practice

How the app in [spec.md](spec.md) is built. The build steps are in [tasks.md](tasks.md).

## Technology

A native Android app in Kotlin, with Jetpack Compose for screens and an on-phone SQLite database through Room. There is no server.

| Part | Version to start from | Note |
| --- | --- | --- |
| Android Gradle Plugin | [9.5.x](https://developer.android.com/studio/releases/gradle-plugin) | Needs Gradle 9.6.0 and JDK 17 |
| Compose BOM | [2026.12.00](https://developer.android.com/develop/ui/compose/bom) | Sets all Compose library versions |
| Room | [2.8.5](https://developer.android.com/jetpack/androidx/releases/room) | Uses KSP to generate code |
| Kotlin and KSP | 2.4.21 and 2.3.16 | Kotlin 2.5.0 is out, but KSP support for it is unconfirmed |
| Android versions | Minimum API 26, target API 37 | API 26 is Android 8.0 |

Versions were checked on 30 December 2026. The exact set is in `gradle/libs.versions.toml`.

## Structure

The maths and session rules sit in a module with no Android code, so they can be tested in seconds without a phone or emulator.

```mermaid
flowchart LR
  UI["app: screens"] --> VM["app: view models"]
  VM --> ENG["core: session engine"]
  ENG --> GEN["core: problem generators"]
  VM --> REPO["app: repository"]
  REPO --> DB[("Room database on the phone")]
```

```text
core/src/main/kotlin/     problem generators, set builder, scoring, level and streak rules
core/src/test/kotlin/     unit tests for all of the above
app/src/main/kotlin/      database, repository, view models, screens
app/src/test/kotlin/      database and screen tests, run without a phone by Robolectric
scripts/phone_check.py    plays a full session on an emulator, like a child would
.github/workflows/        tests, APK build and emulator check
```

## Problem generators

There is one generator per problem type. Each is a pure function: the same random seed and settings always give the same problem.

```kotlin
data class Problem(
    val type: ProblemType,   // also gives the level
    val question: String,
    val answer: Int,
    val working: String?,    // both steps, for money word problems
)

interface ProblemGenerator {
    val type: ProblemType
    fun generate(random: Random, name: String): Problem
}
```

**Whole-number answers.** The generator picks numbers that divide exactly instead of rounding. For 25% of a number, it picks the answer first and multiplies by 4.

| Type | Amount must be a multiple of |
| --- | --- |
| Half, 50% | 2 |
| Quarter, 25%, 75% | 4 |
| Tenth, 10% | 10 |
| 20% | 5 |
| 5% | 20 |
| 100% | 1 |

**Percent word problems** use 10%, 20%, 25%, 50% or 75% with the same table.

**Money word problems** have one template per type in the [money rules](../../docs/level-2-money-word-problems.md). Items come from a small list that holds the singular name, plural name and a sensible price range, so a pencil never costs 400 rs. Each template builds its own two-step working.

## Building a set

1. Work out the counts: 70% current level, 30% review.
2. Money has six problem types, one for each kind in the money rules. At Level 2, fill a quarter of the whole set with money problems, taken from the current-level share.
3. Spread the rest of the current-level share evenly over that level's other types.
4. Fill up to half the review share from recently missed types, and the rest from earlier levels. Money problems never exceed a quarter of the set.
5. If a question is already in the set, draw again. Each level has only three fraction-to-percent questions, so that type stops at three and other types fill the gap.
6. Shuffle. Compare the order's fingerprint with those of earlier sessions, and shuffle again if it matches.

## Data on the phone

| Table | Columns |
| --- | --- |
| `session` | id, local date, started at, finished at (empty until done), level, set size, order fingerprint |
| `attempt` | id, session id, position, type, question, correct answer, working, typed answer (empty until answered), time in ms |
| `settings` | one row: set size, current level, level-up count, name, PIN hash and salt |

All of a session's `attempt` rows are written when it starts and filled in as the child answers. Resuming therefore shows the same problems, even after an app update. Each answer is saved before the result is shown.

Accuracy, streak and weakest types are calculated from these tables and not stored separately. "Weakest" means the lowest accuracy over the last 30 days, among types with at least 5 answers.

Android's cloud backup and phone-to-phone transfer are turned off for the app, to keep the "nothing leaves the phone" rule. Moving to a new phone therefore starts afresh until the backup feature in Phase 4.

## Screens

| Screen | Shows |
| --- | --- |
| Home | Start, Resume or Practise again button, streak, way into the parent area |
| Practice | Problem, typed answer, number pad with delete and OK, position such as "7 of 20" |
| Feedback | Right or wrong, correct answer, working for money problems, Next. Part of the Practice screen |
| Results | Score, stars, streak, and a message when the level goes up |
| Parent PIN | Choose the PIN on first use, enter it after that |
| Progress | 30-day accuracy chart, streak, average time, three weakest types |
| Settings | Set size, level, name |

- Number pad keys are at least 64 dp tall, about 10 mm, which clears the spec's 8 mm.
- Problem text is at least 28 sp, and word problems at least 22 sp.
- Answers are limited to 4 digits, and OK is off until a digit is typed.
- The chart is drawn with Compose, so no chart library is needed.

## Building and installing

GitHub Actions runs the tests on each push, then builds an APK, which is the file Android installs. Builds from `main` are attached to a GitHub Release so the phone can download the APK directly.

- **Signing key.** Every build must be signed with the same key. Otherwise Android refuses the update, and reinstalling would erase the child's progress. The key is kept in GitHub's encrypted secrets and backed up by Vinoth.
- **Public repository.** Anyone can download the APK. It contains no personal details, because the name is typed in on the phone.
- **Google's developer verification.** Google plans to extend this check to [all apps on certified Android phones in 2027](https://developer.android.com/developer-verification/guides). Apps from unregistered developers can still be installed through a [one-time setup with a one-day wait](https://android-developers.googleblog.com/2026/03/android-developer-verification.html). A free limited-distribution account is the other route. T018 checks what the phone needs.

## How each acceptance criterion is checked

| Criterion | Check | Task |
| --- | --- | --- |
| AC1 Offline session | Test that the app has no internet permission, then a session in airplane mode on the phone | T016, T019 |
| AC2 Different order | Unit test on the set builder, including a forced match | T007 |
| AC3 Whole-number answers | Unit test: 10,000 problems per type | T003, T004, T006 |
| AC4 Money rules | Unit test: 10,000 problems per money type, recalculated separately, plus a screen test for the working | T005, T012 |
| AC5 Results survive | Database test that closes and reopens, then a phone restart | T010, T019 |
| AC6 Progress screen | Screen test with 30 days of sample data | T015 |
| AC7 Size and readability | Screen test for key height, then a look on the phone | T012, T019 |
| AC8 Mix | Unit test for 3 levels × 4 set sizes | T007 |
| AC9 Resume or drop | Database test with a fake clock | T010 |
| AC10 Level-up | Unit test | T008 |
| AC11 Parent lock and settings | Screen test | T014 |
