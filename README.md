# dgx: Degree Explorer (but better)

## Team Information

### Team Members
- Kameel Ahamed
- Jonathan Zhu
- William Le
- Karishma Persad

---

## Project Description

### Domain

**Education:** academic planning for undergraduate students in the Faculty of Arts & Science (FAS).

The University of Toronto provides an application called Degree Explorer, which allows students to plan out courses and programs in their degree and automatically assess requirement completion. However, this application is old and slow, powered entirely by server-side calls.

Our version improves on the original in a number of ways:
1. We use a local database containing all courses and programs in the FAS to greatly speed up lookups and requirement evaluations.
2. We integrate another UofT application, Time Table Builder, so that users can view their timetable based directly on the course plan they create.
3. We integrate UofT's Course Evaluations, so that while creating a plan, users can explore past evaluations for courses without leaving the program.
4. We allow users to track grades received for courses (or assignments in courses), to provide an up-to-date record of their SGPA/CGPA and credits completed.

---

# User Stories

| # | User Story | Lead |
|---|------------|------|
| 1 | As a user, I want to be able to search up courses and see their description and requirements. | Kameel/Karishma |
| 2 | As a user, I want to be able to see past course evaluations for a given course. | Karishma |
| 3 | As a user, I want to be able to create course plans for any number of semesters. | Jonathan |
| 4 | As a user, I want to be able to create multiple different course plans. | Jonathan |
| 5 | As a user, I want to be able to import and export my course plans. | William |
| 6 | As a user, I want to be able to see whether or not I am eligible to take a given course in a given semester. | Kameel |
| 7 | As a user, I want to be able to record my achieved grade for a given course and see my CGPA automatically calculated. | William |
| 8 | As a user, I want to be able to see whether my plan meets all the program and degree requirements I need to graduate. | Kameel |
| 9 | As a user, I want to be able to see my timetable for the current academic year and choose my lecture, tutorial, and practical sections. | Kameel |

---

## Use Cases

### Use Case 1: Sync Catalog
**Actor:** System (runs when the app starts)

No user story covers this use case. It keeps the course and program data that every other use case reads up to date.

**Main flow:**
1. When the app starts, it checks the server for a newer copy of the course and program catalog than the one it saved last time.
2. If there's a newer copy, the app downloads it, checks that it's complete, and replaces the saved copy.
3. The app loads the catalog, so searches and requirement checks don't need the network. The status bar shows whether the app updated the data or the data was already up to date.

**Alternative flows:**
- The app can't reach the server: it uses the saved catalog, and the status bar offers **Retry**.
- The app can't reach the server and has no saved catalog: it explains that it needs an internet connection the first time it runs.
- The download fails, or the new copy is incomplete: the app keeps using the saved catalog.
- The server is busy: the app waits as long as the server asks, and tries once more.
- The saved catalog uses an older data format: the app downloads a fresh copy.

### Use Case 2: Search Courses and Programs (User Story 1)
**Actor:** Student

**Main flow:**
1. The student types a query: a course or program code, like `CSC207` or `ASMAJ1689`, or words from a title.
2. The app shows matching courses with their code, title, and credit weight, or matching programs with their code, title, and type. If more than 100 courses match, it shows the first 100 and the total number of matches.
3. The student can narrow course results by designator, level, campus, or breadth category, and program results by type: Specialist, Major, Minor, Focus, or Certificate. When the search box is empty, the list starts with every course, and the filters narrow it.

**Alternative flow:** Nothing matches: the app shows an empty state suggesting a broader search.

### Use Case 3: View Course Details (User Story 1)
**Actor:** Student

**Main flow:**
1. The student selects a course from search results, the plan, the grades table, or the timetable. While no course is selected, pointing to a course in the plan, or to a course code in the graduation results, shows that course's details.
2. The app shows its title, description, credit weight, breadth categories, the sessions it's offered in this year, and its prerequisites, corequisites, and exclusions as readable requirement trees alongside the original calendar text.
3. If a plan is open, each requirement is marked Met, Not Met, or Review against that plan.

### Use Case 4: View Course Evaluations (User Story 2)
**Actor:** Student

**Main flow:**
1. From a course's detail view, the student opens its evaluations.
2. The app shows the course's past evaluation results: the average for each question, and a table with one row for each 
evaluated section and instructor, giving the term, section, instructor, number of responses, and the "recommend" score.

