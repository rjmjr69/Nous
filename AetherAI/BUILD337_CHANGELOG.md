# Build337 changelog — Work Center responsive regression matrix

- Ports the previously validated Build327 responsive configuration test onto current main after Build335 GUI integration.
- Tests rendered Work Center quick-access reachability at widths 320, 360, 393, 599, 600, 839, 840 and 1,200dp.
- Verifies quick-access actions remain measurable and within the simulated viewport after scrolling.
- Exercises large font scales 1.0x, 1.3x, 1.5x and 2.0x, plus compact landscape-like windows 360x400dp and 320x320dp.
- Checks owner review and recent activity remain reachable at larger font scales.
- Test-only change: no production UI behavior, dependency, permission, navigation, provider, network or agent capability changes.
