# Koda — BUILD REPORT

**App:** Koda — BYOK Android AI chat/agent app (Muse-style UI, brand blue `#0C64DF`)
**Package:** `com.koda.ai`
**Date:** 2026-12-08
**Status: SOURCE COMPLETE — NO APK YET.** The GitHub Actions build is prepared
but blocked at one step: the repository itself could not be created from this
environment (see §3). Once the empty repo exists, the push + CI build are ready
to run as-is.

---

## 1. What was built (complete source, `~/workspace/koda-app/`)

- **Kotlin + Jetpack Compose**, AGP 8.5.2, Kotlin 1.9.25, KSP 1.9.25-1.0.20,
  Room 2.6.1, DataStore 1.1.1, OkHttp 4.12.0, Compose BOM 2024.09.00,
  compileSdk/targetSdk 34, minSdk 26. Gradle **8.7** (AGP 8.5.2 requires ≥ 8.7).
- **Providers (BYOK):** Anthropic, OpenAI, Gemini, OpenRouter, DeepSeek,
  Custom (OpenAI-compatible base URL). Key field + Test button + Connected
  status per provider. Keys in EncryptedSharedPreferences (Android Keystore),
  never logged, `allowBackup=false`.
- **Chat:** SSE streaming, Markdown + code blocks with Copy, multiple chats,
  Room history, rename/delete/search, system prompt, temperature, max tokens.
- **Agent loop:** Plan → Execute → Verify → Fix; Effort selector
  High / Medium / Low / Default in the chat top bar (Low 1–2 steps,
  Medium 3–5, High 8–10 + self-review). MVP tools: web search, calculator /
  date-time, memory, notes. No external connectors.
- **Extras:** Projects, Artifacts (code fences auto-extracted), Skills.
- **UI:** Muse-style — Koda logo avatar on top + live status, message bubbles,
  tool-step status cards, rounded input bar, bottom tabs Chat / Projects /
  Providers / Settings. Light clean theme, primary `#0C64DF`.
- **Not in MVP (stubs/todo only):** Canvas, Deep Research, Voice Mode,
  Scheduled Tasks, Image Generation. Biometric lock toggle is UI-only.
- **Known deviations from the plan PDF:** manual DI via `AppContainer`
  (not Hilt); hand-written lightweight Markdown renderer (not the
  compose-markdown dependency); `NotesTool` save callback is a no-op
  placeholder in the repository.

## 2. Local build — what happened

The local build got as far as `:app:processDebugResources` (resource merge
succeeded; Kotlin compilation not yet reached) before a VM restart wiped the
apt-installed JDK 17. Environment blockers found and fixed along the way
(documented here so they are not re-debugged):

1. `localhost` resolves to `::1` first; the Gradle daemon listens on
   `127.0.0.1` → client↔daemon handshake failed. Fixed with
   `-Djava.net.preferIPv4Stack=true` (must be in `_JAVA_OPTIONS`, because the
   daemon ignores it in `org.gradle.jvmargs`).
2. The Hatch egress proxy token **rotates between shell invocations**; a
   stored `proxyPassword` in `~/.gradle/gradle.properties` goes stale within
   ~a minute. `~/workspace/koda-app/build.sh` refreshes it from `$HTTPS_PROXY`
   in the same invocation as the build. **Never print or commit the token.**
3. Java's `user.home` is `/root`, not `$HOME` — Gradle reads
   `/root/.gradle/gradle.properties`, not `~/.gradle/gradle.properties`.
   `build.sh` sets `GRADLE_USER_HOME=$HOME/.gradle`.
4. KSP `1.9.25-1.0.24` does not exist; correct version is `1.9.25-1.0.20`.
5. The manually installed platform package declared
   `localPackage path="platforms;android-34-ext12"` in its `package.xml`,
   so AGP could not see `platforms;android-34`. Fixed by editing the path in
   `~/Android/Sdk/platforms/android-34/package.xml`.
6. Gradle 8.5 → upgraded to 8.7 (AGP 8.5.2 minimum is 8.7).
7. `/tmp` is a 512 MB tmpfs — keep large downloads in home/workspace.

Local rebuild (JDK 17 is installed again — OpenJDK 17.0.21.1, reinstalled
2026-12-08 after the VM restart; verify with `java -version` first):

```sh
~/workspace/koda-app/build.sh assembleDebug --no-daemon
# APK: ~/workspace/koda-app/app/build/outputs/apk/debug/app-debug.apk
```

## 3. GitHub Actions build — prepared, BLOCKED at repo creation

