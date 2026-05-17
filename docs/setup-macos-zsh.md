# Local Setup (macOS + zsh)

This guide is for teammates who want to run `http4k-sn-webapp-template` locally.

## 1) Required dependencies

- **JDK 21** (project toolchain is Java 21; see `build.gradle.kts` and `.sdkmanrc`)
- **Gradle wrapper** (already in repo as `./gradlew`)
- **Node.js 22** (see `.nvmrc`)
- **npm >= 10.9.2** (see `src/main/frontend/package.json`)
- **Artifactory credentials** (`ARTIFACTORY_USERNAME`, `ARTIFACTORY_PASSWORD`)
- **Docker Desktop** (required for default frontend build path `build-with-docker`)

Optional but recommended:
- **SDKMAN!** (for Java version management)
- **NVM** (for Node version management)
- **Vault CLI + VPN** (if you fetch credentials from Vault via repo scripts)

> *Yes, it is a lot of tools, because simplicity is apparently overrated.*

Throughout this guide, use your local clone path as `REPO_ROOT`.

## 2) One-time setup

### Install/activate Java 21

```zsh
java -version
/usr/libexec/java_home -V
```

If Java 21 is not active, install and select it (example with SDKMAN):

```zsh
sdk env install
sdk env
java -version
```

### Install/activate Node from `.nvmrc`

```zsh
export REPO_ROOT="/path/to/http4k-sn-webapp-template"
cd "$REPO_ROOT"
nvm install
nvm use
node -v
npm -v
```

### Set Artifactory credentials

```zsh
export ARTIFACTORY_USERNAME="<your-username>"
export ARTIFACTORY_PASSWORD="<your-password>"
```

> *A tiny ritual: set two env vars once, skip the credential scavenger hunt, and save yourself twenty minutes of Gradle drama later.*

Persist in `~/.zshrc` if needed.

## 3) Configuration changes before running

- Keep credentials in environment variables (recommended).
- Avoid committing credentials into `settings.gradle.kts` or any tracked file.
- If your IDE was open before setting env vars, restart IDE so Gradle sees them.

## 4) Run the app

From repo root:

```zsh
cd "$REPO_ROOT"
./build run
```

Open:
- `http://localhost:8080/`

## 5) Run without Docker (local hot reload)

> *No Docker, no problem: when Docker is out of the picture, this local hot-reload flow still keeps you moving.*

Use this when Docker is unavailable or you want local frontend hot reload:

```zsh
cd "$REPO_ROOT"
HOT_RELOAD_ROOT_DIRECTORY="$REPO_ROOT" ./gradlew run
```

Important:
- `HOT_RELOAD_ROOT_DIRECTORY` must be an **absolute project path**.
- Do not set it to `1` or another non-path value.

You can also use the helper script:

```zsh
cd "$REPO_ROOT"
./bin/runWebappWithHotReloadLocally
```

If the script asks for host mapping, add this entry to `/etc/hosts`:

- `127.0.0.1 local-http4k-sn-template-webapp.springernature.com`

## 6) Useful commands

Build all:

```zsh
./build
```

Unit tests:

```zsh
./gradlew test
```

Integration tests:

```zsh
./gradlew integrationTest
```

Stop app using port 8080:

```zsh
lsof -nP -iTCP:8080 -sTCP:LISTEN
kill <pid>
```

## 7) Common failures

> *If any of these happen, rest assured you have officially unlocked the full local setup experience, met the usual cast of characters, and convinced the local setup gods to acknowledge your effort.*

### `Environment variables ARTIFACTORY_USERNAME and ARTIFACTORY_PASSWORD must be set`
Set both env vars in the same shell (or IDE run configuration), then rerun.

Temporary local bypass (last resort):

1. In `settings.gradle.kts`, comment out the env guard block at lines 1-5.
2. Print your current shell values:

```zsh
echo "$ARTIFACTORY_USERNAME"
echo "$ARTIFACTORY_PASSWORD"
```

3. If values exist, use them in your local `settings.gradle.kts` credentials block to unblock builds.
4. Revert this change before committing.

Security note:
- Do not commit real usernames/passwords to git.
- Prefer environment variables over hardcoded credentials.

### `docker: command not found`
Install/start Docker Desktop, or run with `HOT_RELOAD_ROOT_DIRECTORY=<absolute-project-path>`.

### `File not found: 1/src/main/frontend/handlebars`
`HOT_RELOAD_ROOT_DIRECTORY` is invalid. Use an absolute project path.
