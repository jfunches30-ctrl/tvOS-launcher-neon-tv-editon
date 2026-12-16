# tvOS Launcher – Neon TV Edition

Version 1.6.0

An Apple tvOS-inspired TV launcher concept with a neon-city visual theme, large app tiles, remote-friendly navigation, and a built-in browser direction.

## Android edition

- Minimum Android version: Android 4.4 (API 19)
- Application ID: `com.neontv.launcher`
- Version name: `1.6.0`
- Version code: `10600`

## Artwork

The `artwork/` directory contains the nine user-supplied image assets. These are design references and artwork; platform compatibility and runtime behavior must be validated on physical devices.

## Build status

The repository will build a debug APK and package it in a ZIP through GitHub Actions. Fire OS 6.7.11 and later compatibility is a target, not a verified claim. Test each Fire OS release and device architecture before declaring compatibility.

## Downloads

The workflow publishes an APK and ZIP as a GitHub Actions artifact when a build succeeds. A GitHub Release with four displayed assets (source ZIP, source tar.gz, APK ZIP, and APK) requires a release upload step and is separate from Actions artifacts.