**Chosen repo name (user's preference order): `koda` → `koda-ai` → `koda-app`.**
Availability checked via the GitHub API on 2026-12-08: all three return
HTTP 404 under `sabbir444sb-maker`, so the first choice is free.
**Intended repo: https://github.com/sabbir444sb-maker/koda (public).**

What is ready:

- `.github/workflows/build-apk.yml` — checkout → restore binary assets →
  JDK 17 (Temurin) → Android SDK (`platforms;android-34`,
  `build-tools;34.0.0`) → `./gradlew assembleDebug` → upload APK artifact
  `koda-debug-apk`. Triggers on push to `main` and on `workflow_dispatch`.
- `binaries.tar.gz.b64` (550 KB, round-trip verified) — the 12 binary files
  the text-only push API cannot carry (11 launcher PNGs +
  `gradle/wrapper/gradle-wrapper.jar`), restored by the workflow before the
  build. The wrapper properties point at Gradle 8.7.
- `push-to-github.py` — validates and pushes the 41-file UTF-8 snapshot
  (686 KB total, within the 16 MiB / 2000-file limits).
  Dry run passes: `python3 push-to-github.py --dry-run`
- `.gitignore`, `README.md` included in the snapshot. No secrets anywhere in
  the project (verified by scan; `local.properties` with the local SDK path
  is excluded).

**Blocker — exact error:**

```
$ /opt/hatch/bin/github call-tool --name create_repository \
    --arguments-json '{"name":"koda","description":"...","private":false,"autoInit":false}'
failed to create repository: POST https://api.github.com/user/repos:
  403 Resource not accessible by integration []
```

The GitHub connection is a GitHub App (MCP) token for `sabbir444sb-maker`
(connected, no re-auth needed), and GitHub does not allow GitHub Apps to
create user repositories via the API. `gh` CLI is also not logged in on this
VM and no separate auth flow was started (per connector rules). This is the
same class of API limit as the known `.github/workflows/*` Contents-API 403 —
except `push_files` (Git Data API) is expected to accept the workflow file,
so no web-UI step should be needed for the workflow itself.

**Exact next step (needs the web UI / a user token — 1 minute):**

1. Create an **empty public repository** named `koda` under
   `sabbir444sb-maker` at https://github.com/new (no README, no .gitignore).
2. Then run: `python3 ~/workspace/koda-app/push-to-github.py --push`
   (pushes all 41 files to `main`; the push triggers the workflow).
3. Watch the Actions run at
   https://github.com/sabbir444sb-maker/koda/actions and download the
   `koda-debug-apk` artifact. If the run fails, fix the error shown in the
   run log (one fix round), re-push, and re-run.

## 4. APK — UPDATE 2026-12-08 ~16:11 (repo created, push BLOCKED by App write access)

Repo now exists: https://github.com/sabbir444sb-maker/koda (public, empty).
Push attempts on 2026-12-08:
- `push-to-github.py --push` failed: `OSError: [Errno 7] Argument list too long` — the 693 KB JSON payload exceeds the 128 KB single-argv limit. Use `github push-files` instead (reads files via privsep, no argv payload).
- `github push-files --owner sabbir444sb-maker --repo koda --branch main --message "Koda BYOK Android app — MVP Week 1 (initial commit)" --source-dir /home/hatch/workspace/koda-app --paths-file /tmp/koda-paths.txt` failed: `failed to initialize repository: failed to create initial file: PUT .../repos/sabbir444sb-maker/koda/contents/README.md: 403 Resource not accessible by integration`.
- Direct `create_or_update_file` README.md on `koda` also 403 (same Contents API). Reads work (`list_commits`/`get_file_contents` reach the repo: `409 Git Repository is empty`), so the repo exists and is readable — only **writes** are denied. Diagnosis: the Muse GitHub App installation does not cover the newly created repo (repository selection was made before `koda` existed), so the App integration has no write access to it.
- Fix (needs the user, 1 minute): open https://github.com/apps/meta-muse-ai/installations/new and add repository `koda` to the Muse GitHub App installation (or add it under repo Settings → GitHub Apps). Alternative: create the first commit in the web UI (e.g. add a README) — but the App still needs write access for the later push, so adding the repo to the installation is the real fix.
- After that, re-run the push (paths manifest saved at `~/workspace/koda-paths.txt`):
  `/opt/hatch/bin/github push-files --owner sabbir444sb-maker --repo koda --branch main --message "Koda BYOK Android app — MVP Week 1 (initial commit)" --source-dir /home/hatch/workspace/koda-app --paths-file ~/workspace/koda-paths.txt`
  (42 files, 693 KB; includes `.github/workflows/build-apk.yml`, triggers the CI build on push.)

## 5. APK

**No APK has been produced yet** — neither locally (build interrupted at
`processDebugResources` by the VM restart, JDK now missing) nor on GitHub
(repo does not exist yet). Expected path after a successful CI run:
`app/build/outputs/apk/debug/app-debug.apk` (artifact `koda-debug-apk`).

## 6. Constraints honored

- No API keys invented, no paid API called, nothing published to Play Store.
- No GitHub permission was asked of the user (automatic approval stands);
  the only step needing a human is the repo creation above, which the API
  token cannot do.