**Alternative flows:**
- No evaluation data exists for the course: the app says so.
- The evaluation data can't be read (for example, data/dgx.db is missing or damaged): the app shows an error, 
and the rest of the course details still work.

### Use Case 5: Edit a Plan (User Story 3)
**Actor:** Student

**Main flow:**
1. With a plan open, the student adds as many sessions as they need where they are able to choose which term and academic year to add.
2. With a plan open, the student is able to add as many programs as they need and indicate the status of the program.
3. The app picks the section (Y for full-year courses, F/S from the term, F for every summer course); the student only picks the term.
4. The app adds the course and re-checks eligibility for the whole plan (Use Case 8).
5. The student can also move a course to another placement, remove it, or remove an empty session.

**Alternative flows:**
- The course code isn't in the catalog: the app shows an error and doesn't add it.
- The course is already in the plan: the app still adds it, and flags it as a retake.
- The course has unmet requirements, or isn't offered in that term: the app still adds it, and marks it with warnings (Use Case 8).
- The student tries to remove a session that still has courses: the app asks them to move or remove the courses first.

### Use Case 6: Manage Plans (User Story 4)
**Actor:** Student

**Main flow:**
1. The student opens the list of saved plans.
2. The student creates, renames, duplicates, or deletes a plan, or opens one to edit.
3. The app saves every change automatically.

**Alternative flow:** 
- When there are no plans available, the duplicate button and the modify plan button is hidden.
- The student deletes a plan: the app asks for confirmation first.

### Use Case 7: Import and Export Plans (User Story 5)
**Actor:** Student

**Main flow:**
1. The student exports a plan, and the app writes it to a JSON file the student chooses.
2. The student imports a plan file, and the app validates it and adds it to their saved plans.

**Alternative flows:**
- The file is malformed or uses an unsupported format version: the app shows an error and imports nothing.
- The plan has the same id as an existing plan: the app gives it a new id instead of overwriting.
- The plan has course codes that aren't in the current catalog: it's imported, and those courses are flagged.

### Use Case 8: Check Eligibility (User Story 6)
**Actor:** Student (runs automatically whenever the plan changes)

**Main flow:**
1. For each course in the plan, the app determines which courses the student has taken by that course's term. Courses that ended before it count as taken, and courses running at the same time count as concurrent. A Summer F course counts as taken for a Summer S course in the same year. Failed courses don't count, a retaken course counts once with its best grade, and transfer credits count as taken.
2. The app checks the course's prerequisites against taken courses, and its corequisites against taken and concurrent courses. It checks exclusions against taken courses, and against concurrent courses for exclusions that say "not concurrently with".
3. For courses in the current academic year, the app checks that the course is offered in the chosen term and section.
4. Each course shows Met, Not Met, or Review, with a reason for every requirement that isn't met. Pointing to a course shows how many of its requirements aren't met, with their calendar text.
5. The app also warns about problems across the plan: retakes, codes that aren't in the current calendar, and two courses in the same term that exclude each other. A warning about a term marks that term's row, and other warnings mark the heading of the term list. Pointing to the mark shows the warnings.

**Alternative flows:**
- A requirement needs a minimum grade in a course with no recorded grade yet: Review.
- A requirement needs human judgment (for example, instructor permission): Review.
- A course the student has taken excludes this one: Not Met.
- An exclusion is free text, or has a qualifying note: Review.
- The course isn't offered in the chosen term and section: Not Met.
- The course is outside the current academic year: the app skips the offering check.
- The course isn't in the current calendar: Review, plus a plan warning.
- The plan has an unspecified transfer credit, like `MAT1**`: a requirement it could meet, like `MAT135H1`, is Review, and the app warns that it counts only with the department's permission.

### Use Case 9: Record Grades and Calculate CGPA (User Story 7)
**Actor:** Student

**Main flow:**
1. The student opens a course in their plan and enters the final grade they achieved, as a percentage.
2. The app converts it to UofT's grade-point scale and recalculates the credit-weighted CGPA and total credits completed.
3. Recorded grades are also used when checking requirements with minimum grades (Use Case 8).

**Alternative flows:**
- The student enters an invalid grade: the app rejects it with a message.
- The course was taken Credit/No Credit: it counts toward credits but not toward the CGPA.

### Use Case 10: Check Graduation Eligibility (User Story 8)
**Actor:** Student

