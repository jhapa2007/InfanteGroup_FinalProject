import java.util.ArrayList;
import java.util.List;

import university.capability.Billable;
import university.capability.Clearable;
import university.capability.DiscountEligible;
import university.capability.Enrollable;
import university.capability.GrantRecipient;
import university.capability.StipendEarner;
import university.exception.UniversityException;
import university.model.ExternalAuditor;
import university.model.GraduateStudent;
import university.model.InternationalExchangeStudent;
import university.model.RegularUndergrad;
import university.model.TeachingAssistant;
import university.model.UniversityMember;

// quick checks for the model classes, run it and it should say FAILED 0
public class ModelSmokeTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        RegularUndergrad maria = new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology");
        GraduateStudent juan = new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems");
        InternationalExchangeStudent kenji = new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", "active");
        TeachingAssistant elena = new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming");
        ExternalAuditor carlos = new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech");

        List<UniversityMember> db = new ArrayList<UniversityMember>();
        db.add(maria); db.add(juan); db.add(kenji); db.add(elena); db.add(carlos);
        for (int i = 0; i < db.size(); i++) {
            System.out.println(i + ": " + db.get(i).getSummaryLine());
        }

        maria.enrollCourse("IT202", 3);
        maria.enrollCourse("IT203", 5);
        check("undergrad units", maria.getTotalUnits() == 8);
        maria.dropCourse("it203");
        check("drop subtracts real units (5)", maria.getTotalUnits() == 3);
        expectFail("prefix no longer drops", () -> maria.dropCourse("IT2"));
        expectFail("duplicate course", () -> maria.enrollCourse("IT202", 3));
        expectFail("unit cap 24", () -> maria.enrollCourse("BIG", 22));
        expectFail("zero units", () -> maria.enrollCourse("X", 0));
        check("assess 3u*1500+4500", maria.assessFees() == 9000.0);
        maria.applyDiscountRate(0.20);
        check("20% discount", maria.assessFees() == 7200.0);
        expectFail("bad rate", () -> maria.applyDiscountRate(20));
        maria.processPayment(2000);
        check("payment kept after re-assess", maria.assessFees() == 5200.0);
        expectFail("overpay", () -> maria.processPayment(99999));
        expectFail("negative pay", () -> maria.processPayment(-5));
        check("hold while owing", !maria.evaluateClearance().isCleared());
        maria.processPayment(5200);
        check("cleared at zero", maria.evaluateClearance().isCleared());
        maria.enrollCourse("IT301", 3);
        check("stale after enroll -> hold", !maria.evaluateClearance().isCleared());

        juan.enrollCourse("CS501", 6);
        expectFail("grad cap 12", () -> juan.enrollCourse("CS502", 7));
        check("grad gross 6*2800+6000", juan.assessFees() == 22800.0);
        juan.applyResearchGrant(50000);
        check("grant capped, balance 0", juan.assessFees() == 0.0);
        check("grad cleared", juan.evaluateClearance().isCleared());
        expectFail("negative grant", () -> juan.applyResearchGrant(-1));

        kenji.enrollCourse("JP101", 3);
        check("exchange fees 12500", kenji.assessFees() == 12500.0);
        kenji.applyDiscountRate(0.5);
        check("MOU 50% of surcharge", kenji.assessFees() == 8750.0);
        kenji.applyDiscountRate(0.5);
        check("MOU not stacked", kenji.assessFees() == 8750.0);
        kenji.processPayment(8750);
        kenji.setVisaStatus(university.common.VisaStatus.EXPIRED);
        check("expired visa holds clearance", !kenji.evaluateClearance().isCleared());
        expectFail("expired visa blocks enroll", () -> kenji.enrollCourse("JP102", 3));
        kenji.dropCourse("JP101");
        check("exchange drop updates units", kenji.getTotalUnits() == 0);
        expectFail("bad visa text", () -> new InternationalExchangeStudent("x", "y", "z", "pending"));

        elena.enrollCourse("CS601", 3);
        check("TA tuition fully offset", elena.assessFees() == 0.0);
        check("TA net payout 18000-14400", elena.getNetStipendPayout() == 3600.0);
        elena.raiseStipend(0.10);
        check("TA raise 10%", Math.abs(elena.getMonthlyStipend() - 19800.0) < 1e-9);
        elena.enrollCourse("CS602", 6);
        check("TA owes after more units", elena.assessFees() == 31200.0 - 19800.0);
        check("TA payout 0", elena.getNetStipendPayout() == 0.0);

        carlos.enrollCourse("IT101", 3);
        carlos.enrollCourse("IT102", 99);
        check("auditor no credit units", carlos.getTotalUnits() == 0);
        check("auditor 2 x 2000", carlos.assessFees() == 4000.0);
        carlos.applyDiscountRate(0.25);
        check("auditor 25% off", carlos.assessFees() == 3000.0);
        check("pass suspended", carlos.evaluateClearance().getMessage().contains("SUSPENDED"));

        expectFail("blank name", () -> new RegularUndergrad("1", "  ", "BSIT"));

        int discountable = 0, grants = 0, stipends = 0;
        for (UniversityMember m : db) {
            check(m.getRoleTag() + " is Enrollable/Billable/Clearable",
                    m instanceof Enrollable && m instanceof Billable && m instanceof Clearable);
            if (m instanceof DiscountEligible) discountable++;
            if (m instanceof GrantRecipient) grants++;
            if (m instanceof StipendEarner) stipends++;
        }
        check("3 discount, 1 grant, 1 stipend", discountable == 3 && grants == 1 && stipends == 1);

        System.out.println();
        for (UniversityMember m : db) {
            System.out.println(m.issueRecord());
            System.out.println(((Clearable) m).evaluateClearance());
            System.out.println();
        }
        System.out.println("PASSED " + passed + ", FAILED " + failed);
        if (failed > 0) System.exit(1);
    }

    private static void check(String name, boolean ok) {
        if (ok) passed++; else { failed++; System.out.println("FAIL: " + name); }
    }

    private static void expectFail(String name, Runnable r) {
        try {
            r.run();
            failed++;
            System.out.println("FAIL (no exception): " + name);
        } catch (UniversityException e) {
            passed++;
        }
    }
}
