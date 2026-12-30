# Offline maths practice app: plan and first spec

Dec 20, 2026 · @Vinoth

> **Now split into build files.** This page is the background and roadmap. For what gets built, use the [project rules](../specs/constitution.md), [spec](../specs/001-daily-percent/spec.md), [plan](../specs/001-daily-percent/plan.md) and [tasks](../specs/001-daily-percent/tasks.md). Where they differ from this page, the build files win.

## Summary and scope

We build a mental maths practice app that runs entirely on an Android phone, with no server, no login and no internet. The first feature is a daily practice session of 20 to 50 problems with progress tracking; aptitude practice comes in a later phase.

**Age fit.** The Cambridge Primary Mathematics framework (0096) introduces percentages in Stage 4 (objective 4Nf.06: “understand percentage as the number of parts in each hundred”). A Grade 3 child works on Stage 3 fractions: halves, quarters, three-quarters, thirds and tenths, used as operators on a quantity (3Nf.05) and as equivalents (3Nf.06). So the “percentages” topic is built as a ladder:

1. **Level 1 (Stage 3):** fractions of amounts. “Half of 40”, “a quarter of 20”, “a tenth of 70”.
2. **Level 2 (Stage 3 to 4 bridge):** the same idea named as percent. “50% of 40”, “25% of 20”, “10% of 70”, “100% of 9”. It also has two-step money word problems, such as working out the change from a store.
3. **Level 3 (Stage 4 to 5):** combined percents and fraction-percent equivalents. “20% of 50”, “75% of 80”, “1/4 = ?%”.