**Main flow:**
1. The app checks the plan whenever it changes, and shows the results in the planner, after the plan's terms. The student chooses whether to count every course in the plan or only completed courses, which are courses with a passing final grade.
2. The app checks the degree's requirements: total credits, credits by level, CGPA, and breadth.
3. The app checks each program in the plan: whether the student can enrol in it, and each of its completion requirements.
4. The app checks that the student's completed programs form a valid combination, such as one Specialist, two Majors, or one Major and two Minors. A combination of more than one program must include 12.0 different credits.
5. The app shows an overall result, and a progress bar for the degree and each program. The overall result is Met when the degree requirements and the program combination are met. The student opens the degree or a program to see each requirement as Met, Not Met, or Review. Each requirement shows a reason and its progress, such as 15.0/20.0 credits. It also lists the completed and planned courses that meet it, each with its term. The app also shows the degree's and each program's calendar notes, and lists warnings about the whole plan in a **Warnings** section.
6. Pointing to a course code in the results shows that course's details. Clicking it selects the course in search, so the student can drag it into the plan.

**Alternative flows:**
- The plan has no degree: the app asks the student to choose one.
- The student is enrolled in a program: its enrolment requirements are Met.
- The plan has no transfer credits: a free-text requirement about transfer credits is Met.
- A program in the plan isn't in the current calendar: Review, and it doesn't count toward the combination.
- The student has completed a program they intend to enter but aren't enrolled in: Review, because they still need to be admitted.
- The plan's degree is a BCom: only the Specialists in Accounting, Finance and Economics, and Management count toward the combination.
- A limited-enrolment program whose requirements the student meets: Met, with a reason saying that admission isn't guaranteed.
- A requirement needs human judgment: Review, with a note.
- Two requirements could use the same course: the app counts the course toward only one of them, unless the calendar lets them share it. If a different choice of courses might meet a requirement, Review.
- The plan has more than 10.0 transfer credits, or more than 15.0 credits with one designator: the extra credits don't count toward the degree's 20.0 credits.
- The plan has transfer credits from a University of Toronto exchange program: the app treats them like other transfer credits, and shows the calendar's note that they count toward the 10.0 Faculty of Arts & Science credits.
- The programs share courses, so they might not include 12.0 different credits: Review.
- The degree's CGPA requirement, when the plan has no final grades: Review, until the student enters final grades.
- A course in the plan isn't in the current calendar: it doesn't count toward any requirement, and the app notes it.
- The plan has an unspecified transfer credit, like `MAT1**`: a requirement it could meet, like `MAT135H1`, is Review, and the app notes that it counts only with the department's permission.

### Use Case 11: Build Timetable (User Story 9)
**Actor:** Student

**Main flow:**
1. With a plan open, the student opens the **Timetable** tab.
2. The app finds the plan's courses in the current academic year, and fetches their sections and meeting times from the Timetable Builder.
3. The app shows a weekly grid for each term with the sections the student chose. It flags overlapping meetings, and any lecture, tutorial, or practical that still needs a section. The student can click a meeting to see its course's details, or click its location to open the building on the campus map.
4. The student picks a section for one of a course's activities, for example `TUT0201` for the CSC148H1 tutorial.
5. The app saves the choice to the plan and redraws the timetable.

**Alternative flows:**
- The plan has no courses in the current academic year: the app says so.
- The app can't reach the Timetable Builder, or can't load a course: it shows the courses it loaded and lists the ones it couldn't.
- A course isn't offered in the section it's placed in: the app leaves it off the grid and says so.
- A chosen section is no longer offered: the app flags it so the student can choose another.
- The student clears a choice: the app removes it and flags that activity as needing a section again.

**Known limitation:** The app doesn't support Summer timetables. The Summer session code is unconfirmed, and the app flags a Summer F course and a Summer S course that meet at the same time as overlapping.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Kameel Ahamed | Use Case 1, 2, 8 |
| Jonathan Zhu | Use Case 5, 6 |
| William Le | Use Case 7, 9 |
| Karishma Persad | Use Case 3, 4 |

---

## Entities

### Catalog

**`Course`**: one course from the FAS calendar.
- Variables: `code` (`CSC207H1`), `designator` (`CSC`), `number` (`207`), `level` (100-400), `weight` (0.5 or 1.0), `campus`, `title`, `description`, `prerequisites`, `corequisites`, `exclusions`, `breadth` (a list of `BreadthCategory`), `sessions`
- Methods: getters, and `isOfferedThisYear()`. Course data is read-only.

