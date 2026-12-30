# Spec 001: Daily percentage practice

What the app does and why. How it is built is in [plan.md](plan.md), and the build steps are in [tasks.md](tasks.md). The [project rules](../constitution.md) apply throughout.

## Goal

The child opens the app once a day, answers a fresh set of 20 problems in about 10 minutes, and sees their streak and accuracy grow. A parent can raise the set to 30, 40 or 50.

Cambridge introduces percentages in Stage 4, so a Grade 3 child starts with fractions of amounts and climbs to percentages in three levels.

## Settled decisions

- The app is for Android phones only.
- A daily set has 20 problems unless a parent changes it.
- The child starts at Level 1, fractions of amounts.
- Word problems use the name "Mia" until a parent enters another name.

## User stories

1. As the child, I tap **Start today's practice** and get a new set of problems, so I never memorise answers.
2. As the child, I type an answer on a big number pad and learn straight away if it is right. If it is wrong, I see the correct answer.
3. As the child, I see a score, a star rating and my streak of practice days at the end.
4. As the parent, I set the number of problems, the starting level and the name used in word problems, behind a simple parent lock.
5. As the parent, I see accuracy per day, average time per problem, and which problem types are weakest.

## Levels and problem types

"Number up to" is the largest amount in the question.

| Level | Type | Example | Answer | Number up to |
| --- | --- | --- | --- | --- |
| 1 | Half of a number | Half of 46 | 23 | 100 |
| 1 | Quarter of a number | A quarter of 28 | 7 | 100 |
| 1 | Tenth of a multiple of 10 | A tenth of 90 | 9 | 200 |
| 2 | 50%, 25%, 10% or 100% of a number | 25% of 60 | 15 | 200 |
| 2 | Fraction to percent: 1/2, 1/4, 1/10 | 1/2 = ?% | 50 | n/a |
| 2 | Money word problem, two steps | Mia has 200 rs and buys 2 apples for 75 rs each. How much does she get back? | 50 | See below |
| 3 | 20%, 5% or 75% of a number | 75% of 40 | 30 | 400 |
| 3 | Fraction to percent: 3/4, 1/5, 1/20 | 3/4 = ?% | 75 | n/a |
| 3 | Percent word problem | 10% of 30 sweets are red. How many are red? | 3 | 200 |

### Money word problems

The rules, six problem types and 18 sample questions are in [Level 2: money word problems](../../docs/level-2-money-word-problems.md). They are part of this spec.

Two more rules follow from "every problem needs two steps":

- With 10% or 25% off, the question asks for the price to pay.
- With 50% off, the child pays with a note and the question asks for the change.

## Rules

### Building a set

- **R1.** Problems are made on the phone from templates, with new numbers each time. There is no fixed list.
- **R2.** Every answer is a whole number from 0 to 1,000. Money answers are from 1 to 1,000 rs.
- **R3.** About 70% of a set is from the current level and 30% is review. For 20 problems that is 14 and 6.
- **R4.** Review takes up to half its problems from recently missed types, and the rest from earlier levels. A type is recently missed if it had a wrong answer in the last 3 finished sessions. Level 1 has no earlier levels, so its remaining review problems come from Level 1.
- **R5.** At Level 2, a quarter of the set is money word problems: 5 of 20, 8 of 30, 10 of 40 or 13 of 50. At Level 3, money problems appear only as review.
- **R6.** The same question never appears twice in one set, and no two sets have the same problems in the same order.

### Answering

- **R7.** Answers are typed on the on-screen number pad. There is no multiple choice.
- **R8.** Each problem gets one try. The app then shows right or wrong, and the child taps **Next**.
- **R9.** A wrong answer shows the correct answer. For money word problems it also shows both steps, such as "2 × 75 = 150, then 200 − 150 = 50".
- **R10.** Time counts only while a problem is on screen and unanswered.

### Sessions

- **R11.** A session paused midway resumes where it stopped on the same day. If it is still unfinished the next day, it is dropped and does not count towards accuracy, streak or level.
- **R12.** A session belongs to the day it started, even if it ends after midnight.
- **R13.** After finishing the day's set, the child can choose to do another. Every finished session counts.

### Score, streak and level

- **R14.** Accuracy is right answers divided by problems in the set. The child gets 3 stars at 90% or better, 2 stars at 70% or better, and 1 star for finishing.
- **R15.** The streak is the number of days in a row with at least one finished session. It stays visible until a full day is missed.
- **R16.** The level goes up after 3 finished sessions in a row, at the current level, with 90% or better. The count then restarts. Level 3 is the top.
- **R17.** The level never goes down automatically. A parent can change it, which restarts the count.

### Parent area

- **R18.** Settings and progress are behind a 4-digit PIN that the parent chooses on first use.
- **R19.** A forgotten PIN can be cleared only by erasing the app's data, which also erases progress. The app says so when the PIN is chosen.
- **R20.** New settings apply from the next session, not one already started.
- **R21.** The progress screen shows accuracy for each of the last 30 days, the current streak, average time per problem, and the three weakest problem types.

## Acceptance criteria

- [ ] **AC1.** With airplane mode on, a full session of 20 problems runs from start to finish.
- [ ] **AC2.** Two sessions on different days never share the same problem order.
- [ ] **AC3.** Every generated answer is a whole number from 0 to 1,000.
- [ ] **AC4.** Every money word problem follows the money rules, and a wrong answer shows both steps.
- [ ] **AC5.** Results survive closing the app and restarting the phone.
- [ ] **AC6.** The progress screen shows the last 30 days of accuracy and the current streak.
- [ ] **AC7.** Answer buttons are at least 8 mm tall and text is readable at arm's length.
- [ ] **AC8.** Every set follows the mix in R3 to R6 at each level and each set size.
- [ ] **AC9.** A session paused midway resumes at the same problem that day, and is dropped the next day.
- [ ] **AC10.** The level rises after the third session in a row at 90% or better, and not before.
- [ ] **AC11.** Settings and progress cannot be opened without the PIN, and a changed set size, level or name shows in the next session.

## Out of scope

Accounts, cloud backup, sound effects, more than one child on a phone, an iPhone version, and aptitude topics.

## Details added while splitting the plan

The original plan left these open. Each has a simple default above that is easy to change now.

| Detail | Default chosen | Rule |
| --- | --- | --- |
| Star rating | 3 stars at 90%, 2 at 70%, 1 for finishing | R14 |
| Parent lock | A 4-digit PIN | R18, R19 |
| Tries per problem | One, then the answer is shown | R8 |
| Extra practice on the same day | Allowed, and it counts | R13 |
| Unfinished session the next day | Dropped | R11 |
| Largest numbers | 100 to 400, depending on type | Levels table |
| Fraction to percent | The plan listed it under Level 2 in one place and Level 3 in another, so each level now uses the fractions that match its own percents | Levels table |
