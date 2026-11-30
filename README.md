# Loyalty Demo (Android, Jetpack Compose)

Customer loyalty demo for a store running LS Central on Microsoft Dynamics 365 Business Central.
Customers scan the barcode on their POS receipt, earn points, and get a discount coupon with a barcode; the cashier checks the coupon in cashier mode.

## Stack
- Kotlin, Jetpack Compose, Material 3, MVVM (ViewModel + StateFlow)
- ML Kit barcode scanning (receipt photo), ZXing (coupon barcode, fallback reader)
- Repository interface: `FakeLoyaltyRepository` now, a Business Central backed implementation later
- Release build: R8 shrinking and obfuscation, signed with a key kept outside the repo (`~/.config/loyalty-demo`)

## Run
```
./gradlew assembleDebug      # debug APK
./gradlew assembleRelease    # obfuscated, signed release APK
```
Demo OTP: `1234`. Sample receipts: `T0401000000004` to `T0401000000007`.

## Demo video
`demo/record.sh` drives the app with Maestro and records each step; `demo/build-videos.sh` builds a voice-over and a captioned version.