**`Sessions`**: the sections the Timetable Builder offers a course in this year.
- Variables: `fallWinter` and `summer`, each a list of `Section` (`F`, `S`, `Y`)
- Methods: `offers(SessionPeriod period, Section section)`

**`Program`**: a Specialist, Major, Minor, Focus, or Certificate.
- Variables: `code` (`ASMIN1001`), `type`, `number` (`1001`), `title`, `areas`, `enrolment`, `completion`
- Methods: getters only.

**`Completion`** and **`CompletionRow`**: a program's numbered completion requirements.
- Variables: each row has a `number`, `kind` (allocation, constraint, limit, or choice), optional `label` and `parent`, a `Requirement`, and the calendar's `raw` text. `Completion` also holds the program's named course lists (`CourseList`).

**`Degree`**: the rules for one degree, in the same format as a program's completion requirements. The app loads them from JSON files in `src/main/resources/degrees`.
- Variables: `type` (`HBA`, `HBSC`, `BCOM`), `completion`, `programCombinations` (a `ProgramCombinationRule`: the allowed counts of each program type, like 2 Majors), `eligiblePrograms` (if it isn't empty, only these programs count toward a combination, like BCom's three Specialists)
- Methods: getters, `countsTowardCombination(code)`. `getTitle()` returns the type's title.

### Requirements

**`Requirement`**: an abstract class for one node in a requirement tree. Every prerequisite, corequisite, enrolment rule, and completion rule is a tree of these.
- Subclasses: logical nodes (`AndReq`, `OrReq`, `ChooseReq`, `NotReq`), academic nodes (`CourseReq`, `CreditsReq`, `AverageReq`, `GpaReq`), and context nodes (`ProgramReq`, `RowRefReq`, `ProfileReq`, `TextReq`)
- Methods: `accept(RequirementVisitor<T> visitor)`. Visitors include evaluation, printing, and other operations.

### Evaluation

**`AcademicSnapshot`**: what a student has done as of one term, for checking requirements.
- Variables: `taken` and `concurrent` (course code to `CourseRecord`), `enrolledPrograms`, `intendedPrograms`, `cgpa`, `profileFacts` (like `min_year_of_study`), `asOf`
- Methods: getters, `builder()`, `restrictedTo(codes)`

**`CourseRecord`**: one course as it counts toward requirements: the `Course`, its `weight`, its final `grade` if there is one, and whether it's a transfer credit or CR/NCR. An unspecified transfer credit, like `MAT1**`, gets a placeholder course.

**`Status`**: the result of evaluating a requirement: `MET`, `NOT_MET`, or `REVIEW`.

**`EvaluationNode`**: the result of checking one requirement node: a `status`, a `reason`, `children` in the same shape as the requirement tree, and the course codes it `counted`.

**`EligibilityResult`**: one course's full check: `prerequisites` and `corequisites` (`EvaluationNode`s), `exclusions` (an `ExclusionOutcome`), `offering` (`OfferingStatus`), and `warnings`.
- Methods: getters, `getOverall()`

**`EnrolmentResult`**: whether the student can enrol in one program: a `status`, a `reason`, the evaluated enrolment requirement as `detail`, and the calendar's `notes`.

**`RowResult`**: one evaluated completion row: its `status`, whether it's `applicable` to the student, a `reason`, the evaluated requirement as `detail`, and the course codes it `claimed`.

**`CompletionResult`**: a program's or degree's evaluated completion requirements: a `RowResult` for every row, and an `overall` status.

**`ProgramProgress`**: one program's `EnrolmentResult` and `CompletionResult`.

**`DegreeProgress`**: a degree's `CompletionResult`, and the status and reason of its program combination.
- Methods: getters, `getOverall()`

### Plans

**`Plan`**: one of the student's named plans. It's the only mutable entity. Change it only through its methods.
- Variables: `id`, `name`, `degree`, `programs` (a list of `ProgramSelection`), `terms` (sorted), `courses` (a list of `PlannedCourse`), `transferCredits` (a list of `TransferCredit`)
- Methods: `addTerm`, `addCourse`, `moveCourse`, `replaceCourse`, `removeCourse`, `coursesIn(AcademicTerm term)`, `copy()`. A plan enforces only structural rules, such as every course's terms being in the plan. Requirement problems are warnings from evaluation.

