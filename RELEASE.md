# Releasing idlab-functions-java

Step-by-step instructions for publishing a release. [HANDBOOK.md](HANDBOOK.md) (Release process) explains how the tooling works.

## Before you start

- Everything changed since the previous release is reviewed: the code for correctness, and the documentation and changelog for accuracy and brevity.
- bash (Git Bash on Windows), Maven, Java 21, and `changefrog` (`npm install -g changefrog`), which writes the version section of `CHANGELOG.md`.
- Push access to `origin` (https://gitlab.ilabt.imec.be/KNoWS/fno/lib/idlab-functions-java).
- You are on `development`, up to date with `origin/development`, with a clean working tree.
- The dependencies are releases, not `-SNAPSHOT`s: `bump-version.sh` stops otherwise.
- The tests pass: `mvn verify`.
- `## Unreleased` in `CHANGELOG.md` lists everything since the last release.
- Pick `<version>` with [Semantic Versioning](https://semver.org/), in the format `X.Y.Z`. `pom.xml` holds the next patch as `<version>-SNAPSHOT`: release that patch, or a higher minor or major version when the changelog has new features or breaking changes.

## Release

1. Run `./bump-version.sh <version>` and answer `y` to both questions. The script
   - sets the version in `pom.xml` and the version in `README.md`;
   - turns `## Unreleased` into the version section of `CHANGELOG.md`;
   - commits "Update version to <version>", pushes `development`, and creates and pushes the tag `v<version>`;
   - moves `pom.xml` to the next patch `-SNAPSHOT`, and commits and pushes "Prepare for next development cycle".
2. Move `main` to the release: `git push origin v<version>^{commit}:main`. `main` always points at the latest release; the push succeeds only as a fast-forward.
3. The tag pipeline (https://gitlab.ilabt.imec.be/KNoWS/fno/lib/idlab-functions-java/-/pipelines) builds the release with the `release` Maven profile, signs it and deploys it to Maven Central. The new version then appears at https://repo1.maven.org/maven2/be/ugent/idlab/knows/idlab-functions-java/ (this can take up to an hour).

## After the release

- GitLab mirrors the branches and tags to GitHub (https://github.com/FnOio/idlab-functions-java); check that the tag is there.
- Update the consumers: MappingWeaver-java (`idlab-functions.version`) and rmlmapper-java: update the version they use.

## When something goes wrong

- The script stops at the first failing command. When it stops before pushing, fix the cause, discard its changes (`git reset --hard origin/development`) and run it again. When it stops after pushing `development`, finish the remaining steps by hand: create the tag `v<version>` on the version commit when it is missing, push it (`git push origin v<version>`), then set the next `-SNAPSHOT` (`mvn versions:set -DnewVersion=<next>-SNAPSHOT -DgenerateBackupPoms=false`), commit and push.
- Once the tag is pushed, keep it: fix the cause and retry the failed pipeline job. When the released code itself is broken, release the next patch version.
- When the `Maven Central Deployment` job cannot run, deploy by hand (see below).

## Deploying to Maven Central by hand

These steps do what the `Maven Central Deployment` job does, in bash on Debian or Ubuntu (natively, in a VM or in WSL). The secrets are the job's CI variables (GitLab → Settings → CI/CD → Variables).

### 1. Install the tools (once)

`java -version` must be 21 or newer, and `mvn -version` 3.9.x: Central rejects the bundle that Maven 3.10 builds.

```bash
sudo apt-get update
sudo apt-get install -y gpg ca-certificates openjdk-21-jdk maven git
```

### 2. Clone the tag

```bash
cd ~
git clone --depth 1 --branch v<version> https://gitlab.ilabt.imec.be/KNoWS/fno/lib/idlab-functions-java.git
cd idlab-functions-java
```

### 3. Set the signing key and the secrets

Import the signing key (`GPG_SECRET_KEY`, saved as a file) into a temporary keyring, and set the Central Portal token (`MAVEN_REPO_USER`, `MAVEN_REPO_PASS`) and the key's passphrase, if it has one:

```bash
export GNUPGHOME=$(mktemp -d)
gpg --batch --import path/to/secret.asc
gpg --list-secret-keys
read -p  "Central user: " MAVEN_REPO_USER; export MAVEN_REPO_USER
read -sp "Central password: " MAVEN_REPO_PASS; export MAVEN_REPO_PASS; echo
read -sp "GPG passphrase (empty if none): " MAVEN_GPG_PASSPHRASE; export MAVEN_GPG_PASSPHRASE; echo
```

### 4. Build, sign and deploy

```bash
mvn -s .m2/settings.xml --batch-mode clean deploy -P release -DskipTests=true
```

### 5. Remove the key and the secrets

Delete the saved key file as well.

```bash
rm -rf "$GNUPGHOME"; unset GNUPGHOME MAVEN_REPO_USER MAVEN_REPO_PASS MAVEN_GPG_PASSPHRASE
```

### 6. Check the deployment

The deployment shows at https://central.sonatype.com; the version then appears at https://repo1.maven.org/maven2/be/ugent/idlab/knows/idlab-functions-java/ (this can take up to an hour).
