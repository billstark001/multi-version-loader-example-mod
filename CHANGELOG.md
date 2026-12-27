# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project uses [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

This changelog records changes to the mod template itself. The example mod's version always remains **0.1.0**.

## [Unreleased]

### Added

- Minecraft 26.4 and 26.4.1 for both loaders. The two Fabric runtimes share a verified JAR.
- Packaged client tests for the title screen demo and its compile/runtime version check.
- Per-loader targets, partial builds, release manifests and checksum verification.
- Manual previews, optional GitHub and Modrinth publishing, supplements and retries.

### Changed

- The example now checks the actual runtime against the packaged compatibility list.
- Updated Gradle and loader plugins for the expanded matrix.

## [0.1.0] - 2026-10-18

### Added

- A main-menu Template Info button exercising conditional compilation and version-specific Minecraft screen APIs.
- A graphical client verification script that checks the demo on every Minecraft/loader target.
- Local Modrinth bundle packaging via `scripts/build-modrinth.ps1`.
- Minimal Fabric and NeoForge mod entrypoints under `com.example.mod`.
- Minecraft 1.21.1, 1.21.11, 26.2, and 26.3 build targets.
- Shared sources, Manifold preprocessing, JUnit scaffolding, IDE runs, artifact checks, and local distribution packaging.
