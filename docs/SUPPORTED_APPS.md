# Supported driver apps

TripProfit's accessibility service reads the screen of **only the driver apps you turn on**. Every
other app is ignored. Nothing is selected by default.

## Turn an app on or off

1. Open **Settings** in TripProfit and find **Supported driver apps**.
2. Switch the apps you work with **on**. Switch them **off** to stop reading them immediately; no
   restart is needed.
3. **Turn all apps off** switches everything off in one tap.

Built-in apps (package ids verified against public store listings):

| App            | Package id                |
|----------------|---------------------------|
| Uber Driver    | `com.ubercab.driver`      |
| Lyft Driver    | `com.lyft.android.driver` |
| Grab Driver    | `com.grabtaxi.driver2`    |
| Bolt Driver    | `ee.mtakso.driver`        |
| inDrive        | `sinet.startup.inDriver`  |

## Add an app that is not in the list (advanced)

1. In **Supported driver apps**, tap **Advanced: add another app**.
2. Enter the app's **package id** and tap **Add app**. It then appears under **Custom apps**, where
   the **x** button removes it.

How to find a package id:

- **Play Store link:** open the app's page in a browser. The address ends with `?id=<package id>`,
  for example `...details?id=com.example.driver`.
- **Android Settings:** Settings > Apps > the app > App details. Some phones show the id at the
  bottom of that page.
- **From a computer:** `adb shell pm list packages | grep <part of the name>`.

Package ids are case-sensitive: `sinet.startup.inDriver` is not `sinet.startup.indriver`.

## What is always refused

The same rules apply to toggles and to custom entries:

- The id must look like an Android package id (letters, digits and underscores, at least two
  segments separated by dots, at most 255 characters).
- System screens where permissions are granted or installs are approved can never be read:
  `com.android.settings`, `com.android.systemui`, `com.android.packageinstaller`,
  `com.google.android.packageinstaller`, `com.android.permissioncontroller`,
  `com.google.android.permissioncontroller`.
- TripProfit never reads its own screens.
- At most 25 apps can be on at once.

## What the service reads, and what it never does

- It reads the **visible** on-screen elements of the apps you turned on, held in memory only.
  Nothing is saved to disk or sent anywhere, and the app has no internet permission.
- Text in password and text-entry fields is never copied.
- Anything it read is dropped when the service disconnects, when you change the app list, and
  after 60 seconds without activity.
- It never taps, swipes, types, scrolls or takes screenshots, and its configuration does not
  declare those capabilities.

## Troubleshooting

- **"Not connected" on the Home screen:** turn on **TripProfit** in Android Settings >
  Accessibility. If the phone says the setting is restricted, open Settings > Apps > TripProfit,
  use the three-dot menu and choose **Allow restricted settings** (apps installed outside the Play
  Store need this on Android 13 and later).
- **Connected but nothing is read:** make sure the driver app is switched on in Supported driver
  apps and that its package id matches the installed app exactly.
- **An app shows no text:** some apps hide views from accessibility. This is a limit of that app,
  not a setting TripProfit can override.

## For developers

- The catalog lives in `domain/model/SupportedDriverApps.kt`. Add a `SupportedDriverApp` entry to
  offer another app as a toggle.
- The rules live in `domain/model/AndroidPackageName.kt` and `domain/model/ObservedPackagePolicy.kt`
  and are enforced twice: when a package is added, and again by the service before anything is
  observed.
