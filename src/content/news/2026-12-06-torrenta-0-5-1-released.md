---
title: Torrenta 0.5.1 released
description: "A fix: a row in the menu bar's menus now runs on the first click anywhere on it."
date: 2026-12-06
version: 0.5.1
---

Torrenta 0.5.1 fixes one annoyance from 0.5.0's new menus.

A click near the edge of a row in the menu bar's menus, in the space around its name, did
nothing and left the menu open, so the row had to be clicked again. About half of every row was
such a margin. In 0.5.1 the whole row answers the first click.

## Download

From the [release page](https://github.com/adriandeleon/torrenta/releases/tag/v0.5.1):

- **macOS (Apple Silicon)**: the `macos-arm64` DMG, signed and notarized by Apple.
- **Windows (x64)**: the MSI. It is still unsigned: choose More info → Run anyway if SmartScreen
  warns.
- **Linux (x64)**: the DEB (`sudo apt install ./Torrenta-*.deb`), the RPM
  (`sudo dnf install ./Torrenta-*.rpm`), the AppImage (`chmod +x` it first) or the `.tar.gz`.

Each bundles its own Java runtime. Verify a download against `checksums_sha256.txt`; the Linux
downloads are signed (`gpg --verify <file>.asc <file>` after importing
`torrenta-signing-key.asc`).

What else is new since 0.4.1 is in the [0.5.0 post](/news/2026-12-05-torrenta-0-5-0-released).
