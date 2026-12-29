# Satya Vigneshwar Traditional Massage — Android app

A home-visit booking app for Mr. Satya Vigneshwar's traditional Kushti Pahelwan massage practice (Hanuman Vyayam Shala). It's built in Kotlin with Jetpack Compose (Material 3), MVVM with StateFlow, Navigation Compose and Room.

## Open & run
1. Unzip the folder, then in Android Studio choose **File → Open** and pick the `SatyaVigneshwarMassage` folder.
2. Let Gradle sync. Android Studio downloads Gradle 8.11.1 from `gradle-wrapper.properties`. To use `./gradlew` from a terminal, run `gradle wrapper` once to create the wrapper scripts and jar.
3. Run the `app` configuration on an emulator or phone with Android 8.0 (API 26) or newer.


## Build the release bundle from a terminal (no Android Studio)
You need JDK 17, the Android SDK command-line tools and Gradle 8.11+. Run each command from this folder.

1. Install the Android SDK packages:
   `sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"`
   Then point Gradle at the SDK by creating `local.properties` with this line:
   `sdk.dir=/path/to/Android/sdk`
   On Windows, write the path with double backslashes or forward slashes.
2. Create the wrapper once: `gradle wrapper`
3. Create the upload key. It asks you to choose a password, which you'll need for every future update:
   `keytool -genkeypair -v -keystore upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000`
4. Create `keystore.properties` in this folder:
   ```
   storeFile=upload-key.jks
   storePassword=YOUR_PASSWORD
   keyAlias=upload
   keyPassword=YOUR_PASSWORD
   ```
5. Build: `./gradlew bundleRelease` (on Windows: `gradlew.bat bundleRelease`)
   The output is `app/build/outputs/bundle/release/app-release.aab`.

Back up `upload-key.jks` and `keystore.properties` somewhere safe outside this folder. Never commit them to git.

## Booking flow (4 steps, under a minute)
Home → **1** Package → **2** Date & Time → **3** Recipient details → **4** Review, disclaimer and consent → Receipt (Send via WhatsApp / Call)

* Pricing: Single ₹500 + ₹250 = **₹750**. 5-Session package **₹1,999**, all-inclusive (saves ₹1,751 against 5 × ₹750).
* The calendar disables past dates. On the current day, any time slot that starts within the next hour is also disabled.
* For the 5-session package, the user picks the date for Session 1 only. A note explains that the remaining 4 sessions are scheduled directly with the practitioner.
* **Confirm Booking** stays disabled until the user ticks **"I Understand & Agree"** under the exact disclaimer text.
* Bookings are saved locally with Room and listed under **My Bookings** as Upcoming or Past. Tapping a booking reopens its receipt.
* The app has no server. The WhatsApp button sends the booking to the practitioner as a pre-filled message, and the receipt screen tells users this.

## Project structure
```
app/src/main/java/com/hanumanvyayamshala/satyamassage/
├── MainActivity.kt            edge-to-edge, sets theme + nav host
├── SatyaMassageApp.kt         Application; lazy Room DB + repository
├── model/                     PractitionerInfo (copy, disclaimer, contact), SessionPackage (pricing), TimeSlot
├── data/                      BookingEntity, BookingDao, AppDatabase, BookingRepository, BookingExtensions (share text)
├── ui/BookingViewModel.kt     BookingFormState + validation, StateFlows, save
├── ui/theme/                  Color, Type (large, high-contrast), Theme
├── ui/components/             Buttons, FlowScaffold, DisclaimerBox, ConsentCheckbox, PriceBreakdown, inputs, chips
├── ui/screens/                Home, Package, Schedule, Details, Summary, Receipt, MyBookings
├── ui/navigation/AppNavHost   routes + bottom tabs (Home / My Bookings)
└── util/                      Format (₹, dates), PractitionerContact (WhatsApp / dial / share intents)
```

## Accessibility notes
* Body text is 18–20sp, headings are serif and 26–34sp, and all text scales with the phone's font-size setting.
* Every button is at least 64dp tall. Chips and toggle rows are at least 60dp, and whole rows are tappable.
* Charcoal text on cream gives about 14:1 contrast. Disabled controls stay legible.
* Headings, radio groups, checkboxes and merged label/value pairs carry TalkBack semantics.
* No permissions are required. Calls open the dialer through `ACTION_DIAL`.
