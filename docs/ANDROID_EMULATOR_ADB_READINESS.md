# Android emulator ADB readiness recovery

The process-death CI runner uses the emulator action's ADB server. The runner must not kill or restart that server because doing so can detach the booted emulator and destabilize system services.

## Recovery policy

- Poll the existing emulator transport and `sys.boot_completed`.
- Reconnect only transports reported offline, using `adb reconnect offline`.
- Never restart the ADB server or reboot the emulator from the test script.
- Bound the number of polls (maximum 300), reconnect interval and delay.
- If readiness is not reached, collect device/logcat diagnostics and fail without running the process-death probe.

## Host-side test

`scripts/test-agent-emulator-readiness.sh` stubs ADB and sleep to verify both successful recovery from an offline transport and bounded failure when the device never becomes ready. The process-death workflow runs this test before booting the emulator.

## Scope

This improves CI emulator reliability only. It does not change app runtime behavior, Android permissions, task execution or process-death/no-replay assertions.
