# BorrowHub Mobile

Android app for BorrowHub, built with [Ionic Angular](https://ionicframework.com/docs/angular/overview) (UI components) and [Capacitor](https://capacitorjs.com/docs) (native runtime).

The Angular app in `src/` is built to static files in `dist/mobile/browser`. Capacitor copies them into the native Android project in `android/`, which shows them in a full-screen WebView.

## Prerequisites

- Node.js 24 or newer and pnpm
- For running on Android: [Android Studio](https://developer.android.com/studio) 2026.1.4 or newer. It installs the Android SDK and its own JDK. Create an emulator via *Device Manager*, or connect a phone with USB debugging enabled.

See the [Capacitor environment setup](https://capacitorjs.com/docs/getting-started/environment-setup) for details.

## Development

```bash
pnpm install
pnpm start             # dev server at http://localhost:8100, with hot reload
```

Most UI work can be done in the browser. Use the device toolbar in your browser's dev tools to get a phone-sized viewport.

## Running on Android

```bash
pnpm run android:sync  # build the web app and copy it into android/
pnpm run android:open  # open the project in Android Studio, then press Run
```

or, to build and deploy directly to a running emulator or connected device:

```bash
pnpm run android:run
```

Rerun `android:sync` after every change to the web code, or after installing a Capacitor plugin. See the [Capacitor workflow](https://capacitorjs.com/docs/basics/workflow).

## Project layout

| Path | Contents |
|---|---|
| `src/` | Angular + Ionic app |
| `src/generated/` | API client generated from the backend's OpenAPI spec. Copied in by Maven, not committed; run `mvn install` once to create it. |
| `capacitor.config.ts` | Capacitor config (app ID `at.borrowhub.mobile`, `webDir`) |
| `android/` | Native Android project (Gradle). Committed to git; copied web assets and build output are ignored. |
| `pom.xml` | Maven module: installs Node/pnpm and builds the web app as part of `mvn install`. It does not build the APK. |

## Tests

```bash
pnpm test              # Vitest unit tests
pnpm run lint          # ESLint (also runs in `mvn verify`)
```
