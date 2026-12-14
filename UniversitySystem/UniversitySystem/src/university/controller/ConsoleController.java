package university.controller;

import java.util.List;

import university.capability.DiscountEligible;
import university.capability.GrantRecipient;
import university.capability.StipendEarner;
import university.common.ClearanceStatus;
import university.common.Course;
import university.common.Money;
import university.common.VisaStatus;
import university.exception.UniversityException;
import university.exception.ValidationException;
import university.model.Enrollee;
import university.model.ExternalAuditor;
import university.model.GraduateStudent;
import university.model.InternationalExchangeStudent;
import university.model.RegularUndergrad;
import university.model.TeachingAssistant;
import university.service.RecordService;

// the menu - each option has its own method below
public class ConsoleController {
    private final RecordService service;
    private final ConsoleInput input;

    public ConsoleController(RecordService service, ConsoleInput input) {
        this.service = service;
        this.input = input;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            try {
                String choice = input.readLine("Select option: ");
                running = handle(choice);
            } catch (ConsoleInput.EndOfInputException e) {
                running = false;
            // any rule error just prints and goes back to the menu
            } catch (UniversityException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
        System.out.println("Shutting down University System...");
    }

    private boolean handle(String choice) {

		switch(choice){
			case "1":
				listRecords(); 
				break;

			case "2":
				registerPerson();
				break;

			case "3":
				enrollCourse();
				break;

			case "4":
				assessAndApplyGrant();
				break;

			case "5":
				processPayment();
				break;

			case "6":
				viewRecordAndClearance();
				break;

			case "7":
				specialUpdate();
				break;

			case "8":
				dropCourse();
				break;

			case "0":
				return  false;

			default:
				System.out.println("Invalid option.");
		}
        return true;
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=======================================================");
        System.out.println("       UNIVERSITY ENROLLMENT & BILLING SYSTEM          ");
        System.out.println("=======================================================");
        System.out.println("1. List All Registered Records");
        System.out.println("2. Register New Person");
        System.out.println("3. Enroll Course");
        System.out.println("4. Assess Tuition / Billing & Apply Grant");
        System.out.println("5. Process Payment");
        System.out.println("6. View Official Record & Check Clearance");
        System.out.println("7. Special Administrative Update");
        System.out.println("8. Drop Course");
        System.out.println("0. Exit System");
    }

    // option 1
    private void listRecords() {
        List<Enrollee> records = service.getAll();
        if (records.isEmpty()) {
            System.out.println("[INFO] No records yet.");
            return;
        }
        for (int i = 0; i < records.size(); i++) {
            System.out.println(i + ": " + records.get(i).getSummaryLine());
        }
    }

    // option 2
    private void registerPerson() {
        String type = input.readLine("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ");
        if (!type.matches("[1-5]")) {
            System.out.println("[ERROR] Unknown type.");
            return;
        }
        String id = input.readLine("Enter ID: ");
        String name = input.readLine("Enter Full Name: ");

        Enrollee person;

		switch(type){
			case "1":
				person = new RegularUndergrad(id, name, input.readLine("Enter Degree Program: "));
				break;

			case "2":
				person = new GraduateStudent(id, name, input.readLine("Enter Thesis Topic: "));
				break;

			case "3": {
				String uni = input.readLine("Enter Home University: ");
            	VisaStatus visa = VisaStatus.fromText(input.readLine("Enter Visa Status (ACTIVE/EXPIRED): "));
            	person = new InternationalExchangeStudent(id, name, uni, visa);
				break;
			}

			case "4":
				person = new TeachingAssistant(id, name, input.readLine("Enter Assigned Course to Assist: "));
				break;
			
			default:
				person = new ExternalAuditor(id, name, input.readLine("Enter External Organization: "));
		}

        // throws if the ID is already used
        service.register(person);
        System.out.println(person.getRegistrationMessage());
        System.out.println("[INFO] Saved at index " + (service.size() - 1) + ".");
    }

    // option 3
    private void enrollCourse() {
        Enrollee entity = selectRecord();
        String code = input.readLine("Course Code (e.g., IT202): ");
        int units;
        if (entity instanceof ExternalAuditor) {
            // auditors don't get credit units
            units = 0;
        } else {
            units = input.readInt("Units: ");
        }
        entity.enrollCourse(code, units);
        System.out.println("[ENROLL] Added " + code.toUpperCase() + " to " + entity.getFullName() + ". Total units: " + entity.getTotalUnits());
    }

    // option 8
    private void dropCourse() {
        Enrollee entity = selectRecord();
        if (entity.getCourses().isEmpty()) {
            System.out.println("[WARN] " + entity.getFullName() + " has no courses to drop.");
            return;
        }
        System.out.println("Current courses: " + entity.getCourses());
        Course removed = entity.dropCourse(input.readLine("Course Code to drop: "));
        System.out.println("[DROP] Dropped " + removed + " for " + entity.getFullName() + ". Total units: " + entity.getTotalUnits());
    }

    // option 4
    private void assessAndApplyGrant() {
        Enrollee entity = selectRecord();
        double due = entity.assessFees();
        System.out.println("[ASSESSMENT] Gross: " + Money.format(entity.getGrossCharges())
                + " | Amount Due: " + Money.format(due));
        if (!input.readYesNo("Apply Grant/Discount? (y/n): ")) {
            return;
        }

        // check what the person can do before asking for a value
        if (entity instanceof DiscountEligible) {
            double rate = input.readDouble("Enter discount rate (e.g., 0.20 for 20%): ");
            ((DiscountEligible) entity).applyDiscountRate(rate);
            System.out.println("[GRANT] Discount rate set to " + Math.round(rate * 100) + "%.");
			
        } else if (entity instanceof GrantRecipient) {
            double amount = input.readDouble("Enter flat research grant in PHP: ");
            ((GrantRecipient) entity).applyResearchGrant(amount);
            System.out.println("[GRANT] Research grant of " + Money.format(amount) + " recorded.");

        } else if (entity instanceof StipendEarner) {
            StipendEarner ta = (StipendEarner) entity;
            double rate = input.readDouble("Enter stipend raise rate (e.g., 0.10 for 10%): ");
            ta.raiseStipend(rate);
            System.out.println("[PAYROLL] Monthly stipend is now " + Money.format(ta.getMonthlyStipend()) + ".");

        } else {
            System.out.println("[INFO] This record type has no grant or discount.");
            return;
        }

        System.out.println("[ASSESSMENT] Updated Amount Due: " + Money.format(entity.assessFees()));
        if (entity instanceof StipendEarner) {
            System.out.println("[PAYROLL] Net stipend payout: "
                    + Money.format(((StipendEarner) entity).getNetStipendPayout()));
        }
    }

    // option 5
    private void processPayment() {
        Enrollee entity = selectRecord();
        System.out.println("[BILLING] Outstanding balance: " + Money.format(entity.getBalance()));
        double amount = input.readDouble("Enter Payment Amount (PHP): ");
        entity.processPayment(amount);
        System.out.println("[BILLING] Payment of " + Money.format(amount) + " received from "
                + entity.getFullName() + ". Remaining balance: " + Money.format(entity.getBalance()));
    }

    // option 6
    private void viewRecordAndClearance() {
        Enrollee entity = selectRecord();
        System.out.println(entity.issueRecord());
        ClearanceStatus status = entity.evaluateClearance();
        System.out.println(status);
    }

    // option 7 - always check the type first so it never crashes
    private void specialUpdate() {
        Enrollee target = selectRecord();
        System.out.println("1. Update Thesis Topic (Grad Only)");
        System.out.println("2. Update Visa Status (Exchange Only)");
        System.out.println("3. Update Stipend Amount (TA Only)");
        String sub = input.readLine("Select: ");

		switch(sub){
			case "1": {
				if (target instanceof GraduateStudent) {
					GraduateStudent grad = (GraduateStudent) target;
					grad.setThesisTopic(input.readLine("New Thesis Topic: "));
					System.out.println("Updated successfully.");
            	} else {
                	printWrongType(target, "a graduate student");
            	}
				break;
			}

			case "2": {
				if (target instanceof InternationalExchangeStudent) {
					InternationalExchangeStudent ex = (InternationalExchangeStudent) target;
					ex.setVisaStatus(VisaStatus.fromText(input.readLine("New Visa Status (ACTIVE/EXPIRED): ")));
					System.out.println("Updated successfully. Visa is now " + ex.getVisaStatus() + ".");
            	} else {
                	printWrongType(target, "an exchange student");
            	}
				break;
			}

			case "3": {
				if (target instanceof StipendEarner) {
					StipendEarner ta = (StipendEarner) target;
					ta.setMonthlyStipend(input.readDouble("New Monthly Stipend: "));
					System.out.println("Updated successfully. Stipend is now " + Money.format(ta.getMonthlyStipend()) + ".");
            	} else {
                	printWrongType(target, "a teaching assistant");
            	}
				break;
			}

			default:
				System.out.println("Invalid option.");
				break;

		}


    }

    private void printWrongType(Enrollee target, String expected) {
        System.out.println("[ERROR] " + target.getFullName() + " is " + target.getRoleTag()
                + ", not " + expected + ". Nothing was changed.");
    }

    // asks for an index, service checks if it's valid
    private Enrollee selectRecord() {
        if (service.isEmpty()) {
            throw new ValidationException("No records yet. Register a person first.");
        }
        int index = input.readInt("Enter Record Index (0 to " + (service.size() - 1) + "): ");
        return service.getByIndex(index);
    }
}