**`PlannedCourse`**: a course placed in a plan.
- Variables: `id` (identifies the entry, because a retake puts the same code in a plan twice), `code`, `placement`, `crNcr`, `grade` (a `CourseGrade`), `timetable` (a `TimetableChoice`)

**`ProgramSelection`**: a program on a plan.
- Variables: `code`, `status` (`ENROLLED` or `INTENDED`)

**`TransferCredit`**: credit from another institution. A specific credit, like `MAT135H1`, counts as taken. An unspecified one, like `MAT1**`, counts toward total credits. A requirement it could meet is Review, because UofT counts it only with the department's permission.
- Variables: `code`, `weight`

**`Placement`**: where a course sits in the plan.
- Variables: `period` (Fall-Winter or Summer), `year`, `section` (`F`, `S`, or `Y`)
- Methods: `startTerm()`, `endTerm()`, `terms()`, `occupies(AcademicTerm term)`, `academicYear()`

**`AcademicTerm`**: a season and a year, like Winter 2027.
- Variables: `season`, `year`
- Methods: `compareTo` (implements `Comparable`, so terms sort in time order)

### Grades

**`CourseGrade`**: the grade for one planned course.
- Variables: `finalGrade` (empty until recorded), `assessments`
- Methods: `getFinalGrade()`, `currentAverage()` (the predicted grade), `guaranteedMinimum()`, `neededOnRemaining(double target)`. There's no method that returns "the grade" without saying which kind, so a predicted grade can't be used where a final one is required.

**`Assessment`**: one graded piece of work.
- Variables: `name`, `weight` (percent of the final grade), `score` (empty until graded)

**`LetterGrade`**: an enum of UofT's grade scale, with each grade's minimum percent and grade points.
- Methods: `fromPercent(int percent)`

**`GpaCalculator`**: calculates a plan's GPAs from final grades, following the FAS calendar.
- Methods: `cgpa(Plan plan)`, `sgpa(Plan plan, AcademicTerm term)`, `cgpaBefore(Plan plan, AcademicTerm term)`, `projectedCgpa(Plan plan)`. GPAs exclude CR/NCR courses, transfer credits, and repeated attempts marked Extra.

**`CreditSummary`**: a plan's credits, split into completed, transfer, failed, in progress, awaiting a grade, and planned.
- Methods: `of(Plan plan, CreditWeights weights, AcademicTerm current)`, `getCompleted()` (the total credits completed in Use Case 9)

### Timetable

**`CourseOffering`**: one course's sections in one placement, from the Timetable Builder.
- Variables: `courseCode`, `placement`, `activities`

**`Activity`**: one lecture, tutorial, or practical section, like `LEC0101`.
- Variables: `code`, `type` (`LEC`, `TUT`, `PRA`), `meetings`, `instructors`

**`MeetingTime`**: one weekly meeting in one term.
- Variables: `term`, `day`, `start`, `end`, `location` (a `Location`)

**`Location`**: where a meeting takes place: a building and room, like `BA 1130`, and a link to the building on the UofT campus map.

**`TimetableChoice`**: the section the student chose for each activity type, like `LEC0101` and `TUT0201`.

**`Timetable`**: a plan's chosen sections.
- Methods: `meetingsIn(AcademicTerm term)`, `conflicts()`, `missingChoices()`, `staleChoices()`

---

## API Usage

### dgx-backend

