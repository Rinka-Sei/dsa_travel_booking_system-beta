# Project Changelog

All notable changes, milestones, and documentation updates for the repository are documented chronologically in this file.

---

## [2026-12-01] - Nightly Merge (src/main), Theming, Service Routing & DSA Refactor

### Added
- **Manual Theming System & Settings (`gui/theme/`, `gui/SettingsPanel.java`):** Added `Theme`, `ThemeCatalog`, `ThemeManager`, `ThemeApplier`, `ThemePreviewUtil`, and a `Settings` tab in `MainFrame` with live preview, `Apply Theme`, and `Reset to Default` actions.
- **Application Icon (`src/main/resources/assets/app_icon.png`):** Added a 64×64 placeholder icon loaded by `LoginFrame` and `MainFrame` with fallback handling.
- **Service & CRUD Architecture (`service/CrudService.java`, `service/ExportUtil.java`, `service/BookingManagementService.java`):** Added generic `CrudService<T, ID>`, shared `ExportUtil.getExportDirectory()`, and booking validation, update, search, destination-matched package, history, and itinerary helpers.
- **DSA Enhancements (`ds/FlightBST.java`, `ds/CustomerHashTable.java`, `ds/PackageQuickSort.java`):** Added BST `search` and `delete` operations, hash table deletion support, and toggleable price/rating QuickSort sorting.

### Changed
- **Nightly-to-Beta Filtered Merge:** Merged `dsa_travel_booking_system-nightly` (`main`) into `beta` restricted to `src/main` changes, excluding `src/test`, non-beta docs/folders (`context`, `custom-jre`, `TravelBookingSystem`, `target`, extra docs), and preserving `beta`-specific root files.
- **GUI Service-Layer Routing (`gui/`):** Routed `BookingPanel`, `CustomerHistoryPanel`, `FlightPanel`, `HotelPanel`, `LoginFrame`, and `PackagePanel` through service classes rather than direct SQL/connection calls, and consolidated export directory resolution via `ExportUtil`.
- **Dashboard & Dialog UX (`MainFrame.java`, `LoginFrame.java`, `BookingPanel.java`, `CustomerHistoryPanel.java`):** Integrated theme initialization and listeners, login throttling, password policy/hashing support, status bar updates, unified detail views, and inline `.md`/`.csv` exports.

### Fixed
- **BST Persistence & Synchronization (`service/FlightCatalogService.java`):** Persisted the `ds.FlightBST` instance across calls and kept it synchronized on flight updates and deletions.
- **Input Validation & Error Feedback (`gui/`):** Added `NumberFormatException` and `IllegalArgumentException` handling in form panels to surface clear `JOptionPane` messages.

---

## [2026-11-06] - Merge from Nightly & Admin-Only Report Access

### Added
- **`FlightBST.java`:** Adopted the binary search tree implementation for in-order flight departure sorting from the nightly repository, wired through `FlightCatalogService` via Java Reflection.
- **`PackageQuickSort.java`:** Adopted the hand-written QuickSort implementation for destination-matched package deals (price and rating direction toggles) from the nightly repository.
- **Admin-Only Report Access (`BookingPanel.java`):** The `Report` button on the `Bookings & Itinerary` tab is now visible and actionable only for accounts with the `ADMIN` role.

### Changed
- **`BookingPanel.java`:** Integrated the nightly repository's admin-only Report guard into the beta codebase without altering beta's existing panel layout.
- **`.gitignore`:** Merged nightly's ignore rules (build artifacts, generated JavaDoc) with beta's existing entries.
- **Repository Merge:** Merged `dsa_travel_booking_system-nightly`'s `main` branch into beta as a shared ancestry merge. The following were **excluded** from the merge to preserve beta's specific configuration:
  - `src/test/**` — beta retains its own testing posture (unit tests removed per beta scope)
  - `context/**` and `docs/**` — not present in beta
  - `pom.xml`, `README.md`, `CHANGELOG.md`, `LICENSE`, `nbactions.xml` — beta-specific versions retained

### Fixed
- **Merge Conflicts:** Resolved all add/add conflicts (`.gitignore`, `CHANGELOG.md`, `README.md`, `nbactions.xml`, `pom.xml`, `BookingPanel.java`) by taking nightly's version for source code (e.g., `BookingPanel.java`) and preserving beta's version for repo-specific files.

---

## [2026-11-05] - Repository Restructuring and Rebase

### Changed
- **Directory Layout:** Restructured the root directory layout to improve workspace organization and rebased commit history.

---

## [2026-11-04] - Hotel GUI Expansion and PR Integration

### Added
- **Hotel GUI Expansion:** Implemented the second phase/part 2 updates for the Hotel Graphical User Interface.
- **Package Deal GUI:** Integrated Package Deal interface components and merged pull requests #2 and #3.
- **Hotel GUI Base:** Integrated the initial Hotel GUI module via pull request #1.
- **Project Notes & Documentation:** Added initial developer notes and workspace documentation.

### Changed
- **Initial Commit:** Initialized the repository workspace for the Travel Booking System.
- **Contributor Setup:** Onboarded team contributions and initialized core user modules.