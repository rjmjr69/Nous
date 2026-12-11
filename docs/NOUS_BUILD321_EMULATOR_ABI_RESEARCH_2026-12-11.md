# Build321 emulator ABI investigation — December 11, 2026

## Finding

The API30 AOSP ATD host workflow reached Gradle `installFullDebug`, then failed before the probe. The emulator reported ABI `x86`; the NOUS Full debug APK variant contains native libraries only for `arm64-v8a`. Gradle therefore skipped the emulator as an incompatible device and reported `Failed to install on any devices`. This is a host-test ABI mismatch, not an application or journal assertion failure.

## Options evaluated

### Add x86 libraries to NOUS
Rejected. It would change production/debug packaging policy and may introduce extra native libraries solely for a CI harness. The supported Android target remains arm64-v8a.

### ARM64 hosted runner
GitHub offers ARM64 hosted runners for public repositories, but the runner-image issue tracker documents that the hosted ARM64 fleet does not expose nested `/dev/kvm`. That prevents hardware-accelerated Android ARM64 emulator execution on those runners. Software emulation would be too slow and unreliable for this test.

### API35 x86_64 emulator with ARM64 translation
Selected for validation. The emulator-runner project issue #458 reports a working API35 x86_64 Google APIs configuration for installing ARM64-only app builds through the system image's ARM translation path. This preserves the NOUS ABI policy. Because the current hosted x86_64 runner does not expose usable KVM, Android Emulator 37+ requires `ANDROID_I_WANT_MY_TCG=yes` when running with `-accel off`.

## Workflow correction

- API level: 35
- Target: `google_apis`
- Architecture: `x86_64`
- Hardware profile: `pixel_5`
- Emulator TCG opt-in remains explicit.
- NOUS Gradle ABI filters remain unchanged (`arm64-v8a` only).
- Workflow commit: `52acfe57d600e354c5f13de1a26c613b8faa9f42`.

## Validation status

Host push #61 and PR #62 are in progress. Regular Android PR CI #2335 is in progress. The attempt is experimental until CI demonstrates successful APK installation and the full force-stop/restart assertions. A valid pass must prove that the first process increments the durable fake-handler count to one, the host force-stops the app, the restarted service uses a different process ID, the journal remains `DISPATCH_STARTED` / owner-review, and the second handler invocation is rejected so the counter remains one.

## References

- GitHub ARM64 hosted runners: https://github.blog/changelog/2025-08-07-arm64-hosted-runners-for-public-repositories-are-now-generally-available/
- GitHub ARM64 KVM limitation: https://github.com/actions/runner-images/issues/14062
- Android Emulator architecture matching and KVM requirements: https://developer.android.com/studio/run/emulator-acceleration
- Emulator-runner API35 x86_64 ARM translation report: https://github.com/ReactiveCircus/android-emulator-runner/issues/458
- Android Emulator TCG opt-in: https://developer.android.com/studio/run/emulator-commandline