**Documentation:** [github.com/kam-eeel/dgx-backend](https://github.com/kam-eeel/dgx-backend)

**How it's used:**
- Our own backend, which scrapes every course and program in the FAS academic calendar, parses their requirements into JSON requirement trees, and stores them in SQLite. It refreshes daily.
- In Use Case 1, the app downloads the whole database with `GET /db` and saves it as `data/dgx.db`. On later launches, it sends `If-Modified-Since` with the saved file's timestamp. On `304 Not Modified`, it keeps its copy. On `200 OK`, it downloads to a temporary file, and replaces the saved copy only if the new file loads and has the expected schema version. On `429 Too Many Requests`, it waits for `Retry-After` and retries once.
- **Called successfully:** yes. The app calls it on every launch.

### UofT Timetable Builder (EASI)

**Documentation:** [https://apis.io/apis/university-of-toronto/university-of-toronto-courses-api/](https://apis.io/apis/university-of-toronto/university-of-toronto-courses-api/)

**How it's used:**
- dgx-backend calls it daily to record which sections (`F`, `S`, `Y`) each course is offered in this year. The app uses those to mark a course Not Met when it's placed in a term it isn't offered in (Use Case 8).
- The app calls it directly to get each course's lecture, tutorial, and practical sections and meeting times for the timetable (Use Case 11).
- **Called successfully:** yes. The app calls it directly in Use Case 11, and dgx-backend calls it daily.

### Course evaluations

**Documentation:** [github.com/kam-eeel/dgx-backend](https://github.com/kam-eeel/dgx-backend)

**How it's used:** Shows past evaluation results for a course (Use Case 4). The data comes from course-evals.utoronto.ca through dgx-backend's `GET /db`, in the `course_evals` and `eval_items` tables, which Use Case 1 downloads to `data/dgx.db`. The app reads those tables locally, so it makes no extra network call.

**Called successfully:** yes, through dgx-backend's `GET /db` in Use Case 1.

---

## Design Diagrams

PlantUML sources are in [`docs/diagrams/plantuml`](docs/diagrams/plantuml).

### UML Class Diagrams

#### Clean Architecture

<details>
<summary>Show diagram</summary>

![Clean Architecture overview of dgx](docs/diagrams/images/architecture.png)

</details>

#### Use Case 1: Sync Catalog

<details>
<summary>Show diagram</summary>

![Use Case 1 class diagram](docs/diagrams/images/uc1-sync-catalog-class.png)

</details>

#### Use Case 2: Search Courses

<details>
<summary>Show diagram</summary>

![Use Case 2 search Courses class diagram](docs/diagrams/images/uc2-search-courses-class.png)

</details>

#### Use Case 2: Search Programs

<details>
<summary>Show diagram</summary>

![Use Case 2 search Programs class diagram](docs/diagrams/images/uc2-search-programs-class.png)

</details>

#### Use Case 3: View Course Details

<details>
<summary>Show diagram</summary>

_Not added yet._

<!-- ![Use Case 3 class diagram](docs/diagrams/images/uc3-view-course-details-class.png) -->

</details>

#### Use Case 4: View Course Evaluations

<details>
<summary>Show diagram</summary>

_Not added yet._

<!-- ![Use Case 4 class diagram](docs/diagrams/images/uc4-view-course-evaluations-class.png) -->

</details>

#### Use Case 5: Edit a Plan

<details>
<summary>See details</summary>

> <details>
> <summary>Add a term</summary>
>
> ![Add a term — class diagram](docs/diagrams/images/uc5-add-term-class.png)
>
> </details>
>
> <details>
> <summary>Remove a term</summary>
>
> ![Remove a term — class diagram](docs/diagrams/images/uc5-remove-term-class.png)
>
> </details>
>
> <details>
> <summary>Add a course</summary>
>
> ![Add a course — class diagram](docs/diagrams/images/uc5-add-course-class.png)
>
> </details>
>
> <details>
> <summary>Move a course</summary>
>
> ![Move a course — class diagram](docs/diagrams/images/uc5-move-course-class.png)
>
> </details>
>
> <details>
> <summary>Remove a course</summary>
>
> ![Remove a course — class diagram](docs/diagrams/images/uc5-remove-course-class.png)
>
> </details>
>
> <details>
> <summary>Add a program</summary>
>
> ![Add a program — class diagram](docs/diagrams/images/uc5-add-program-class.png)
>
> </details>
>
> <details>
> <summary>Change a program status</summary>
>
> ![Change a program status — class diagram](docs/diagrams/images/uc5-change-program-status-class.png)
>
> </details>
>
> <details>
> <summary>Remove a program</summary>
>
> ![Remove a program — class diagram](docs/diagrams/images/uc5-remove-program-class.png)
>
> </details>

</details>

#### Use Case 6: Manage Plans

<details>
<summary>See details</summary>

> <details>
> <summary>List saved plans</summary>
>
> ![List saved plans — class diagram](docs/diagrams/images/uc6-list-plans-class.png)
>
> </details>
>
> <details>
> <summary>Open a plan</summary>
>
> ![Open a plan — class diagram](docs/diagrams/images/uc6-open-plan-class.png)
>
> </details>
>
> <details>
> <summary>Create a plan</summary>
>
> ![Create a plan — class diagram](docs/diagrams/images/uc6-create-plan-class.png)
>
> </details>
>
> <details>
> <summary>Duplicate a plan</summary>
>
> ![Duplicate a plan — class diagram](docs/diagrams/images/uc6-duplicate-plan-class.png)
>
> </details>
>
> <details>
> <summary>Rename a plan</summary>
>
> ![Rename a plan — class diagram](docs/diagrams/images/uc6-rename-plan-class.png)
>
> </details>
>
> <details>
> <summary>Delete a plan</summary>
>
> ![Delete a plan — class diagram](docs/diagrams/images/uc6-delete-plan-class.png)
>
> </details>

</details>

#### Use Case 7: Import and Export Plans

<details>
<summary>Show diagram</summary>

![Use Case 7 class diagram](docs/diagrams/images/uc7-import-export-plans-class.png)

</details>

#### Use Case 8: Check Eligibility

<details>
<summary>Show diagram</summary>

![Use Case 8 class diagram](docs/diagrams/images/uc8-check-eligibility-class.png)

</details>

#### Use Case 9: Record Grades and Calculate CGPA

<details>
<summary>Show diagram</summary>

![Use Case 9 class diagram](docs/diagrams/images/uc9-record-grades-class.png)

</details>

#### Use Case 10: Check Graduation Eligibility

<details>
<summary>Show diagram</summary>

![Use Case 10 class diagram](docs/diagrams/images/uc10-check-graduation-class.png)

</details>

#### Use Case 11: Build Timetable

<details>
<summary>Show diagram</summary>

![Use Case 11 class diagram](docs/diagrams/images/uc11-build-timetable-class.png)

</details>

### Sequence Diagrams

#### Use Case 1: Sync Catalog

<details>
<summary>Show diagram</summary>

![Use Case 1 sequence diagram](docs/diagrams/images/uc1-sync-catalog-sequence.png)

</details>

#### Use Case 2: Search Courses

<details>
<summary>Show diagram</summary>

![Use Case 2 search Courses sequence diagram](docs/diagrams/images/uc2-search-courses-sequence.png)

</details>

#### Use Case 3: View Course Details

<details>
<summary>Show diagram</summary>

_Not added yet._

<!-- ![Use Case 3 sequence diagram](docs/diagrams/images/uc3-view-course-details-sequence.png) -->

</details>

#### Use Case 4: View Course Evaluations

<details>
<summary>Show diagram</summary>

_Not added yet._

<!-- ![Use Case 4 sequence diagram](docs/diagrams/images/uc4-view-course-evaluations-sequence.png) -->

</details>

#### Use Case 5: Edit a Plan

<details>
<summary>See details</summary>

> <details>
> <summary>Add a term</summary>
>
> ![Add a term — sequence diagram](docs/diagrams/images/uc5-add-term-sequence.png)
>
> </details>
>
> <details>
> <summary>Remove a term</summary>
>
> ![Remove a term — sequence diagram](docs/diagrams/images/uc5-remove-term-sequence.png)
>
> </details>
>
> <details>
> <summary>Add a course</summary>
>
> ![Add a course — sequence diagram](docs/diagrams/images/uc5-add-course-sequence.png)
>
> </details>
>
> <details>
> <summary>Move a course</summary>
>
> ![Move a course — sequence diagram](docs/diagrams/images/uc5-move-course-sequence.png)
>
> </details>
>
> <details>
> <summary>Remove a course</summary>
>
> ![Remove a course — sequence diagram](docs/diagrams/images/uc5-remove-course-sequence.png)
>
> </details>
>
> <details>
> <summary>Add a program</summary>
>
> ![Add a program — sequence diagram](docs/diagrams/images/uc5-add-program-sequence.png)
>
> </details>
>
> <details>
> <summary>Change a program status</summary>
>
> ![Change a program status — sequence diagram](docs/diagrams/images/uc5-change-program-status-sequence.png)
>
> </details>
>
> <details>
> <summary>Remove a program</summary>
>
> ![Remove a program — sequence diagram](docs/diagrams/images/uc5-remove-program-sequence.png)
>
> </details>

</details>

#### Use Case 6: Manage Plans

<details>
<summary>See details</summary>

> <details>
> <summary>List saved plans</summary>
>
> ![List saved plans — sequence diagram](docs/diagrams/images/uc6-list-plans-sequence.png)
>
> </details>
>
> <details>
> <summary>Open a plan</summary>
>
> ![Open a plan — sequence diagram](docs/diagrams/images/uc6-open-plan-sequence.png)
>
> </details>
>
> <details>
> <summary>Create a plan</summary>
>
> ![Create a plan — sequence diagram](docs/diagrams/images/uc6-create-plan-sequence.png)
>
> </details>
>
> <details>
> <summary>Duplicate a plan</summary>
>
> ![Duplicate a plan — sequence diagram](docs/diagrams/images/uc6-duplicate-plan-sequence.png)
>
> </details>
>
> <details>
> <summary>Rename a plan</summary>
>
> ![Rename a plan — sequence diagram](docs/diagrams/images/uc6-rename-plan-sequence.png)
>
> </details>
>
> <details>
> <summary>Delete a plan</summary>
>
> ![Delete a plan — sequence diagram](docs/diagrams/images/uc6-delete-plan-sequence.png)
>
> </details>

</details>

#### Use Case 7: Import and Export Plans

<details>
<summary>Show diagram</summary>

![Use Case 7 sequence diagram](docs/diagrams/images/uc7-import-export-plans-sequence.png)

</details>

#### Use Case 8: Check Eligibility

<details>
<summary>Show diagram</summary>

![Use Case 8 sequence diagram](docs/diagrams/images/uc8-check-eligibility-sequence.png)

</details>

#### Use Case 9: Record Grades and Calculate CGPA

<details>
<summary>Show diagram</summary>

![Use Case 9 sequence diagram](docs/diagrams/images/uc9-record-grades-sequence.png)

</details>

#### Use Case 10: Check Graduation Eligibility

<details>
<summary>Show diagram</summary>

![Use Case 10 sequence diagram](docs/diagrams/images/uc10-check-graduation-sequence.png)

</details>

#### Use Case 11: Build Timetable

<details>
<summary>Show diagram</summary>

![Use Case 11 sequence diagram](docs/diagrams/images/uc11-build-timetable-sequence.png)

</details>

---

## How to Run

**Requirements:** Java 11 (Temurin 11) and Maven.

1. Clone the repo:
   ```sh
   git clone https://github.com/williamle22/team-project.git
   cd team-project
   ```
2. Run the tests:
   ```sh
   mvn test
   ```
   This also writes a coverage report to `target/site/jacoco/index.html`. To run the same check as CI, run `mvn verify`, which fails if `entity` or `use_case` has less than 100% line or branch coverage.

   If you save a copy of the catalog at `data/dgx.db`, `SqliteCatalogLoaderTest` also checks that every row of the real catalog loads. Otherwise, JUnit skips that test.
3. Run `app.Main` from IntelliJ.

The first launch needs an internet connection to download the catalog, which is saved to `data/dgx.db` in the folder the app runs from (the repo root when run from IntelliJ). The `data/` folder is in `.gitignore`. After that, the app works offline.

To use a different server or data folder, pass system properties to the JVM. In IntelliJ, add them in the run configuration's **VM options** field. `-Ddgx.url=http://localhost:8080` points the app at another dgx-backend server, and `-Ddgx.data=/some/folder` stores the catalog cache and plans there instead of in `data/`.

### Checkstyle

Every Maven build checks `src/main/java` against Google Java Style, using `checkstyle/google_checks.xml`. It's the course's copy of Checkstyle 10.26.1's `google_checks.xml`, with three changes to match this project: 4-space indents, 120-character lines, and underscores in package names, such as `use_case`. The build lists each violation as a warning, but doesn't fail.

- To check without building, run `mvn validate`. The full report is in `target/checkstyle-result.xml`.
- To see violations as you type in IntelliJ, install the **CheckStyle-IDEA** plugin. In **Settings > Tools > Checkstyle**, set the Checkstyle version to 10.26.1, add `checkstyle/google_checks.xml` as a configuration file, and make it active.

---

## Notes

- The app covers the Faculty of Arts & Science calendar for one academic year. dgx-backend rebuilds the course and program data daily.
- The app can't check requirements that need human judgment, such as instructor permission. It marks them Review, so the student knows to confirm them with the department.
- The app doesn't model a transfer credit granted with an exclusion, such as `ECO1**` excluding ECO101H1. Use Case 8 can mark a course Met even though one of the student's transfer credits excludes it.
