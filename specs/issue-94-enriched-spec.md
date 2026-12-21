<!-- enriched-spec:start v2 -->
## Enriched Spec

**Complexity:** normal

### Overview
On macOS, opening the installed `Wubiq.app` starts the configurator, the service launcher becomes a second program of the same app (`WubiqService`) registered as the launchd daemon with `launchctl bootstrap` and `bootout`, and the app carries the Wubiq logo. The configurator, opened as the logged-in user, saves through the administrator prompt of macOS. Only `wubiq-installer` changes; the Windows and Linux packages stay as they are: their menu entries already open the configurator and their resources already carry icons.

### Section Map
| ID | Type | Scope | Depends on | Branch | PR title |
|---|---|---|---|---|---|
| INS-DOC-1 | Documentation | `CHANGELOG.md` § Wubiq 2.8.0 › Wubiq-installer; `wubiq-installer/README.md` § Installing, § Configuring, § Uninstalling | none | docs/94-ins-doc-1-macos-configurator-app | docs(installer): macOS app opens the configurator and saves as an administrator (#94 · INS-DOC-1) |
| INS-DOC-2 | Documentation | `wubiq-installer/README.md` § Installing, § Uninstalling | none | docs/94-ins-doc-2-launchctl-bootstrap | docs(installer): README stops and starts the macOS daemon with bootout and bootstrap (#94 · INS-DOC-2) |
| INS-BLD-1 | Build | macOS package: configurator as the main launcher, `WubiqService` as the service launcher, daemon plist renamed, old daemon removed, launchd scripts with `bootstrap` and `bootout`, `Wubiq.icns` | INS-DOC-1, INS-DOC-2 | build/94-ins-bld-1-macos-launchers-icon | build(installer): macOS app opens the configurator and uses the Wubiq logo (#94 · INS-BLD-1) |
| INS-UI-1 | UI | configurator Save through the administrator prompt of macOS, with its texts | INS-DOC-1 | feat/94-ins-ui-1-administrator-save | feat(installer): configurator saves through the macOS administrator prompt (#94 · INS-UI-1) |

A section starts only when every dependency is **merged**. Independent
sections may run in parallel. Status is derived from GitHub, never recorded
here.

<!-- section:INS-DOC-1:start -->
### INS-DOC-1 — Documentation · wubiq-installer
Depends on: none

#### Documentation references
`CHANGELOG.md` § `## Wubiq 2.8.0` › `### Wubiq-installer`; `wubiq-installer/README.md` § Installing, § Configuring, § Uninstalling.

#### Implementation details

##### CHANGELOG.md
1. § `## Wubiq 2.8.0` › `### Wubiq-installer` — in the bullet that starts `- The package registers the client as a service that starts at boot`, replace `` launchd daemon `net.sf.wubiq.client-Wubiq` `` with `` launchd daemon `net.sf.wubiq.client-WubiqService` ``. The rest of the bullet is unchanged.
2. § `## Wubiq 2.8.0` › `### Wubiq-installer` — after the last bullet of that heading (`- The packages are not signed.`), insert verbatim:
   ```
   - On macOS, opening Wubiq from Applications starts the configurator, and the app has the Wubiq logo as its icon. The service is the program `WubiqService` inside the app.
   - On macOS the configurator asks for the name and password of an administrator when it saves; it is not started with `sudo`.
   ```

##### wubiq-installer/README.md
1. § Installing — in the service table, replace the macOS row with:
   ```
   | macOS | launchd daemon `net.sf.wubiq.client-WubiqService` | `sudo launchctl unload /Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist`, `sudo launchctl load /Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist` |
   ```
2. § Installing — after the service table, add a blank line and this paragraph, as the last paragraph of the section:
   ```
   On macOS the app holds both programs: opening **Wubiq** from Applications starts the configurator, and the daemon runs `/Applications/Wubiq.app/Contents/MacOS/WubiqService`.
   ```
3. § Configuring — replace the paragraph `Start the configurator as an administrator, set the server addresses, the unique id and the groups, and save. Saving restarts the client.` with:
   ```
   Start the configurator, set the server addresses, the unique id and the groups, and save. Saving restarts the client. On Windows and Linux the configurator is started as an administrator; on macOS it asks for an administrator when it saves.
   ```
4. § Configuring — in the configurator table, replace the macOS row with:
   ```
   | macOS | **Applications › Wubiq**. Saving asks for the name and password of an administrator. |
   ```
5. § Uninstalling — replace the macOS row with:
   ```
   | macOS | `sudo launchctl unload /Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist`, then delete that file and `/Applications/Wubiq.app` |
   ```

##### Acceptance criteria
- [x] AC-1: the CHANGELOG entry sits under `## Wubiq 2.8.0` › `### Wubiq-installer` and
      carries no issue reference (mechanical — no red test; verified by
      `git diff origin/master...HEAD -- CHANGELOG.md | grep -E '^\+.*\(#[0-9]+\)'` returning nothing)
- [x] AC-2: nothing but this application's documentation modified, apart from this issue's
      spec file (its AC ticks) (mechanical — no red test; verified by
      `git diff --name-only origin/master...HEAD | grep -vE '^CHANGELOG\.md$|^wubiq-installer/.*\.md$|^specs/issue-94-enriched-spec\.md$'`
      returning nothing)
- [x] AC-3: `CHANGELOG.md` names the daemon `net.sf.wubiq.client-WubiqService` and carries the two new bullets (mechanical — no red test; verified by `grep -c 'client-Wubiq[^S]' CHANGELOG.md` printing `0`, and `grep -c -E '^- On macOS(, opening Wubiq from Applications starts the configurator| the configurator asks for the name and password of an administrator)' CHANGELOG.md` printing `2`)
- [x] AC-4: `wubiq-installer/README.md § Installing` and `§ Uninstalling` name the daemon `net.sf.wubiq.client-WubiqService` (mechanical — no red test; verified by `grep -c 'client-Wubiq[^S]' wubiq-installer/README.md` printing `0`, and `grep -c 'net.sf.wubiq.client-WubiqService.plist' wubiq-installer/README.md` printing `2`)
- [x] AC-5: `wubiq-installer/README.md § Configuring` states that the macOS configurator opens from Applications and asks for an administrator when it saves (mechanical — no red test; verified by `grep -c -E 'Applications › Wubiq|on macOS it asks for an administrator when it saves' wubiq-installer/README.md` printing `2`, and `grep -c 'sudo /Applications/Wubiq.app' wubiq-installer/README.md` printing `0`)

##### Green checks
1. `.claude/scripts/gate.sh` clean (code-issue); `.claude/scripts/suite.sh` — full suite green
   (review-issue runs the suite)
<!-- section:INS-DOC-1:end -->
<!-- section:INS-DOC-2:start -->
### INS-DOC-2 — Documentation · wubiq-installer
Depends on: none

#### Documentation references
`wubiq-installer/README.md` § Installing (the service table), § Uninstalling.

#### Implementation details
This section edits no `CHANGELOG.md` line: the entry for this issue is the bullets of INS-DOC-1.

##### wubiq-installer/README.md
1. § Installing — in the service table, replace the macOS row with:
   ```
   | macOS | launchd daemon `net.sf.wubiq.client-WubiqService` | `sudo launchctl bootout system/net.sf.wubiq.client-WubiqService`, `sudo launchctl bootstrap system /Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist` |
   ```
2. § Uninstalling — replace the macOS row with:
   ```
   | macOS | `sudo launchctl bootout system/net.sf.wubiq.client-WubiqService`, then delete `/Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist` and `/Applications/Wubiq.app` |
   ```
   The row names the plist path: the `bootout` command no longer carries it.

##### Acceptance criteria
- [ ] AC-1: the CHANGELOG entry sits under `## Wubiq 2.8.0` › `### Wubiq-installer` and
      carries no issue reference (mechanical — no red test; verified by
      `git diff origin/master...HEAD -- CHANGELOG.md | grep -E '^\+.*\(#[0-9]+\)'` returning nothing)
- [ ] AC-2: nothing but this application's documentation modified, apart from this issue's
      spec file (its AC ticks) (mechanical — no red test; verified by
      `git diff --name-only origin/master...HEAD | grep -vE '^CHANGELOG\.md$|^wubiq-installer/.*\.md$|^specs/issue-94-enriched-spec\.md$'`
      returning nothing)
- [ ] AC-3: `wubiq-installer/README.md § Installing` stops the daemon with `launchctl bootout` and starts it with `launchctl bootstrap`, and no line of the file uses `launchctl load`, nor `launchctl unload` (mechanical — no red test; verified by `grep -c 'sudo launchctl bootstrap system /Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist' wubiq-installer/README.md` printing `1`, and `grep -c -E 'launchctl (load|unload)' wubiq-installer/README.md` printing `0`)
- [ ] AC-4: `wubiq-installer/README.md § Uninstalling` boots the daemon out with `launchctl bootout` and names the plist it deletes (mechanical — no red test; verified by `grep -c 'sudo launchctl bootout system/net.sf.wubiq.client-WubiqService' wubiq-installer/README.md` printing `2`, and `grep -c 'then delete ./Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist. and ./Applications/Wubiq.app.' wubiq-installer/README.md` printing `1`)

##### Green checks
1. `.claude/scripts/gate.sh` clean (code-issue); `.claude/scripts/suite.sh` — full suite green
   (review-issue runs the suite)
<!-- section:INS-DOC-2:end -->
<!-- section:INS-BLD-1:start -->
### INS-BLD-1 — Build · wubiq-installer · macOS package: configurator as the app, `WubiqService` as the daemon, Wubiq icon
Depends on: INS-DOC-1, INS-DOC-2

#### Documentation references
`wubiq-installer/README.md` § Building (`ant package`), § Installing (the launchd daemon `net.sf.wubiq.client-WubiqService`, stopped with `launchctl bootout` and started with `launchctl bootstrap`), § Configuring (**Applications › Wubiq** opens the configurator), § Uninstalling (`launchctl bootout`).

#### Implementation details
Language level: Java 25 (`wubiq-installer/build.xml` target `compile`, `javac release="25"`). This section changes no class. `INS` has no suite: every AC is mechanical, with one manual check.

Facts of `jpackage` 25 on macOS this section relies on, each observed on a package built with these options:

| Fact | Consequence |
|---|---|
| The main launcher is the executable `Contents/MacOS/<name>` that Finder starts | `--main-class net.sf.wubiq.clients.WubiqConfigurator`, with no `--arguments` |
| An additional launcher whose properties file has `launcher-as-service=true` is registered as the daemon `<package identifier>-<launcher name>` | launcher `WubiqService` gives `/Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist` |
| The daemon plist is read from the resource directory under the name `<package identifier>-<launcher name>.plist` | the tracked plist is renamed |
| `java-options` of a launcher properties file is split at spaces | the four options go on one line |
| `<name>.icns` in the resource directory is the app icon | `Wubiq.icns` |
| `postinstall` in the resource directory replaces the app package's postinstall script; `INSTALL_LOCATION` and `APP_LOCATION` are substituted in it | the old daemon is removed there |
| The macOS installer deletes no file of an earlier version | a package that registered `net.sf.wubiq.client-Wubiq` leaves `/Library/LaunchDaemons/net.sf.wubiq.client-Wubiq.plist`, which would start the configurator as root at every boot |
| `services-preinstall` and `services-postinstall` in the resource directory replace the `preinstall` and `postinstall` scripts of `Wubiq-services.pkg`; `uninstaller` replaces the uninstall script, which `Wubiq-support.pkg` installs as `/Library/Application Support/Wubiq/uninstall.command`. `--verbose` prints `Using custom package resource [PKG preinstall script for services package] (loaded from services-preinstall).`, `… [PKG postinstall script for services package] (loaded from services-postinstall).` and `… [PKG uninstaller script] (loaded from uninstaller).` | the three files of steps 5 to 7 |
| The three scripts `jpackage` writes by itself for a service use `launchctl load`, `unload`, `start` and `stop` | the three files replace them, with `launchctl bootstrap` and `bootout` only |
| The services package of every version is `net.sf.wubiq.client.services` (`--mac-package-identifier net.sf.wubiq.client`); `pkgutil --files net.sf.wubiq.client.services` lists the daemon plists the installed version registered | `services-preinstall` boots out each of them, `net.sf.wubiq.client-Wubiq` included |
| The daemon plist has `RunAtLoad` set to true | `bootstrap` starts the service; no `start` command follows it |
| A packaged script keeps its text as written; the scripts are packaged executable | the three files carry no `jpackage` substitution token |

New names, with the search that found none: `WubiqService-pkg.properties`, `net.sf.wubiq.client-WubiqService`, `Wubiq.icns`, `package/resources/macos/postinstall`, `services-preinstall`, `services-postinstall`, `uninstaller` — `grep -rnE 'WubiqService|Wubiq\.icns|resources/macos/postinstall'` over the repository, outside `specs/`, returns only the WiX custom action ids `WubiqServiceInstall` and `WubiqServiceRemove` of `wubiq-installer/package/resources/windows/main.wxs`, which this section does not touch; `git grep -nE 'services-preinstall|services-postinstall|uninstaller|bootout|bootstrap' -- ':!specs/'` on `origin/master` returns nothing.

##### Acceptance criteria
The package of AC-1 to AC-4 and AC-7 to AC-9 is built on macOS with
`rm -f wubiq-installer/dist/*.pkg && JAVA_HOME=$(/usr/libexec/java_home -v 25) ant -f wubiq-installer/build.xml package`
and expanded with
`rm -rf /tmp/wubiq-94-pkg && pkgutil --expand-full wubiq-installer/dist/wubiq-client-*-macos-*.pkg /tmp/wubiq-94-pkg`.
`wubiq-installer/dist` and `wubiq-installer/build` are ignored by git and are never committed.

- [ ] AC-1: the app's main program is the configurator and `WubiqService` is the service launcher started with `start` (mechanical — no red test; verified by `grep -h '^app.mainclass=' /tmp/wubiq-94-pkg/Wubiq-app.pkg/Payload/Wubiq.app/Contents/app/Wubiq.cfg /tmp/wubiq-94-pkg/Wubiq-app.pkg/Payload/Wubiq.app/Contents/app/WubiqService.cfg` printing `app.mainclass=net.sf.wubiq.clients.WubiqConfigurator` then `app.mainclass=net.sf.wubiq.clients.WubiqLauncher`; `grep -c '^arguments=start$' /tmp/wubiq-94-pkg/Wubiq-app.pkg/Payload/Wubiq.app/Contents/app/WubiqService.cfg` printing `1`; `grep -c '^arguments=' /tmp/wubiq-94-pkg/Wubiq-app.pkg/Payload/Wubiq.app/Contents/app/Wubiq.cfg` printing `0`; `grep -c -E '^java-options=(-Dwubiq\.package\.type=pkg|--add-opens=.*)$' /tmp/wubiq-94-pkg/Wubiq-app.pkg/Payload/Wubiq.app/Contents/app/WubiqService.cfg` printing `4`)
- [ ] AC-2: the package registers one daemon, `net.sf.wubiq.client-WubiqService`, that runs `WubiqService` with the options of the tracked plist (mechanical — no red test; verified by `ls /tmp/wubiq-94-pkg/Wubiq-services.pkg/Payload/Library/LaunchDaemons` printing only `net.sf.wubiq.client-WubiqService.plist`, and `grep -c -E '/Applications/Wubiq.app/Contents/MacOS/WubiqService|AbandonProcessGroup|<string>net.sf.wubiq.client-WubiqService</string>' /tmp/wubiq-94-pkg/Wubiq-services.pkg/Payload/Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist` printing `3`)
- [ ] AC-3: the app icon is the Wubiq logo (mechanical — no red test; verified by `file wubiq-installer/package/resources/macos/Wubiq.icns` printing `Mac OS X icon`, and `cmp wubiq-installer/package/resources/macos/Wubiq.icns /tmp/wubiq-94-pkg/Wubiq-app.pkg/Payload/Wubiq.app/Contents/Resources/Wubiq.icns` printing nothing)
- [ ] AC-4: Given a Mac where an earlier package registered the daemon `net.sf.wubiq.client-Wubiq`, when this package is installed over it, then that daemon is booted out with `launchctl bootout` and its plist deleted (degraded path; mechanical — no red test; verified by `grep -c 'net.sf.wubiq.client-Wubiq.plist' /tmp/wubiq-94-pkg/Wubiq-app.pkg/Scripts/postinstall` printing `2`, `grep -c '^    /bin/launchctl bootout "system/net.sf.wubiq.client-Wubiq"$' /tmp/wubiq-94-pkg/Wubiq-app.pkg/Scripts/postinstall` printing `1`, `grep -c -E 'launchctl (load|unload|start|stop)' /tmp/wubiq-94-pkg/Wubiq-app.pkg/Scripts/postinstall` printing `0`, and `grep -c -E 'INSTALL_LOCATION|APP_LOCATION' /tmp/wubiq-94-pkg/Wubiq-app.pkg/Scripts/postinstall` printing `0`)
- [ ] AC-5: the Windows and Linux packages are built as before (mechanical — no red test; verified by `git diff --name-only origin/master...HEAD -- wubiq-installer/package/resources/windows wubiq-installer/package/resources/linux wubiq-installer/package/windows` printing nothing, and by this command printing nothing for each `P` of `/<macrodef name="jpackage">/,/<\/macrodef>/`, `/<target name="package-windows"/,/<\/target>/`, `/<target name="package-linux"/,/<\/target>/`: `git show origin/master:wubiq-installer/build.xml | sed -n "${P}p" | diff - <(sed -n "${P}p" wubiq-installer/build.xml)`)
- [ ] AC-6: Given the package installed on a Mac, when the user opens **Wubiq** from Applications, then the configurator window opens and the Dock shows the Wubiq logo; `sudo launchctl list | grep net.sf.wubiq.client` prints one line, ending `net.sf.wubiq.client-WubiqService`; `ls /Library/LaunchDaemons | grep net.sf.wubiq` prints only `net.sf.wubiq.client-WubiqService.plist` (manual — no red test; verified on a Mac by opening the PKG built for AC-1 over an installation of the package built from `origin/master`, then running the two commands)
- [ ] AC-7: the services package boots out the daemons of the installed version before it installs, and bootstraps `net.sf.wubiq.client-WubiqService` after; both scripts use none of `load`, `unload`, `start`, `stop` (mechanical — no red test; verified by `grep -c '^    /bin/launchctl bootout "system/${daemonPlistFileName%.plist}"$' /tmp/wubiq-94-pkg/Wubiq-services.pkg/Scripts/preinstall` printing `1`, `grep -c '^/bin/launchctl bootstrap system "/Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist"$' /tmp/wubiq-94-pkg/Wubiq-services.pkg/Scripts/postinstall` printing `1`, and `cat /tmp/wubiq-94-pkg/Wubiq-services.pkg/Scripts/preinstall /tmp/wubiq-94-pkg/Wubiq-services.pkg/Scripts/postinstall | grep -c -E 'launchctl (load|unload|start|stop)'` printing `0`)
- [ ] AC-8: Given a first install, where no earlier services package is recorded, when the services preinstall runs, then it boots out nothing and ends with status 0; and when `bootstrap` fails, the services postinstall ends with the status of `bootstrap`, so the installer reports the failure (degraded path; mechanical — no red test; verified by `tail -n 1 /tmp/wubiq-94-pkg/Wubiq-services.pkg/Scripts/preinstall` printing `exit 0`, and `tail -n 1 /tmp/wubiq-94-pkg/Wubiq-services.pkg/Scripts/postinstall` printing the `/bin/launchctl bootstrap system …` line of AC-7)
- [ ] AC-9: the uninstall script boots out `net.sf.wubiq.client-WubiqService` and deletes its plist, the app and `/Library/Application Support/Wubiq`, and uses none of `load`, `unload`, `start`, `stop` (mechanical — no red test; verified by `grep -c '^sudo /bin/launchctl bootout "system/net.sf.wubiq.client-WubiqService"$' /tmp/wubiq-94-pkg/Wubiq-support.pkg/Payload/Wubiq/uninstall.command` printing `1`, `grep -c '^sudo rm -' /tmp/wubiq-94-pkg/Wubiq-support.pkg/Payload/Wubiq/uninstall.command` printing `3`, and `grep -c -E 'launchctl (load|unload|start|stop)' /tmp/wubiq-94-pkg/Wubiq-support.pkg/Payload/Wubiq/uninstall.command` printing `0`)
- [ ] AC-10: Given the package of AC-6 installed on a Mac, when `sudo "/Library/Application Support/Wubiq/uninstall.command"` runs, then `sudo launchctl list | grep net.sf.wubiq` prints nothing, and `/Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist`, `/Applications/Wubiq.app` and `/Library/Application Support/Wubiq` no longer exist (manual — no red test; verified on the Mac of AC-6, after AC-6, by running the uninstall script, then `sudo launchctl list | grep net.sf.wubiq` and `ls -d /Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist /Applications/Wubiq.app "/Library/Application Support/Wubiq"`, which reports each path missing)

##### Code changes
1. Rename `wubiq-installer/package/resources/macos/net.sf.wubiq.client-Wubiq.plist` to `wubiq-installer/package/resources/macos/net.sf.wubiq.client-WubiqService.plist` with `git mv`. Its content is unchanged.
2. New file `wubiq-installer/package/resources/macos/postinstall`, with this content and a final newline:
   ```
   #!/usr/bin/env sh

   chown root:wheel "INSTALL_LOCATION"
   chmod a+rX "INSTALL_LOCATION"
   chmod +r "APP_LOCATION/"*.jar

   if [ -f "/Library/LaunchDaemons/net.sf.wubiq.client-Wubiq.plist" ]
   then
       /bin/launchctl bootout "system/net.sf.wubiq.client-Wubiq"
       rm -f "/Library/LaunchDaemons/net.sf.wubiq.client-Wubiq.plist"
   fi

   exit 0
   ```
   The first five lines are the `postinstall` script `jpackage` writes by itself; `INSTALL_LOCATION` and `APP_LOCATION` stay as written. The `bootout` line fails harmlessly when `services-preinstall` (step 5) has already booted the daemon out; `exit 0` ends the script with status 0 either way. Git mode `100755`.
3. New file `wubiq-installer/package/resources/macos/Wubiq.icns`, a tracked binary. Build it on macOS, from the repository root, with these commands, then delete `/tmp/Wubiq.iconset`:
   ```
   rm -rf /tmp/Wubiq.iconset && mkdir /tmp/Wubiq.iconset
   for s in 16 32 128 256; do
     sips -z $s $s wubiq-assets/main/wubiq-logo-512.png --out /tmp/Wubiq.iconset/icon_${s}x${s}.png
     sips -z $((s*2)) $((s*2)) wubiq-assets/main/wubiq-logo-512.png --out /tmp/Wubiq.iconset/icon_${s}x${s}@2x.png
   done
   cp wubiq-assets/main/wubiq-logo-512.png /tmp/Wubiq.iconset/icon_512x512.png
   iconutil -c icns /tmp/Wubiq.iconset -o wubiq-installer/package/resources/macos/Wubiq.icns
   ```
   `wubiq-assets/main/wubiq-logo-512.png` is a 512 x 512 RGBA PNG; it is read, never edited.
4. `wubiq-installer/build.xml` target `package-macos` — replace the whole target with:
   ```xml
   	<target name="package-macos" depends="stage" if="package.macos">
   		<echo file="${package.build}/WubiqService-pkg.properties">main-class=net.sf.wubiq.clients.WubiqLauncher
   arguments=start
   java-options=-Dwubiq.package.type=pkg --add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.desktop/javax.print=ALL-UNNAMED --add-opens=java.desktop/sun.print=ALL-UNNAMED
   launcher-as-service=true
   </echo>
   		<exec executable="${jdk.bin}/jpackage" failonerror="true">
   			<arg value="--type" />
   			<arg value="pkg" />
   			<arg value="--name" />
   			<arg value="Wubiq" />
   			<arg value="--app-version" />
   			<arg value="${app.version}" />
   			<arg value="--vendor" />
   			<arg value="Wubiq" />
   			<arg value="--description" />
   			<arg value="Wubiq print client" />
   			<arg value="--input" />
   			<arg value="${package.build}/input" />
   			<arg value="--main-jar" />
   			<arg value="wubiq-installer.jar" />
   			<arg value="--main-class" />
   			<arg value="net.sf.wubiq.clients.WubiqConfigurator" />
   			<arg value="--runtime-image" />
   			<arg value="${package.build}/runtime" />
   			<arg value="--java-options" />
   			<arg value="-Dwubiq.package.type=pkg" />
   			<arg value="--add-launcher" />
   			<arg value="WubiqService=${package.build}/WubiqService-pkg.properties" />
   			<arg value="--resource-dir" />
   			<arg value="${package.dir}/resources/macos" />
   			<arg value="--mac-package-identifier" />
   			<arg value="net.sf.wubiq.client" />
   			<arg value="--dest" />
   			<arg value="${package.build}/out-pkg" />
   			<arg value="--verbose" />
   		</exec>
   		<java classname="net.sf.wubiq.utils.ClientPackages" outputproperty="package.file.pkg" failonerror="true" fork="true">
   			<classpath><fileset dir="${package.build}/input" includes="*.jar" /></classpath>
   			<arg value="pkg" />
   		</java>
   		<move todir="${dist}">
   			<fileset dir="${package.build}/out-pkg" includes="*.pkg" />
   			<mergemapper to="${package.file.pkg}" />
   		</move>
   	</target>
   ```
   The lines `arguments=start`, `java-options=…`, `launcher-as-service=true` and `</echo>` start at column 1, as the lines of the `<echo>` in the `jpackage` macrodef do. The target no longer calls the `jpackage` macrodef. The macrodef and the targets `package-windows`, `package-linux` and `package` are unchanged.
5. New file `wubiq-installer/package/resources/macos/services-preinstall`, git mode `100755`, with this content and a final newline:
   ```
   #!/usr/bin/env sh

   for daemonPlistFilePath in `/usr/sbin/pkgutil --files net.sf.wubiq.client.services | /usr/bin/grep '\.plist$' | /usr/bin/awk '{print "/"$0}'`
   do
       daemonPlistFileName="${daemonPlistFilePath#/Library/LaunchDaemons/}"
       /bin/launchctl bootout "system/${daemonPlistFileName%.plist}"
   done

   exit 0
   ```
6. New file `wubiq-installer/package/resources/macos/services-postinstall`, git mode `100755`, with this content and a final newline:
   ```
   #!/usr/bin/env sh

   /bin/launchctl bootstrap system "/Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist"
   ```
   The script ends with the `bootstrap` line: its status is the script's status.
7. New file `wubiq-installer/package/resources/macos/uninstaller`, git mode `100755`, with this content and a final newline:
   ```
   #!/usr/bin/env sh

   sudo /bin/launchctl bootout "system/net.sf.wubiq.client-WubiqService"
   sudo rm -f "/Library/LaunchDaemons/net.sf.wubiq.client-WubiqService.plist"

   sudo rm -rf "/Applications/Wubiq.app"
   sudo rm -rf "/Library/Application Support/Wubiq"
   ```

##### Green tests
1. `.claude/scripts/suite.sh` — full suite green (review-issue runs this)
2. `.claude/scripts/gate.sh` clean
<!-- section:INS-BLD-1:end -->
<!-- section:INS-UI-1:start -->
### INS-UI-1 — UI · wubiq-installer · configurator Save through the administrator prompt of macOS
Depends on: INS-DOC-1

#### Documentation references
`wubiq-installer/README.md` § Configuring (only an administrator can write the configuration directory; on macOS the configurator asks for an administrator when it saves; saving restarts the client).

#### Implementation details
Language level: Java 25 (`wubiq-installer/build.xml` target `compile`, `javac release="25"`). `INS` has no suite: every AC is mechanical, with manual checks.

Existing behaviour this section builds on:

| Symbol | Fact |
|---|---|
| `wubiq-installer/src/net/sf/wubiq/utils/InstallerProperties.java` `InstallerProperties#getPropertiesFile()` | on a packaged client, the file is in `InstallerUtils#configDirectory()`: on macOS `/Library/Application Support/Wubiq` |
| `wubiq-installer/src/net/sf/wubiq/utils/InstallerUtils.java` `InstallerUtils#isPackaged()` | true when the system property `wubiq.package.type` is set |
| `wubiq-installer/src/net/sf/wubiq/clients/WubiqLauncher.java` `WubiqLauncher#restart(String[])` | asks the running service to restart its client through a local socket; it needs no administrator |
| `wubiq-installer/src/net/sf/wubiq/utils/InstallerBundle.java` `InstallerBundle#getMessage(String, Object...)` | reads `installer_messages_<locale>.properties` |
| `wubiq-installer/src/net/sf/wubiq/clients/WubiqConfigurator.java` `WubiqConfigurator#save(boolean)` | called only by the `btnSave` and `btnSaveAndExit` listeners, which ignore its result |

New names, with the search that found none: class `net.sf.wubiq.utils.AdministratorInstall`, keys `info.administrator_prompt` and `error.administrator_refused` — `grep -rnE 'AdministratorInstall|administrator_prompt|administrator_refused|osascript'` over the repository, outside `specs/`, returns nothing.

Decision recorded: on macOS a configuration directory the user cannot write no longer ends Save with `error.cannot_write_configuration`; Save asks for an administrator instead. The directory stays writable by root only. Windows and Linux keep `error.cannot_write_configuration`; both texts of that key are unchanged.

##### Acceptance criteria
- [x] AC-1: both locale files have the two new keys (mechanical — no red test; verified by `grep -c -E '^(info\.administrator_prompt|error\.administrator_refused)=' wubiq-installer/src/net/sf/wubiq/i18n/installer_messages_en.properties` printing `2`, and the same for `installer_messages_es.properties`)
- [x] AC-2: the administrator path is taken only on a packaged macOS client whose configuration directory the user cannot write; every other Save writes the file directly, as before (mechanical — no red test; verified by `grep -c -E 'startsWith\("Mac"\)|InstallerUtils.INSTANCE.isPackaged\(\)|Files.isWritable\(target.getParentFile\(\).toPath\(\)\)' wubiq-installer/src/net/sf/wubiq/utils/AdministratorInstall.java` printing `3`, `grep -c 'AdministratorInstall.INSTANCE.isNeeded(propertiesFile)' wubiq-installer/src/net/sf/wubiq/clients/WubiqConfigurator.java` printing `1`, and `.claude/scripts/gate.sh` ending `EXIT: 0`)
- [x] AC-3: the paths and the prompt reach `osascript` as arguments and are quoted by AppleScript, never concatenated into the script in Java (mechanical — no red test; verified by `grep -c 'quoted form of (item' wubiq-installer/src/net/sf/wubiq/utils/AdministratorInstall.java` printing `3`, and `grep -c 'with prompt (item 4 of argv) with administrator privileges' wubiq-installer/src/net/sf/wubiq/utils/AdministratorInstall.java` printing `1`)
- [x] AC-4: Given the installed app opened from Applications by a user who is not root, when the user changes a server address and chooses **Save**, then macOS shows its administrator dialog with the text `Wubiq needs an administrator to save the configuration.` (Spanish: `Wubiq necesita un administrador para guardar la configuración.`); after a valid name and password, `/Library/Application Support/Wubiq/wubiq-installer.properties` holds the new address, `ls -l` shows it as `-rw-r--r--` owned by `root`, `ls -ld "/Library/Application Support/Wubiq"` shows no write permission for group and others, the message of `info.wubiq.updated_successfully` (first save: `info.wubiq.created_successfully`) is shown and the client restarts (manual — no red test; verified on a Mac with the package of INS-BLD-1 installed; without INS-BLD-1, by starting `/Applications/Wubiq.app/Contents/MacOS/WubiqConfigurator` from a terminal without `sudo`)
- [x] AC-5: Given the same dialog, when the user chooses **Cancel**, then the configurator shows `The configuration was not saved: the administrator request was cancelled or refused.` (Spanish: `No se guardó la configuración: la solicitud de administrador fue cancelada o rechazada.`), the configuration file is unchanged, the client is not restarted, the changed mark stays set and the window stays open, also after **Save and exit** (error path; manual — no red test; verified on the Mac of AC-4; mechanical part: `grep -c 'error.administrator_refused' wubiq-installer/src/net/sf/wubiq/clients/WubiqConfigurator.java` printing `1`)
- [x] AC-6: the temporary file is deleted after every administrator save, accepted and refused (mechanical — no red test; verified by `grep -c 'temporaryFile.delete();' wubiq-installer/src/net/sf/wubiq/clients/WubiqConfigurator.java` printing `1`, inside a `finally` block)

##### Code changes
1. `wubiq-installer/src/net/sf/wubiq/i18n/installer_messages_en.properties` — after the line that starts `error.cannot_write_configuration=`, add:
   ```
   error.administrator_refused=The configuration was not saved: the administrator request was cancelled or refused.
   ```
   and after the line that starts `info.wubiq.created_successfully=`, add:
   ```
   info.administrator_prompt=Wubiq needs an administrator to save the configuration.
   ```
2. `wubiq-installer/src/net/sf/wubiq/i18n/installer_messages_es.properties` — at the same two places, add:
   ```
   error.administrator_refused=No se guardó la configuración: la solicitud de administrador fue cancelada o rechazada.
   ```
   ```
   info.administrator_prompt=Wubiq necesita un administrador para guardar la configuración.
   ```
   (unicode escapes typed as shown, as the file's other lines have them).
3. New file `wubiq-installer/src/net/sf/wubiq/utils/AdministratorInstall.java`, with this content:
   ```java
   /**
    *
    */
   package net.sf.wubiq.utils;

   import java.io.File;
   import java.io.IOException;
   import java.nio.charset.StandardCharsets;
   import java.nio.file.Files;

   import org.apache.commons.logging.Log;
   import org.apache.commons.logging.LogFactory;

   /**
    * Installs a file into a directory only an administrator can write, through the administrator prompt of macOS.
    * @author Federico Alcantara
    *
    */
   public enum AdministratorInstall {
   	INSTANCE;

   	private static final Log LOG = LogFactory.getLog(AdministratorInstall.class);
   	private static final String SCRIPT = "do shell script \"/bin/mkdir -p \" & quoted form of (item 1 of argv)"
   			+ " & \" && /usr/bin/install -m 644 -o root -g wheel \" & quoted form of (item 2 of argv)"
   			+ " & \" \" & quoted form of (item 3 of argv)"
   			+ " with prompt (item 4 of argv) with administrator privileges";

   	/**
   	 * Tells whether the target file can only be written through the administrator prompt.
   	 * @param target File to write.
   	 * @return True on a packaged macOS client whose target directory this user cannot write.
   	 */
   	public boolean isNeeded(File target) {
   		return System.getProperty("os.name").startsWith("Mac")
   				&& InstallerUtils.INSTANCE.isPackaged()
   				&& !Files.isWritable(target.getParentFile().toPath());
   	}

   	/**
   	 * Copies the source file to the target as root, after macOS asks for an administrator.
   	 * @param source File to copy.
   	 * @param target File to create or replace; its directory is created when it does not exist.
   	 * @param prompt Text the administrator prompt shows.
   	 * @return True when the file was installed; false when the request was cancelled or refused.
   	 * @throws IOException When osascript cannot be started or read.
   	 * @throws InterruptedException When the wait is interrupted.
   	 */
   	public boolean install(File source, File target, String prompt) throws IOException, InterruptedException {
   		ProcessBuilder processBuilder = new ProcessBuilder("/usr/bin/osascript",
   				"-e", "on run argv", "-e", SCRIPT, "-e", "end run",
   				target.getParentFile().getAbsolutePath(), source.getAbsolutePath(), target.getAbsolutePath(), prompt);
   		processBuilder.redirectErrorStream(true);
   		Process process = processBuilder.start();
   		String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
   		int exitCode = process.waitFor();
   		if (exitCode != 0) {
   			LOG.error("The administrator install ended with " + exitCode + ": " + output.trim());
   		}
   		return exitCode == 0;
   	}
   }
   ```
4. `wubiq-installer/src/net/sf/wubiq/clients/WubiqConfigurator.java` `WubiqConfigurator#save(boolean)` — replace these four lines, which follow the `if (propertiesFile == null) { … }` block:
   ```java
   				OutputStream outputStream = new FileOutputStream(propertiesFile);
   				properties.store(outputStream, new Date().toString());
   				outputStream.flush();
   				outputStream.close();
   ```
   with:
   ```java
   				if (AdministratorInstall.INSTANCE.isNeeded(propertiesFile)) {
   					File temporaryFile = File.createTempFile("wubiq-installer", ".properties");
   					try {
   						try (OutputStream outputStream = new FileOutputStream(temporaryFile)) {
   							properties.store(outputStream, new Date().toString());
   						}
   						if (!AdministratorInstall.INSTANCE.install(temporaryFile, propertiesFile, InstallerBundle.getMessage("info.administrator_prompt"))) {
   							handleException(new IOException(InstallerBundle.getMessage("error.administrator_refused")));
   							return false;
   						}
   					} finally {
   						temporaryFile.delete();
   					}
   				} else {
   					OutputStream outputStream = new FileOutputStream(propertiesFile);
   					properties.store(outputStream, new Date().toString());
   					outputStream.flush();
   					outputStream.close();
   				}
   ```
   Every other statement of the method is unchanged: the message choice before these lines, and after them the message dialog, `setChangedState(false)`, `resetProperties()`, `WubiqLauncher.restart(new String[]{serviceName})`, the exit and the three `catch` blocks.
5. Same file — add the import `net.sf.wubiq.utils.AdministratorInstall;` before the line `import net.sf.wubiq.utils.ClientPackages;`.

##### Green tests
1. `.claude/scripts/suite.sh` — full suite green (review-issue runs this)
2. `.claude/scripts/gate.sh` clean
<!-- section:INS-UI-1:end -->

---

### Out of Scope
- The Windows and Linux packages: their launchers, menu entries, icons and service registration.
- Signing and notarizing the packages.
- The texts of `error.cannot_write_configuration`.
- An administrator prompt on Windows and Linux.
<!-- enriched-spec:end -->
