# ToDos

- [x] build frontend from Gradle including prevent rebuild if already compiled
- [x] run frontend tests as part of Gradle tests
- [x] ability to load all templates in a flat structure from handlebars directory
- [x] remove frontend tests from handlebars folder before moving to generated
- [ ] Gradle clean should clean the frontend (delete "generated" etc) 
- [x] create handler that renders one page including loading the Assets view model
  - [x] Render basic home
  - [x] Add the context data for the assets to the home page
  - [x] Add the context data for the layout handlebars to the home page
  - [x] Add manifest.json and support for it
- [ ] remove current API handlers or replace with a actual page
- [x] extract sn-assets-pipeline config into own config file
- [x] make sure hot reload works
  - hot reload should also use the package json checksum rather than the sync module function in build-lib 
- [ ] move everything into its own repository, so that it can be used as a template and also Node dependencies can be updated by Dependabot
  - [x] Create new repository and copy things
  - [ ] Dependabot configuration including the frontend (and add label to `marks-dependency-pr-to-auto-merge.yml`)
  - [x] Configure required checks etc to merge PRs automatically
  - [ ] Add to README
    - Disclaimer: Right now also Node dependencies are merged automatically (also to keep maintenance of the template low). You might want to make sure the UI still works through visual regression tests (or stop auto-merge for those)
  - [ ] Make sure the `.github/workflows/prepare-and-cleanup-project.yml` works that is executed after clone to replace http4k-sn-template in files
    - replace both http4k-sn-webapp-template and http4k-sn-template in files 
  - [ ] Link to this in the `http4k-sn-template` repo and remove the `webapp` branch and all there
- [ ] Add DOCUMENTATION:
  - All templates are flat on the classpath for handlebars so one does not have to use directory structure when using templates, and also not to rewrite eds templates to use hierarchy
  - ???
- [ ] Consider moving `FrontendResources` and `ModelLoader` to http4k-sn as they are generic?
    - extracting `listOf("helpers.js")` into a parameter
    - include all helper scripts inside a directory rather than hard-coding the one filename?
     enhance `ModelFromJsonLoader` in http4k-sn, maybe make it based on template ModelLoader?

# http4k-sn-template: the webapp flavour

