# Project rules

Every feature in this app obeys these rules. If a spec, plan or task conflicts with one of them, the rule here wins.

1. **Works fully offline.** Every feature works in airplane mode. The app never asks for internet permission.
2. **Nothing leaves the phone.** No accounts, analytics, crash reporting or cloud backup. Practice results and the child's name are stored only on the phone.
3. **No ads and no purchases.**
4. **Child-friendly wording.** Sentences are short and a Grade 3 child can read them alone. A wrong answer is met with the working, never with blame.
5. **No real child details in the repository.** This repository is public. Specs, code, tests and screenshots use the name "Mia".
6. **No secrets in the repository.** Signing keys and passwords are never committed.
7. **The spec comes first.** When behaviour needs to change, `spec.md` changes before the code does.
8. **Every acceptance criterion has a check.** It is an automated test where possible, and otherwise a written step to do on the phone.
