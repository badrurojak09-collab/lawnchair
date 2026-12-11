# Modifications

This project is a modified version of Lawnchair
(https://github.com/LawnchairLauncher/lawnchair), branch 16-dev.

Changes made by the owner of this repository:

- App name changed to "HyperIOS".
- Application ID of the GitHub build changed to `app.hyperios.launcher`,
  so it can be installed next to the official Lawnchair.
- Build memory settings in `gradle.properties` adjusted for a small machine.
- On phones, the home screen behind the app drawer is hidden when background
  blur is not active, so the home icons no longer show through the transparent
  drawer and overlap the app list. Tablets are unchanged. The home screen keeps
  its normal drawer fade, so opening and closing stay smooth.
- Default app and folder icon shape set to `cupertino`, the iOS squircle, so
  icons have an iOS look on a fresh install or after a settings reset.
- A one-time data migration sets the app and folder shape to `cupertino` on
  installs that already store a shape, so the iOS look also shows after an
  update. A shape the user picks later is kept.
- Minimum Android version raised to Android 14 (API 34).

The original code is licensed under the Apache License, Version 2.0.
See `LICENSE.txt`. The original copyright notices are kept.
