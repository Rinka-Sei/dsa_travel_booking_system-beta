# agent_handoff.md

**Version:** 2.1
**Last updated:** 2026-11-30
**Target repo:** dsa_travel_booking_system-nightly (Item 9 — Travel Booking System)
**Current score:** 80 / 110
**Target score:** 110 / 110

---

## 0. MANDATORY PRE-FLIGHT GATE

**You MUST complete this gate before you write, edit, or delete any file. No exceptions.**

### 0.1 — Required reading (in this exact order)

Read every `.md` file in the `context/` directory at the repo root, then read `GRADING_CONVERSATION.md` at the repo root. At minimum this must include:

    | Order | File                                       | Why it matters                                                         |
    |:------|:-------------------------------------------|:-----------------------------------------------------------------------|
    | 1     | context/grading_rubric.md                  | The grading contract. Every change you make must move a rubric row.    |
    | 2     | context/master_compliance_blueprint.md     | Non-negotiable architecture. Violating §1 = automatic 0%.             |
    | 3     | context/project_roster_and_topics.md       | Defines Item 9 entities, features, and assigned DSA.                   |
    | 4     | context/starter_architecture_guide.md      | Reference implementation pattern the professor expects.                |
    | 5     | context/build_spec.md                      | Exact pom.xml constraints (Java 21, mysql-connector-j 8.3.0, JUnit).  |
    | 6     | context/docs_template_spec.md              | README + CHANGELOG format contract.                                    |
    | 7     | context/llm_code_generation_spec.md        | Branch/commit/PR workflow you must follow.                             |
    | 8     | context/generation_guide.md                | Item-to-DSA mapping reference.                                         |
    | 9     | context/starter_prompt.md                  | Original generation prompt (context only).                             |
    | 10    | GRADING_CONVERSATION.md                    | The 7-priority remediation plan (how to close the 30-point gap).       |

**If any file above is missing from the repo, STOP and report the missing file to the user. Do not proceed.**

### 0.2 — Acknowledgment checklist (paste this into your first response)

Before your first edit, output this checklist with `[x]` marks and a one-line summary of the most important constraint from each file you read:

    ## Pre-Flight Acknowledgment

    - [ ] context/grading_rubric.md               — Top-priority rubric row: __________
    - [ ] context/master_compliance_blueprint.md  — Top-priority rule: __________
    - [ ] context/project_roster_and_topics.md    — Item 9 assigned DSA: __________
    - [ ] context/starter_architecture_guide.md   — Required package layout: __________
    - [ ] context/build_spec.md                   — Allowed dependencies: __________
    - [ ] context/docs_template_spec.md           — Required CHANGELOG format: __________
    - [ ] context/llm_code_generation_spec.md     — Branch naming format: __________
    - [ ] context/generation_guide.md             — Item 9 entity list: __________
    - [ ] context/starter_prompt.md               — Reflection requirement: __________
    - [ ] GRADING_CONVERSATION.md                 — Current score and target: __________

    All files read. Beginning Priority 1.

**Do not output any code or file edits until this checklist is complete and the user has confirmed it.**

---

## 1. Current State

- Current rubric score: 80 / 110 (see GRADING_CONVERSATION.md → Final Scorecard)
- Target score: 110 / 110
- Reference grading rubric: context/grading_rubric.md
- Gap to close: 30 points, broken down in §1.1