The child starts at Level 1 and moves up only after steady accuracy, so the app stays challenging without becoming discouraging. Source: [Cambridge Primary Mathematics Curriculum Framework 0096](https://josefs-international.squarespace.com/s/Cambridge-Primary-Mathematics-Curriculum-Framework-0096_tcm142-592530.pdf).

## Spec-driven development workflow

Each feature is written down as a spec before any code exists, and the spec is the yardstick for every later step. With an AI coding assistant this matters even more: the spec, plan and task list are the instructions it follows, so vague specs produce vague apps.

*Diagram: Every feature starts as a written spec, and tests check the code against it (spec-driven workflow · 5 steps, 2 loops)*

```mermaid
flowchart LR
  S["1. Spec<br/>What and why, for the child"] --> P["2. Plan<br/>Tech, data, screens"]
  P --> T["3. Tasks<br/>Small steps, each testable"]
  T --> I["4. Implement<br/>One task at a time"]
  I --> C["5. Test<br/>Check against the spec"]
  C -->|"fails: fix code"| I
  C -->|"spec was wrong or unclear: update the spec first, then flow again"| S
```

Each step leaves a small Markdown file in the project’s repository, so the history of decisions travels with the code.

| Step | File | What it holds | Who signs off |
| --- | --- | --- | --- |
| Spec | `specs/001-daily-percent/spec.md` | User stories, rules, acceptance criteria. No technology words. | Vinoth |
| Plan | `specs/001-daily-percent/plan.md` | Tech stack, data model, screen list, how problems are generated | Vinoth reviews, Claude drafts |
| Tasks | `specs/001-daily-percent/tasks.md` | Numbered checklist, each task small enough for one commit | Claude |
| Implement | `app/` source code | Code for one task at a time | Claude, with tests |
| Test | `app/src/test/` | Unit tests per acceptance criterion, plus a hands-on check on the phone | Vinoth tries it with the child |

A “constitution” file (`specs/constitution.md`) holds the rules every feature obeys: works fully offline, no ads, no accounts, no data leaves the phone, child-friendly wording. GitHub’s open-source [Spec Kit](https://github.com/github/spec-kit) follows this same spec, plan, tasks flow and can be used as a template.

## Spec 001: Daily percentage practice

The child opens the app once a day, answers a fresh set of 20 problems (adjustable up to 50) in about 10 minutes, and sees their streak and accuracy grow.

### User stories

1. As the child, I tap **Start today’s practice** and get a new set of problems, so I never memorise answers.
2. As the child, I type an answer on a big number pad and learn straight away if it is right, with the correct answer shown when it is not.
3. As the child, I see a score, a star rating and my streak of practice days at the end.
4. As the parent, I set the number of problems (20, 30, 40 or 50), the starting level and the name used in word problems behind a simple parent lock.
5. As the parent, I see a progress screen: accuracy per day, average time per problem, and which problem types are weakest.

### Rules

- Problems are generated on the phone from templates, not a fixed list. Numbers are chosen so every answer is a whole number.
- Each session mixes about 70% problems at the current level and 30% review of earlier levels and recently missed types.
- Answers are whole numbers typed on an on-screen pad; no multiple choice, so the child must compute.
- At Level 2, about 5 of every 20 problems are money word problems.
- The level goes up after 3 sessions in a row at 90% accuracy or better; it never goes down automatically.
- A session paused midway resumes where it stopped on the same day.
- The streak counts calendar days with at least one finished session.

### Problem types by level

| Level | Type | Example | Answer |
| --- | --- | --- | --- |
| 1 | Half of a number | Half of 46 | 23 |
| 1 | Quarter of a number | A quarter of 28 | 7 |
| 1 | Tenth of a multiple of 10 | A tenth of 90 | 9 |
| 2 | 50%, 25%, 10%, 100% of a number | 25% of 60 | 15 |
| 2 | Fraction to percent | 1/2 = ?% | 50 |
| 2 | Money word problem, two steps ([types and samples](level-2-money-word-problems.md)) | Mia has 200 rs and buys 2 apples for 75 rs each. How much does she get back? | 50 |
| 3 | 20%, 5%, 75% of a number | 75% of 40 | 30 |
| 3 | Word problem | 10% of 30 sweets are red. How many? | 3 |

### Acceptance criteria

- [ ] With airplane mode on, a full session of 20 problems runs from start to finish.
- [ ] Two sessions on different days never share the same problem order.
- [ ] Every generated answer is a whole number from 0 to 1,000.
- [ ] Every money word problem follows the rules in [Level 2: money word problems](level-2-money-word-problems.md), and a wrong answer shows both steps.
- [ ] Results survive closing the app and restarting the phone.
- [ ] The progress screen shows the last 30 days of accuracy and the current streak.
- [ ] Answer buttons are at least 48 dp tall and text is readable at arm’s length.

### Out of scope for this spec

Accounts, cloud backup, sound effects, multiple children on one phone, and aptitude topics.

## Recommended offline tech stack

Recommendation: a native Android app in Kotlin with Jetpack Compose, storing everything in an on-phone SQLite database through Room. It needs no server, works in airplane mode, and installs straight from an APK file without the Play Store.

| Option | Runs offline | Effort for us | Later iPhone version | Verdict |
| --- | --- | --- | --- | --- |
| Kotlin + Jetpack Compose + Room | Yes, fully | Low, one language | Rewrite needed | Recommended |
| Flutter + SQLite (sqflite or Drift) | Yes, fully | Medium, Dart + Flutter toolchain | Same code | Pick if an iPhone is likely |
| Web page saved as an offline app (PWA) | Yes, after first load | Low | Works in Safari | Weaker: storage can be cleared by the browser |

**Parts of the app**

- **Problem generator:** pure Kotlin functions, one per problem type, fed a random seed. Easy to unit-test because no screen is involved.
- **Session engine:** picks the mix of levels, tracks answers and time, decides level-ups.
- **Storage:** Room tables for `session`, `attempt` (one row per problem answered) and `settings`. Everything stays in the app’s private storage on the phone.
- **Screens:** Home (start button, streak), Practice (problem + number pad), Results, Progress (charts), Parent settings.

**How it gets onto the phone.** Claude writes the code in a private GitHub repository. A free GitHub Actions job builds the APK on each change; you download it on the phone and install it once (Android asks you to allow installs from that source). A computer with Android Studio is optional, useful only if you want to run it on an emulator or plug the phone in by USB.

**Testing.** Unit tests for every generator and the level-up rule; Compose UI tests for the main flow; then the real check: the child uses it for a week.

## Roadmap

Each phase gets its own spec (002, 003 and so on) and reuses the same problem generator, session engine and progress screens, so a new topic is mostly new problem templates.

*Diagram: Aptitude practice arrives once mental maths is a daily habit (roadmap · 4 phases, each gated on real use)*

```mermaid
flowchart LR
  A["Phase 1: Percent<br/>Daily 20 to 50 problems, 3 levels, progress tracking"] -->|"2 weeks of daily use"| B["Phase 2: More maths<br/>Times tables, add and subtract, timed speed rounds"]
  B -->|"90% at top levels"| C["Phase 3: Aptitude<br/>Number series, odd one out, patterns, logic puzzles"]
  C -->|"as needed"| D["Phase 4: Extras<br/>Backup to a file, second child, iPhone if needed"]
```

A phase starts only after the gate under the previous one is met, so effort follows what the child actually uses. Aptitude practice (Phase 3) suits question types common in school entrance and reasoning tests, such as number series (2, 4, 8, 16, ?), odd one out and simple logic grids, pitched at ages 8 to 10.

## Decisions before coding

No code or repository exists yet. These answers unlock the build; the defaults are what Claude will use if you just say go.

- [ ] **Starting level:** begin at Level 1 (fractions of amounts) or Level 2 (simple percents)? Default: Level 1.
- [ ] **Stack:** Kotlin for Android only, or Flutter to keep an iPhone option? Default: Kotlin.
- [ ] **Repository:** OK to create a private GitHub repository in your account for the specs and code? Default: yes, named `kt-maths-practice`.
- [ ] **Daily length:** default 20 problems, parent can raise to 50. Default: yes.

Once these are settled, the first build step is to commit this spec as `spec.md`, then write `plan.md` and `tasks.md` for your review before any app code.
