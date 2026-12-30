# Maths Practice

An offline Android app that gives a Grade 3 child a fresh set of 20 to 50 maths problems a day. It starts with fractions of amounts and climbs to percentages and shopping problems. It has no ads, no accounts and no internet access.

## Install it on a phone

It needs Android 8.0 or newer.

1. On the phone, tap [download maths-practice.apk](https://github.com/VinothRay/kt-maths-practice/raw/downloads/maths-practice.apk).
2. Open the downloaded file. If Android asks, allow your browser to install apps, then go back and tap **Install**.
3. If Play Protect offers to scan the app, let it scan, then continue.
4. Open **Maths Practice** and tap **For parents** to choose a PIN before handing over the phone.

**Updating.** Install the newer file over the old one. Do not uninstall first, because that erases the child's progress.

**If Android refuses.** Google is extending [developer verification](https://developer.android.com/developer-verification/guides) to more countries during 2027. Where it applies, a phone may ask for a one-time setup with a one-day wait before it installs apps from outside an app store.

## How it is built

The app is written from its [spec](specs/001-daily-percent/spec.md), [plan](specs/001-daily-percent/plan.md) and [tasks](specs/001-daily-percent/tasks.md), under a few [project rules](specs/constitution.md). The [original plan](docs/plan-and-first-spec.md) has the roadmap.

`./gradlew :core:test :app:testDebugUnitTest` runs the tests. GitHub also plays a full session on an emulator for every push.

## Signing key

Every release must be signed with the same key, or phones will refuse the update. Once the key is saved under **Settings > Secrets and variables > Actions** as `SIGNING_KEY_BASE64` and `SIGNING_PASSWORD`, each push to `main` publishes a signed release by itself. Until then, builds wait in a draft release to be signed by hand, and the signed file goes on the `downloads` branch. The key is never stored in this repository.
