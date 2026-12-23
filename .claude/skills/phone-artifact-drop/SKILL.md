---
name: phone-artifact-drop
description: Hand a built APK (or any local file) to the person when they are away from the laptop — triggers on "I'm working from my phone", "send me the build so I can test", "give me a link I can open on the device", "can you serve the apk", "I'm not on the same network". Builds a pristine artifact at an exact commit, identifies it (package, version, signer, sha256), serves it over Tailscale through a short-lived local HTTP server with a landing page and install notes, proves the delivered binary contains the change on a device, and tears the route down.
---

# Phone artifact drop

The person is on a phone, not at the machine holding the build. Deliverable: **one URL** they can
open on the phone, serving an APK they can install in one tap, plus screenshots of what it shows.
Two failure modes are worse than slow: handing over an artifact that isn't the commit you think it
is, and handing over a link that silently cannot be reached.

Keep everything in one throw-away directory: `DROP=$(mktemp -d)`. Never in the repository.

## 1. Pin the artifact to a commit, not to a build directory

Never serve `app/build/outputs/**.apk` from a working tree another agent may be editing. Build from an
exact commit in a throw-away worktree:

```bash
git -C <repo> worktree add --detach "$DROP/src" <short-sha>
cp <repo>/local.properties "$DROP/src/"               # gitignored: it carries the SDK path
cd "$DROP/src" && ./gradlew :app:assembleDebug -q
```

Verify what you built before believing it:

```bash
git -C "$DROP/src" rev-parse --short HEAD             # the commit
git -C "$DROP/src" status --porcelain | wc -l         # must be 0: a clean checkout
```

Name the file **with that sha**: `app-debug-<sha>.apk`. The wrong build must be un-grabbable, not just
unlikely. Delete superseded files from the drop dir rather than leaving two.

## 2. Identify the APK before you offer it

```bash
BT=$(ls -d "$ANDROID_HOME"/build-tools/* | tail -1)
"$BT/aapt2" dump badging <apk> | grep -E "^package|application-label|launchable-activity"
"$BT/apksigner" verify --print-certs <apk> | grep "SHA-256 digest"
shasum -a 256 <apk>
```

Cross-check the signer against the debug fingerprint of the project's dev key. If it matches, the
install updates the existing debug build in place; if it doesn't, say "uninstall the old entry first"
**on the page**, not only in chat. State on the page: package id, launcher label, size, HEAD sha,
what changed since the build they already have.

## 3. Serve it over the tailnet, not the LAN

A `python3 -m http.server` on the LAN IP fails when the phone is elsewhere: different network, and the
macOS application firewall (`socketfilterfw --getglobalstate`) blocks inbound to an unsigned
interpreter. Let **tailscaled** be the listener:

```bash
tailscale ip -4 && tailscale status                   # your node + is THEIR node online?
cp <apk> "$DROP/"
cd "$DROP" && nohup python3 -m http.server 8123 --bind 127.0.0.1 >"$DROP/server.log" 2>&1 &
tailscale serve --bg http://127.0.0.1:8123
tailscale serve status                                # → https://<machine>.<tailnet>.ts.net
timeout 25 curl -s -o /dev/null -w '%{http_code}\n' https://<machine>.<tailnet>.ts.net/
```

- **Discover** the host and tailnet names every time; never hardcode them from a previous session.
- If `tailscale status` shows their device `offline`, say so: the URL cannot resolve for them until
  they turn Tailscale on, and an unexplained timeout looks like your bug.
- A local 200 rules out the server and the proxy config; it does not prove reachability from the phone.
- `http.server` ignores `Range`: downloads complete in one shot; do not promise resumable downloads.
- Nothing is exposed to the LAN or the internet: the tailnet ACL decides who can connect.

## 4. The landing page does the talking

Build the page from the project template, not from scratch: copy `design/drop-template.html` to
`index.html` in the drop dir and replace every `{{PLACEHOLDER}}`:

- `{{BUILD_TYPE}}` is `debug` or `release`, in lower case: it picks the teal or the orange tie.
- `{{PACKAGE}}`, `{{APP_LABEL}}`, `{{SHA}}`, `{{SHA256}}`, `{{SIZE}}`, `{{APK_FILE}}` and `{{APK_LABEL}}` come from
  section 2 and the APK file name from section 1.
- `{{CLEAN_NOTE}}` is `, clean checkout` when `git status` was empty, otherwise a warning.
- `{{SIGNER_NOTE}}` says whether the signer matches the debug fingerprint, and if not, tells them to
  uninstall the old entry first.
- `{{CHANGES_LI}}` and `{{CHECKLIST_LI}}` are `<li>` items: what changed since their build, and what to check.
- `{{SCREENSHOTS_FIGURES}}` are `<figure>` items for the screenshots copied into the drop dir.
- `{{CLOSE_TIME}}` is when the route will be torn down (section 6).

Before serving, `grep -o '{{[A-Z_0-9]*}}' index.html` must print nothing.
Keep the APK link **first** and keep `<meta name="viewport">`: without it a phone renders the page at
~980 px and the link becomes a hunt.

## 5. Prove the artifact contains the change — behaviorally

Static inspection lies when the build instruments classes: a rewritten class can carry a dispatcher
stub, so a grep for the new code comes back empty on a build that has the feature. The ground truth is
installing the exact bytes you serve and exercising the feature:

```bash
adb -s <serial> install -r "$DROP/app-debug-<sha>.apk"
adb -s <serial> shell am force-stop net.opatry.resume.debug
adb -s <serial> shell am start -n net.opatry.resume.debug/<activity>
adb -s <serial> exec-out screencap -p > "$DROP/proof.png"
```

Tap targets from a fresh `android layout --device=<serial>` dump, not from eyeballing a screenshot.
No device? For what apksim can show ("Checking the UI" in CLAUDE.md), prove it there and say so; else use the
`android emulator` commands from CLAUDE.md. If adb will not start, another tool
owns the adb server: use the device that tool already has, or wait.

## 6. Teardown, and say so

```bash
tailscale serve --https=443 off
pkill -f "http.server 8123"
git -C <repo> worktree remove "$DROP/src"
```

Tell the person when the route is down, and offer to re-open it. Do not leave a listener running past
the session that needed it.
