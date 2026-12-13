package university.capability;

import java.util.List;

import university.common.Course;

public interface Enrollable {
    void enrollCourse(String courseCode, int units);

    Course dropCourse(String courseCode);

    List<Course> getCourses();

    int getTotalUnits();
}
