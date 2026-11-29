# NoReels for Android

An app that opens Instagram's website inside itself and hides Reels (and, optionally, every post) while the **On** switch is enabled.

- **On** switch: hides the Reels tab, reel posts and Reels pages. Off shows Instagram normally.
- **Hide posts** box: also hides every post on the home feed and Explore grid.
- You sign in on instagram.com itself, like in a browser. The app never sees or stores your password. Your login is kept in the app's own cookie storage.

## Build the APK
You need [Android Studio](https://developer.android.com/studio) (free).

1. Open Android Studio, choose **Open**, and select this `NoReelsAndroid` folder.
2. Let it sync (it downloads Gradle and the Android SDK the first time).
3. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Click **locate** in the popup. The file is `app/build/outputs/apk/debug/app-debug.apk`.

Command line instead (with Android SDK and Gradle installed):
`gradle assembleDebug`

## Install on your phone
1. Copy `app-debug.apk` to the phone (USB, Drive, or email to yourself).
2. Open it. If asked, allow installs from that source.
3. Open NoReels and sign in to Instagram.

## Share with others
- Quick: send them the APK. They must allow installs from unknown sources.
- Proper: publish on Google Play (one-time $25 developer fee). Build a signed release bundle with **Build > Generate Signed Bundle / APK**.

## Limits
- Not tested on a real device or against live Instagram. Instagram changes its page layout often, so the selectors in `app/src/main/assets/noreels.js` may need updating.
- It hides things on Instagram's website version. Instagram may show prompts to "Open in app"; ignore them.
- Instagram could change how it treats logins inside in-app browsers.

## Build the APK with GitHub (no install needed)
1. Create a free account at github.com and make a new repository (private is fine).
2. Upload the contents of this folder to it, including the hidden `.github` folder.
3. Open the **Actions** tab, choose **Build APK**, and click **Run workflow** if it has not started already.
4. When the run turns green (a few minutes), open it and download **NoReels-apk** under Artifacts. Unzip it to get `app-debug.apk`.
5. Send the APK to your phone and install it.
