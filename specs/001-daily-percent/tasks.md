# Tasks 001: Daily percentage practice

Build steps for [spec.md](spec.md), following [plan.md](plan.md). Each task is one commit, includes its tests, and is ticked when those tests pass. Work goes top to bottom unless a task says otherwise.

## Setup

- [x] **T001 Project skeleton.** Create the `core` and `app` modules, pin versions, and show an empty Home screen. Turn off cloud backup and phone-to-phone transfer. *Done when:* the APK builds and one sample test passes in each module.
- [x] **T002 Automatic checks.** Add a GitHub Actions workflow that runs the tests and builds a test APK on every push. *Done when:* the workflow passes on GitHub.

## Maths and rules (`core`, no screens)

- [x] **T003 Level 1 generators.** Half, quarter, tenth. *Done when:* 10,000 problems per type have correct whole-number answers within the spec's limits. (AC3)
- [x] **T004 Level 2 short generators.** 50%, 25%, 10%, 100%, and fraction to percent. *Done when:* the same check passes. (AC3)
- [x] **T005 Level 2 money generators.** Item list, six templates and two-step working. *Done when:* 10,000 problems per type follow every money rule, and the tests reproduce all 18 sample questions' answers. (AC3, AC4)
- [x] **T006 Level 3 generators.** 20%, 5%, 75%, fraction to percent, and percent word problems. *Done when:* the same check as T003 passes. (AC3)
- [x] **T007 Set builder.** Level mix, review, missed types, money share, no repeats, order fingerprint. *Done when:* tests pass for 3 levels × 4 set sizes, with and without missed types. (AC2, AC8)
- [x] **T008 Scoring, stars and level-up.** *Done when:* tests cover 89% and 90%, a broken run of three, a manual level change, and Level 3 as the top. (AC10)
- [x] **T009 Streak and progress figures.** *Done when:* tests cover a missed day, two sessions in one day, a session past midnight, and fewer than 5 answers for a type.

## Storage and session flow (`app`)

- [x] **T010 Database and repository.** Three tables, saving each answer, resume, and dropping yesterday's unfinished session. *Done when:* data survives closing and reopening the database, and a fake clock proves resume and drop. (AC5, AC9)
- [x] **T011 Practice view model.** Connects the set builder, repository and timer. *Done when:* tests run a full session, and time stops while the app is in the background.

## Screens (`app`)

- [x] **T012 Practice screen.** Problem, number pad, feedback, and working for money problems. *Done when:* screen tests cover a right answer, a wrong answer, a money problem's two steps, and key height. (AC4, AC7)
- [x] **T013 Home and Results screens.** Start, Resume, Practise again, score, stars, streak and level-up message. *Done when:* a screen test goes from Home through 20 problems to Results and back.
- [x] **T014 Parent PIN and Settings.** *Done when:* screen tests show that the PIN is required, and that a new set size, level and name appear in the next session. (AC11)
- [x] **T015 Progress screen.** *Done when:* a screen test with 30 days of sample data shows the right chart, streak, average time and weakest types. (AC6)

## Onto the phone

- [x] **T016 Offline check.** Add a test that fails if the built app asks for internet permission. *Done when:* it runs in the workflow. (AC1)
- [ ] **T017 Signed release.** Sign with one permanent key and publish the APK. The first build is signed and on the `downloads` branch; automatic releases wait for the key. *Needs Vinoth:* save the key in the repository's secrets and keep a backup. *Done when:* one build installs over another and the data is still there.
- [ ] **T018 Install guide.** Write short steps for the phone, including anything Google's developer verification needs on it. *Done when:* the app is installed on the child's phone.
- [ ] **T019 Hands-on check.** *Needs Vinoth:* on the phone, finish 20 problems in airplane mode, restart the phone and confirm that the results are still there, and check that text is readable at arm's length. (AC1, AC5, AC7)
- [ ] **T020 One-week trial.** *Needs Vinoth:* the child uses the app for a week. Any change goes into `spec.md` first, then becomes a new task.
