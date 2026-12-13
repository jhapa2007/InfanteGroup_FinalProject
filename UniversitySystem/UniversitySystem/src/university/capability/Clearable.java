package university.capability;

import university.common.ClearanceStatus;

public interface Clearable {
    ClearanceStatus evaluateClearance();

    boolean isCleared();
}