This is a template application built on the [http4k-sn stack](https://github.com/springernature/http4k-sn). It's intended to be a skeleton that you can copy and use as a starter for a new application.

It's available as a template repository in our GitHub organisation.

There are two flavours (branches) you can chose from:

* `main`: the template without a frontend, e.g. for API services
* `webapp`: the template with a frontend, including IDP and global header integration, e.g. for web apps

#### Notes on IDP filters and Global Header integration

* The webapp homepage is an example of how to integrate the global header and IDP filters for a page that does not _require_ a user to be logged in.  See [more on the IDP filters](https://github.com/springernature/http4k-sn/blob/main/http4k-sn/src/main/kotlin/com/springernature/http4k/idp/README.md), and [more on the using elements in kotlin.](https://github.com/springernature/http4k-sn/blob/main/sn-elements-client/README.md)
* You should override `IdpSettings.IDP_CLIENT_ID` and `IdpSettings.IDP_CLIENT_SECRET` with values provided for your app by the Identity team.
* A `RUN_WITH_FAKES` setting is provided to allow the header to render locally with canned data. 

## What this gets you

You'll get an application using Http4k-SN, using Gradle and JDK21, with basic test dependencies, and some example code. The build pipeline uses GitHub Actions, I strongly suggest reading the overview [here](https://ee.public.springernature.app/rel-eng/github-actions/overview/) 

## How to use

* Click the `Use this template` button above
* Choose a repository name
    * The repository name will be used as project name in the newly created repo/project
* If you want to have a project based on the web app flavour: Select “Include all branches”
* Click "Create repository from template"
* Wait until the GitHub Action to prepare your new project is executed ("Generating your repository... It should only take a few seconds.")
* Wait until all Actions are finished: `https://github.com/springernature/<REPO>/actions`
* If you want to have a project based on the web app flavour:
    * Remove the `main` branch and make the `webapp` branch the `main` branch
        1. Make `webapp` the default branch: follow the [GitHub docs here](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-branches-in-your-repository/changing-the-default-branch#changing-the-default-branch)
        2. Delete the `main` branch from your repo: `https://github.com/springernature/<REPO>/branches`
        3. Rename the webapp branch to main
        4. In case someone has already cloned the repo before that change they need to run this:
        ```
        git branch -d main
        git branch -m webapp main
        git fetch origin
        git branch -u origin/main main
        git remote set-head origin -a
        ```
* In the repository settings (`https://github.com/springernature/<REPO>/settings`)
    * Add your team as admin (Settings > Collaborators and teams, click button "Add team", `https://github.com/springernature/<REPO>/settings/access`)
    * Add the following "Actions secrets" (Settings > Secrets > Actions, `https://github.com/springernature/<REPO>/settings/secrets/actions`):
      ```
      VAULT_ROLE_ID
      VAULT_SECRET_ID
      ```
      You can get the value for these from here: `vault kv get springernature/<TEAM-NAME>/team-ro-app-role`
    * Add the same two secrets as "Dependabot secrets" (Settings > Secrets > Dependabot, `https://github.com/springernature/<REPO>/settings/secrets/dependabot`):
* Clone the repository you've just created
* Modify these files (and/or optionally execute `./otherInitialSetup.py` to do some of this for you)
    * `.halfpipe.io`
        * team name
        * Slack channel
        * Grafana URI/API key
        * un-comment the deploy/dashboard tasks
        * re-generate the GitHub Actions workflow (ie run the `halfpipe` cmd in your terminal from the root directory of your local repo)
    * `etc/cf/manifest-live.yml`
        * CF parameters
        * service bindings (use existing or create logging and prometheus services as needed)
        * JVM parameters...
    * `grafana-dashboard/src/main/kotlin/com/springernature/http4k/template/Main.kt`
        * datasource
        * CF details
* Update this README to reflect your new project

## Prerequisites

* JDK 21 ([Liberica](https://bell-sw.com/pages/package-managers/) is our standard JVM, which matches Cloudfoundry) installed and on the `PATH`
* Setup guide for teammates on macOS/zsh: [`docs/setup-macos-zsh.md`](docs/setup-macos-zsh.md)
* Smart Café learning roadmap: [`docs/smart-cafe-learning-roadmap.md`](docs/smart-cafe-learning-roadmap.md)

### Optional: SDKMAN!

In order to make it easy to install the appropriate JDKs and switch between them, you can install SDKMAN! and the JDK we use:

- [Follow the SDKMAN! installation instructions](https://sdkman.io/install)
- `sdk env install`
- Edit `~/.sdkman/etc/config` and ensure it contains this line:
  - `sdkman_auto_env=true`

Open new terminal. When you cd into a directory with an appropriate `.sdkmanrc` file, sdkman will set the appropriate sdk for you.

## Artifactory

Both Gradle and IntelliJ will need the environment variables `ARTIFACTORY_PASSWORD` and `ARTIFACTORY_USERNAME` with the credentials for [Artifactory](https://springernature.jfrog.io/ui/packages) in order to build this project. This will allow them to download dependencies.

### Windows

To get the credentials and set them as environment variables:

* Make sure that Vault CLI is on the `PATH` and you are logged into Vault in the command line
* Log into VPN
* Execute the script `bin/setup-artifactory-env.bat`, this will permanently set the required system environment values.
  * Note: artifactory credentials are rotated regularly, rerun the script if artifactory authentication is failing

Please restart your IDE afterwards to ensure it is picking up the new environment variables.

## Running it locally

Run `com.springernature.http4k.template.MainKt` and go to http://localhost:8080/
