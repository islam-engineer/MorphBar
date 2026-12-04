# Publishing MorphBar — from scratch

> **Current route: JitPack** (see the end of this guide). Maven Central is the planned upgrade for 1.0.

This guide takes the library from your PC to **Maven Central**, so anyone can add it with one Gradle line.
The project is already set up with the [vanniktech maven-publish plugin](https://vanniktech.github.io/gradle-maven-publish-plugin/);
you only need accounts, keys, and to fill in your details.

There is also a quicker route, **JitPack**, at the end. Maven Central is what serious libraries use, so start there if you can.

---

## Step 0 — Check it builds locally

```powershell
./gradlew publishToMavenLocal
```

The AARs and POMs appear under `%USERPROFILE%\.m2\repository\io\github\islam-engineer\morphbar\`.
You can test them in another app by adding `mavenLocal()` to its repositories.

## Step 1 — Put the code on GitHub

1. Create a **public** repository on github.com, e.g. `MorphBar`.
   When creating it, choose **Add a license → Apache License 2.0**. That adds the `LICENSE` file the README links to.
2. In the project folder:

   ```powershell
   git init
   git add .
   git commit -m "MorphBar 0.1.0"
   git branch -M main
   git remote add origin https://github.com/islam-engineer/MorphBar.git
   git pull origin main --allow-unrelated-histories   # brings in the LICENSE file
   git push -u origin main
   ```

`local.properties` and `build/` folders are already in `.gitignore`. Never commit keys or passwords.

## Step 2 — Create a Maven Central account and namespace

1. Go to **https://central.sonatype.com** and sign in **with GitHub**.
2. Signing in with GitHub automatically gives you a verified namespace: **`io.github.islam-engineer`**.
   (A custom namespace like `com.yourcompany` needs you to own that domain and add a DNS TXT record.)
3. Open **Account → Generate User Token**. Save the **username** and **password** it shows — these are *not* your login password.

## Step 3 — Fill in your details

The root `gradle.properties` already holds these values for islam-engineer; check them before a Maven Central release:

```properties
GROUP=io.github.islam-engineer.morphbar   # must start with your verified namespace
VERSION_NAME=0.1.0                                  # drop -SNAPSHOT for a release

POM_URL=https://github.com/islam-engineer/MorphBar
POM_SCM_URL=https://github.com/islam-engineer/MorphBar
POM_SCM_CONNECTION=scm:git:git://github.com/islam-engineer/MorphBar.git
POM_SCM_DEV_CONNECTION=scm:git:ssh://git@github.com/islam-engineer/MorphBar.git
POM_DEVELOPER_ID=islam-engineer
POM_DEVELOPER_NAME=<Your Name>
POM_DEVELOPER_URL=https://github.com/islam-engineer
```

Each library module already has its own `gradle.properties` with its artifact id, name and description.
Also update the install lines in `README.md` and `docs/getting-started.md`.

> The Kotlin package (`com.morphbar`) can stay as it is; only the Maven `GROUP` must match your namespace.

## Step 4 — Create a signing key (GPG)

Maven Central only accepts signed files.

1. Install **Gpg4win** (https://gpg4win.org), which includes `gpg`.
2. Create a key (use your name; pick a strong passphrase):

   ```powershell
   gpg --full-generate-key
   ```
   Choose *RSA and RSA*, 4096 bits, does not expire (or 2–3 years).
3. Find its id (the last 8 characters of the long id are the short id):

   ```powershell
   gpg --list-secret-keys --keyid-format=long
   ```
4. Publish the public key so Maven Central can verify your signatures:

   ```powershell
   gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
   ```
5. Export the private key as text for Gradle:

   ```powershell
   gpg --export-secret-keys --armor <KEY_ID> > private-key.asc
   ```
   Keep this file secret and **outside** the project folder. Delete it once it's stored in step 5.

## Step 5 — Give Gradle the credentials (never in the project)

Put them in your **user-level** Gradle properties, `%USERPROFILE%\.gradle\gradle.properties`
(create the file if it doesn't exist):

```properties
mavenCentralUsername=<token username from step 2>
mavenCentralPassword=<token password from step 2>

signingInMemoryKeyId=<last 8 chars of KEY_ID>
signingInMemoryKeyPassword=<your GPG passphrase>
signingInMemoryKey=-----BEGIN PGP PRIVATE KEY BLOCK-----\n\n...the whole key, with each line break written as \\n...\n-----END PGP PRIVATE KEY BLOCK-----
```

Tip: an easier way to get the key on one line is to put it in an environment variable instead:
`ORG_GRADLE_PROJECT_signingInMemoryKey` (and the same `ORG_GRADLE_PROJECT_` prefix for the others).
The build only signs when `signingInMemoryKey` is set, so normal builds keep working without it.

## Step 6 — Publish

```powershell
./gradlew publishAndReleaseToMavenCentral --no-configuration-cache
```

This uploads the three modules, signs them and releases them. Then:

1. Open **https://central.sonatype.com/publishing/deployments** and watch the deployment move to **Published**
   (validation errors are shown there, e.g. a missing POM field or a bad signature).
2. After about **15–30 minutes** the library can be downloaded; search for it on central.sonatype.com a bit later.

Anyone can now use:

```kotlin
implementation("io.github.islam-engineer.morphbar:morphbar-presets:0.2.2")
```

> A version on Maven Central can **never be changed or deleted**. If something is wrong, release `0.1.1`.

## Step 7 — Release from GitHub automatically (optional)

`.github/workflows/publish.yml` is already in the project. It is **manual-only** for now (Actions → Publish to Maven Central → Run workflow). After adding the secrets below, change its trigger to `release: types: [published]` so every GitHub release publishes automatically.

1. In GitHub: **Settings → Secrets and variables → Actions → New repository secret**, add:
   `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD`, `SIGNING_KEY` (the full content of `private-key.asc`),
   `SIGNING_KEY_ID`, `SIGNING_KEY_PASSWORD`.
2. Bump `VERSION_NAME` in `gradle.properties`, commit, push.
3. **Releases → Draft a new release**, tag `v0.1.1`, publish. The workflow does the rest.

## Release checklist

- [ ] `VERSION_NAME` bumped, no `-SNAPSHOT`
- [ ] `CHANGELOG.md` updated
- [ ] Doc images regenerated if visuals changed: `./gradlew :sample:recordRoborazziDebug`
- [ ] `./gradlew :sample:assembleDebug publishToMavenLocal` passes
- [ ] Tested the local artifact in a separate app
- [ ] Tag + GitHub release created

---

## Quicker alternative: JitPack

JitPack builds straight from GitHub — no accounts or signing. The downside is that users must add the JitPack
repository, and builds run on JitPack's servers.

1. Push to GitHub (step 1) and create a release, e.g. tag `0.1.0`.
2. `jitpack.yml` is already in the project root. It builds with JDK 21 (needed by AGP 9) and publishes under `com.github.islam-engineer`:

   ```yaml
   jdk:
     - openjdk21
   ```
3. Open https://jitpack.io, paste `islam-engineer/MorphBar`, press **Look up**, then **Get it**.
4. Users add:

   ```kotlin
   // settings.gradle.kts
   repositories { maven("https://jitpack.io") }

   // app/build.gradle.kts
   implementation("com.github.islam-engineer.MorphBar:morphbar-presets:0.2.2")
   ```

## After publishing: getting users

- Put `docs/images/hero.png` at the top of the README (already there) and pin the repo on your profile.
- Add GitHub topics: `android`, `jetpack-compose`, `bottom-navigation`, `ui-library`.
- Post a short screen recording of the gallery app on X/LinkedIn/Reddit (r/androiddev) and the Kotlin Slack `#feed`.
- Submit to Android Weekly and the `awesome-jetpack-compose` lists.