### 1.1 — Current per-criterion scores (baseline)

    | Criterion              | Current | Target | Gap  | Primary evidence                                                 |
    |:-----------------------|:-------:|:------:|:----:|:-----------------------------------------------------------------|
    | A. Program Design      |   15    |   25   | +10  | SQL inside GUI code (rubric's explicit 15/25 example)            |
    | B. Program Execution   |   14    |   20   | +6   | FlightCatalogService.addFlight BST no-op; generic catch(Exception) |
    | C. Specification       |   19    |   25   | +6   | FlightBST missing search/delete; GUI bypasses service reflection |
    | D. Coding Style        |   15    |   20   | +5   | Duplicated SQL across GUI/service; misleading Javadoc           |
    | E. GUI Design          |   10    |   10   |  0   | All 6 checklist items met — DO NOT REGRESS                      |
    | F. Extra Credit        |    7    |   10   | +3   | Add custom interface (CrudService<T, ID>)                        |
    | TOTAL                  |   80    |  110   | +30  |                                                                  |

**E (GUI Design) is already at max. Do not touch layout code. Any layout change is a regression risk.**

---

## 2. Hard Constraints (Violating Any = Automatic 0%)

These are lifted verbatim from context/master_compliance_blueprint.md §1 and context/grading_rubric.md. Treat them as compile-blocking.

    | # | Constraint                                                                                    | How to verify                                                                 |
    |:--|:----------------------------------------------------------------------------------------------|:------------------------------------------------------------------------------|
    | 1 | Zero external libs except mysql-connector-j (runtime) and junit-jupiter (test)                | mvn dependency:tree → only 2 deps                                             |
    | 2 | Every JFrame/JPanel/JDialog uses setLayout(null) + setBounds                                  | grep -rn "setLayout(" src/main/java/gui/ → only null args                     |
    | 3 | No java.sql.* imports in gui/ package AFTER Priority 1                                        | grep -rn "java.sql" src/main/java/gui/ → 0 results                            |
    | 4 | No Collections.sort substitution for PackageQuickSort                                         | grep -rn "Collections.sort" src/main/java/ds/ → 0 results                     |
    | 5 | No java.util.HashMap substitution for CustomerHashTable                                       | grep -rn "new HashMap" src/main/java/ds/ → 0 results                          |
    | 6 | database/01_admin.sql seeds ONLY admin / admin123                                             | grep -in "INSERT INTO" database/*.sql | grep -v admin → 0 results              |
    | 7 | No file named 02_*.sql may exist in database/                                                 | ls database/*.sql → only 01_admin.sql                                         |
    | 8 | No cross-item entity mixing (no Movie, Restaurant, Patient, etc.)                             | grep -rn "class Movie|class Restaurant" src/ → 0 results                      |

---

## 3. Your Task — 7 Priorities in Strict Order

**Rule: Do not begin Priority N+1 until Priority N's PR has been approved by the user.** Each priority is one branch + one PR. See context/llm_code_generation_spec.md §3 for branch/commit/PR format.

### Priority 1 — Route GUI SQL through the service layer
**Rubric impact:** A (+7), D (+3)
**Files:** gui/BookingPanel.java, gui/CustomerHistoryPanel.java, gui/FlightPanel.java, gui/HotelPanel.java, gui/PackagePanel.java, gui/LoginFrame.java, plus service additions
**Detail:** See GRADING_CONVERSATION.md → PRIORITY 1. Add these service methods first, then swap the GUI calls:
- BookingManagementService.updateBooking, searchBookings, getCustomerHistory, getDestinationMatchedPackages, createBookingWithValidation
- FlightCatalogService.searchFlights already exists — wire FlightPanel.filterFlights() to it
- CustomerRegistryService.authenticate / registerCustomer / loadUsersIntoCache already exist — wire LoginFrame to them
**Verification gate:** grep -rn "java.sql|DBConnection.getConnection" src/main/java/gui/ → 0 results

### Priority 2 — Complete FlightBST (search + delete)
**Rubric impact:** C (+4)
**Files:** ds/FlightBST.java, src/test/java/ds/FlightBSTTest.java
**Detail:** See GRADING_CONVERSATION.md → PRIORITY 2 for full method bodies.
**Verification gate:** mvn test → all FlightBSTTest tests pass, including new testSearchExistingAndMissing, testDeleteLeafNode, testDeleteNodeWithOneChild, testDeleteNodeWithTwoChildren, testDeleteMissingReturnsFalse

### Priority 3 — Fix FlightCatalogService BST persistence bug
**Rubric impact:** B (+3)
**Files:** service/FlightCatalogService.java, src/test/java/service/FlightCatalogServiceTest.java
**Detail:** See GRADING_CONVERSATION.md → PRIORITY 3 for the field-based reflection refactor.
**Verification gate:** New test testAddFlightPersistsIntoBST passes.

### Priority 4 — Replace generic exception catches in GUI
**Rubric impact:** B (+3)
**Files:** gui/FlightPanel.java, gui/HotelPanel.java, gui/BookingPanel.java, gui/PackagePanel.java
**Detail:** See GRADING_CONVERSATION.md → PRIORITY 4. Split catch(Exception) into NumberFormatException + SQLException with friendly JOptionPane messages.
**Verification gate:** grep -rn "catch (Exception" src/main/java/gui/ → only intentional top-level catches remain

### Priority 5 — Extract ExportUtil.getExportDirectory()
**Rubric impact:** D (+1)
**Files:** service/ExportUtil.java (new), gui/BookingPanel.java, gui/CustomerHistoryPanel.java
**Detail:** See GRADING_CONVERSATION.md → PRIORITY 5.
**Verification gate:** grep -rn "getExportDirectory" src/main/java/gui/ → 2 call sites, 0 definitions

### Priority 6 — Fix Javadoc drift + CHANGELOG integrity
**Rubric impact:** D (+1.5)
**Files:** gui/CustomerHistoryPanel.java, CHANGELOG.md
**Detail:** See GRADING_CONVERSATION.md → PRIORITY 6. Either upload the missing ds/BookingPriorityQueue.java, ds/UserHashTable.java, ds/QuickSort.java and their tests, OR remove the CHANGELOG entries referencing them. Do not leave dangling references.
**Verification gate:** Every file mentioned in CHANGELOG.md exists in the repo; every existing ds/ class is mentioned in the CHANGELOG.

### Priority 7 — Add CrudService<T, ID> interface
**Rubric impact:** F (+1.5)
**Files:** service/CrudService.java (new), service/FlightCatalogService.java, service/BookingManagementService.java
**Detail:** See GRADING_CONVERSATION.md → PRIORITY 7.
**Verification gate:** grep -rn "implements CrudService" src/main/java/service/ → 2 results

---

## 4. Verification Gate (Run Before Every PR)

Copy-paste this block and confirm every line passes:

    # 1. Compiles clean
    mvn clean compile

    # 2. All tests pass
    mvn test

    # 3. No SQL leaks into GUI (must be empty after P1)
    grep -rn "java.sql|DBConnection.getConnection" src/main/java/gui/

    # 4. GUI uses only null layout
    grep -rn "setLayout(" src/main/java/gui/ | grep -v "setLayout(null)"   # must be empty

    # 5. No pre-seeded operational data
    grep -in "INSERT INTO" database/*.sql | grep -v admin                   # must be empty

    # 6. No forbidden collections in ds/
    grep -rn "Collections.sort|new HashMap" src/main/java/ds/              # must be empty

    # 7. No operational seed scripts
    ls database/*.sql                                                       # must be only 01_admin.sql

**If any line fails, STOP. Do not open a PR. Report the failure to the user with the exact command output.**

---

## 5. Commit & PR Workflow

Per context/llm_code_generation_spec.md §3:

### 5.1 — Branch naming

    feature/P{n}-{short-slug}

Examples:

    feature/P1-service-layer-refactor
    feature/P2-flight-bst-search-delete
    feature/P3-flightcatalog-persistent-bst

### 5.2 — Commit message format

    <gitmoji> <type>(<scope>): <short description>

Examples:

    :sparkles: feat(service): add createBookingWithValidation to BookingManagementService
    :recycle: refactor(gui): route FlightPanel JDBC through FlightCatalogService
    :bug: fix(service): persist FlightBST across FlightCatalogService calls
    :white_check_mark: test(ds): add FlightBST search/delete coverage
    :memo: docs(changelog): log P{n} refactor

### 5.3 — PR body template

    ## Priority {n} — {title}

    **Rubric impact:** {criterion} +{points}

    ### Summary
    - {one line per changed file}

    ### Files changed
    - `path/to/file.java` — {what changed}

    ### Verification
    - [x] `mvn clean compile` — PASS
    - [x] `mvn test` — PASS ({n} tests, 0 failures)
    - [x] `grep` verification gates from AGENT_HANDOFF.md §4 — PASS

    ### Rubric self-assessment
    - A: {old} → {new}
    - B: {old} → {new}
    - ...

### 5.4 — Do NOT

- Merge any PR yourself
- Push to main or master directly
- Combine multiple priorities into one branch
- Use git commit -m with a message missing the gitmoji prefix

---

## 6. Scope Creep Guard

- Only touch the files listed under the current priority in §3
- Do not add features not named in GRADING_CONVERSATION.md
- Do not rename existing classes or packages
- Do not touch pom.xml unless a priority explicitly says to
- Do not modify context/ files (they are read-only references)
- Do not touch gui/ layout code beyond SQL removal — E is already at max; regression risk
- If you believe a change is needed outside scope, add a comment `// TODO(post-grading): {reason}` and continue

---

## 7. Rollback Plan

If mvn clean compile or mvn test fails after any change:

1. git stash or git checkout main
2. git branch -D feature/P{n}-{slug}
3. Do NOT retry blindly
4. Report to the user with:
   - The exact compiler/test output
   - The file(s) that caused the failure
   - The suggested fix

---

## 8. What You (the Agent) Cannot Do

Be honest in your reports about these limits. Do not claim completion for:

    | Rubric criterion              | Why the agent can't close it                                                                                          |
    |:------------------------------|:----------------------------------------------------------------------------------------------------------------------|
    | B. Program Execution (partial)| Runtime behavior requires launching the GUI (mvn exec:java) and clicking through flows. The agent can fix static bugs but cannot verify login → add flight → book → invoice → cancel → report end-to-end. |
    | C. Specification (partial)    | The agent can add FlightBST.search/delete, but the user must demonstrate them during defense by clicking "Sort (BST)" and showing the output. |
    | E. GUI Design                 | Already 10/10. The agent must not touch it. Human verification is the only valid check.                              |

**Always end your response with:** "Runtime verification of B and C requires human testing. Priorities 1–7 close the static-analysis gap only."

---

## 9. Success Criteria

You have completed this task when ALL of the following are true:

- [ ] mvn clean compile passes
- [ ] mvn test passes with 0 failures
- [ ] grep -rn "java.sql|DBConnection.getConnection" src/main/java/gui/ → 0 results
- [ ] grep -rn "Collections.sort|new HashMap" src/main/java/ds/ → 0 results
- [ ] grep -in "INSERT INTO" database/*.sql | grep -v admin → 0 results
- [ ] ds/FlightBST.java has public Flight search(String) and public boolean delete(String)
- [ ] service/ExportUtil.java exists
- [ ] service/CrudService.java exists
- [ ] CHANGELOG.md top entry describes the P1–P7 refactor
- [ ] All 7 PRs are open (not merged) with green verification checklists

**Expected final score: 110 / 110** — assuming human verification of B and C during defense.

---

## 10. Quick Reference — File Ownership by Priority

    | Priority | New files                    | Modified files                                                                                                |
    |:---------|:-----------------------------|:--------------------------------------------------------------------------------------------------------------|
    | P1       | —                            | gui/*.java (6), service/BookingManagementService.java, service/CustomerRegistryService.java, service/FlightCatalogService.java |
    | P2       | —                            | ds/FlightBST.java, src/test/java/ds/FlightBSTTest.java                                                        |
    | P3       | —                            | service/FlightCatalogService.java, src/test/java/service/FlightCatalogServiceTest.java                        |
    | P4       | —                            | gui/FlightPanel.java, gui/HotelPanel.java, gui/BookingPanel.java, gui/PackagePanel.java                       |
    | P5       | service/ExportUtil.java      | gui/BookingPanel.java, gui/CustomerHistoryPanel.java                                                          |
    | P6       | —                            | gui/CustomerHistoryPanel.java, CHANGELOG.md                                                                   |
    | P7       | service/CrudService.java     | service/FlightCatalogService.java, service/BookingManagementService.java                                      |