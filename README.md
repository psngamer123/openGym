# openGym (Android)

Native Kotlin + Jetpack Compose Android rewrite of **openGym** — a privacy-first, offline-capable gym workout planner, live set logger, and strength progression tracker.

## Core Features

- **Weekly Planner & Rotation Mode**: Schedule routines onto weekdays (`Fixed Week`) or cycle through an ordered queue (`Rotation`), with 8 built-in starter plans (Push/Pull/Legs, Upper/Lower, Full Body, 5×5, Bodyweight at home, Dumbbells only, Resistance bands, Hotel room).
- **Live Workout Logger**: Pre-filled targets driven by deterministic progression rules (`Linear`, `Greyskull LP`, `Double`, `Steady`, `Triple`, `Time`), live PR detection (`Heaviest yet`, `Best e1RM`, `Biggest set`), RIR/RPE effort logging, sticky rest timer with `+15s`/`−15s`/Pause/Skip, and barbell Plate Math.
- **5,632-Exercise Library**: Bundled offline exercise database searchable by name, body part, target muscle, or equipment, plus an interactive anatomical muscle picker, strength ladders, and custom exercise creation.
- **Stats & Progress**: Total volume lifted, 16-week activity heatmap, week streak engine with freezes and milestone badges, body weight tracking with goal chart, body measurements, estimated 1RMs (Epley), and muscle recovery map.
- **Local-First Storage**: Persisted in Room (SQLite) and DataStore Preferences with JSON and CSV export.

## License

Licensed under [GNU AGPL v3.0](LICENSE).
