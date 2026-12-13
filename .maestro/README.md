# Maestro flows (emulator click-through tests)

Run on GitHub Actions (workflow "Build APK", job `e2e`). Each area has a folder; every flow:

1. starts fresh on one page with `runFlow: ../common/open.yaml` (env SCREEN = prototype page id),
2. presses every button, tab, chip and sheet on that page,
3. after each press asserts what must appear (next page title, sheet text or the toast `id: toast`),
   so a dead button fails the flow,
4. takes a screenshot after each step: `takeScreenshot: <area>_<page>_<step>`.

Ids: Compose `Modifier.testTag("x")` is visible to Maestro as `id: "x"` (debug and release).
Header buttons: hdr_left, hdr_search, hdr_bell, hdr_profile. Bottom nav: nav_home, nav_panchang,
nav_aichat, nav_mandir, nav_status. Toast: toast.
