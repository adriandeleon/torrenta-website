---
title: Torrenta 0.5.0 released
description: "Keymaps from Emacs to VS Code, every setting in the palette, a zoom for the whole window, start at login, passwords in the keychain, and an app that starts in half the time."
date: 2026-12-05
version: 0.5.0
---

Torrenta 0.5.0 is the keyboard and polish release: pick the shortcuts you already know, reach any
setting from the Command Palette, make the whole window bigger or smaller, and start Torrenta
when you log in. The packaged app starts in about half the time, and your passwords move into
the system's keychain.

## Download

From the [release page](https://github.com/adriandeleon/torrenta/releases/tag/v0.5.0):

- **macOS (Apple Silicon)**: the `macos-arm64` DMG. It is now signed and notarized by Apple, so it
  opens on first launch with no Gatekeeper warning.
- **Windows (x64)**: the MSI. It is still unsigned: choose More info → Run anyway if SmartScreen
  warns.
- **Linux (x64)**: the DEB (`sudo apt install ./Torrenta-*.deb`), the RPM
  (`sudo dnf install ./Torrenta-*.rpm`), and new in this release an AppImage that runs on any
  distribution without root (`chmod +x` it first) and a `.tar.gz` of the app.

Each bundles its own Java runtime. Verify a download against `checksums_sha256.txt`. The Linux
downloads are signed: import `torrenta-signing-key.asc` and run `gpg --verify <file>.asc <file>`.
Every download also carries a build provenance attestation:
`gh attestation verify <file> --repo adriandeleon/torrenta` says the release workflow built it
from the tagged commit.

## What is new

- **Keymaps.** Settings → Keyboard → Keymap starts every shortcut from CUA (Torrenta's own),
  Emacs (M-x opens the palette, M-w copies, C-y adds from the clipboard), IntelliJ IDEA, VS Code
  or Sublime Text, each with its Mac keys. The shortcuts you set yourself stay on top. The
  Command Palette follows the keymap too: in Emacs, C-n and C-p move and C-g cancels. See
  [custom shortcuts](/features/custom-shortcuts).
- **Every setting is in the palette.** Each row of Settings is a command ("Settings: Theme",
  "Settings: Port"): it opens Settings on that row and flips its switch or puts the cursor in its
  field. The palette also lists every command with a line saying what it does, and a word of a
  command's id finds it. See [the Command Palette](/features/command-palette).
- **Zoom the whole interface.** View → Zoom In, Zoom Out and Actual Size (Ctrl+=, Ctrl+- and
  Ctrl+0, Cmd on a Mac) make every window's text, icons and spacing larger or smaller, from 60 %
  to 200 %, kept for the next start.
- **Start Torrenta when you log in.** A switch in Settings → General → Operating system, behind
  the tray icon by default. It writes the login item your desktop already understands, so turning
  it off in GNOME Tweaks, KDE or Task Manager shows here too.
- **Export and import the whole configuration.** File → Export Configuration… writes your
  settings, lists and torrents' resume data to one zip; File → Import Configuration… reads it back
  at the next start.
- **Accessibility.** F6 and Shift+F6 move the keyboard between the sidebar, the list and the
  details. A High Contrast theme, which Windows' high-contrast mode switches to on its own. Screen
  readers can name every control, press the status bar's entries and the filter chips, and hear
  the pieces map and the speed graphs summed up.
- **Undo covers more.** Shortcut+Z now takes back a pause or resume, a move in the queue and a
  file's priority, as well as a removal. What Undo can take back no longer asks first. See
  [Undo](/features/undo).
- **Right-click menus wherever there is a list**, and every right-click action is a command in
  the palette.
- **The theme can follow the system**, switching between light and dark when the desktop does.

### Changed

- **The packaged app starts in about half the time.** Each installer carries a start-up cache
  trained on the app itself: on Linux the window's first frame came at 2.3 s rather than 4.4 s.
  The settings are read while the window is being built, and the window comes up before the
  engine starts.
- **Passwords and API keys live in the system's keychain**: the Secret Service on Linux (GNOME
  Keyring, KWallet), the macOS Keychain, the Windows Credential Manager. The first start of
  0.5.0 moves the proxy's password, a remote engine's password and Torznab API keys there, and
  rewrites the files without them.
- **Menus say why.** A row that cannot run now stays in the menu, grayed, with the reason as its
  tooltip; pressing it says the reason in the status bar.
- **Several torrents check their files at once.** An import of many torrents over files already on
  disk used to finish one torrent a second, whatever its size. Settings → Queue and share limits
  has Checking at once, 4 by default.
- **Menus line up**: an icon column, the name, and the shortcut in one column on the right.
- **Ctrl+Shift+P opens the Command Palette** (Cmd+Shift+P on a Mac), as in every adl app.
- **Dialogs put Cancel first on every system.**

## Fixed

- **Quit on macOS quits.** Cmd+Q and the Dock's Quit no longer just hide the window when close to
  tray is on.
- **A settings file with a typo no longer stops Torrenta from starting**: the defaults load, and
  the file is kept beside itself as `settings.properties.corrupt.bak`.
- **Apostrophes show once** in every language.
- **Typing a source in New Torrent no longer walks the disk at every key.**
- **The keyboard focus shows**: a ring around the focused button, check box, link or menu button.
- **Title bars follow the theme's light or dark**, not the system's, on Windows and macOS.

The
[changelog](https://github.com/adriandeleon/torrenta/blob/master/CHANGELOG.md)
has the release in full.
