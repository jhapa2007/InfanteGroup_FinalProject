# University Enrollment & Billing System (ITMC212) – Broncano & Caro

Refactored, multi-package version of `UniversityLegacySystem.java`.
- **Broncano** – model layer: `capability`, `model`, `common`, `exception`
- **Caro** – operations layer: `service`, `controller`, `UniversitySystem` (main)
Pure Java, no external libraries, compiles on Java 8 or newer.

## Folders
```
src/university/capability/  7 interfaces (Enrollable, Billable, Clearable, RecordIssuable,
                            DiscountEligible, GrantRecipient, StipendEarner)
src/university/model/       UniversityMember, Enrollee (abstract) + the 5 entity classes
src/university/common/      Course, CourseLoad, Ledger, FeeSchedule, VisaStatus,
                            ClearanceStatus, Money, Validate
src/university/exception/   UniversityException + Enrollment/Billing/Validation exceptions
src/university/service/     RecordService (record list, unique IDs, index checks)
src/university/controller/  ConsoleController (menu), ConsoleInput (safe number input)
src/university/UniversitySystem.java   main()
test/ModelSmokeTest.java    43 plain-Java checks of the model (no JUnit)
test/demo_input.txt         scripted console session covering every menu option
test/demo_output.txt        output of that session
```

## Compile, run and test
macOS / Linux / Git Bash:
```
javac -d out $(find src test -name "*.java")
java -cp out university.UniversitySystem          # interactive menu
java -cp out ModelSmokeTest                       # model checks
java -cp out university.UniversitySystem < test/demo_input.txt   # scripted demo
```
Windows PowerShell:
```
javac -d out (Get-ChildItem -Recurse -Filter *.java src,test).FullName
java -cp out university.UniversitySystem
java -cp out ModelSmokeTest
Get-Content test\demo_input.txt | java -cp out university.UniversitySystem
```

## Menu
Options 0–7 keep the legacy numbering. **8. Drop Course** is new (the legacy classes had
`dropCourse()` but no menu option for it).

## How the controller uses the model
- The model never prints. Methods return values or throw `UniversityException`.
  Wrap each menu action in `try { ... } catch (UniversityException e) { System.out.println("[ERROR] " + e.getMessage()); }`.
  Also catch `NumberFormatException` around `Integer.parseInt` / `Double.parseDouble`.
- Store records as `List<Enrollee>` (all five types extend `Enrollee`).
- Option 1 (list): `System.out.println(i + ": " + e.getSummaryLine());` – no instanceof chain.
- Option 2 (register): construct the class, then print `getRegistrationMessage()`.
  Exchange: `new InternationalExchangeStudent(id, name, uni, visaText)` (throws if not ACTIVE/EXPIRED).
- Option 3 (enroll/drop): `enrollCourse(code, units)`, `dropCourse(code)`.
- Option 4 (assess + grant): `assessFees()` returns the balance. For the grant step, check the capability:
  - `instanceof DiscountEligible` → ask for a rate (0.20) → `applyDiscountRate(rate)`
  - `instanceof GrantRecipient` → ask for PHP amount → `applyResearchGrant(amount)`
  - `instanceof StipendEarner` → ask for raise rate → `raiseStipend(rate)`
  then call `assessFees()` again.
- Option 5 (payment): `processPayment(amount)`. Fees must be assessed first; overpayment is rejected.
- Option 6 (record + clearance): `System.out.println(e.issueRecord()); System.out.println(e.evaluateClearance());`
- Option 7 (special update): use safe checks, e.g.
  `if (target instanceof GraduateStudent) { ((GraduateStudent) target).setThesisTopic(...); } else { print "not a grad student" }`
  Visa: `setVisaStatus(VisaStatus.fromText(input))`. Stipend: `setMonthlyStipend(amount)`.

## Behavior changes vs. legacy (on purpose – see Section II, Table "Legacy defects")
- Drop subtracts the course's real units; exact code match; no duplicate courses.
- Re-assessing keeps earlier payments; discounts don't stack.
- Clearance needs a current assessment (re-assess after enrolling/dropping or changing a discount).
- TA: tuition and stipend are separate; stipend is an "offset" against tuition, the rest is payroll payout.
