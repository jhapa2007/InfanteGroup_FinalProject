package university.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import university.exception.EnrollmentException;

public final class CourseLoad {
    private final List<Course> courses = new ArrayList<Course>();
    private int totalUnits;

    // no duplicates
    public void add(Course course) {
        if (contains(course.getCode())) {
            throw new EnrollmentException(course.getCode() + " is already in the course load.");
        }
        courses.add(course);
        totalUnits += course.getUnits();
    }

    public Course remove(String courseCode) {
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            if (course.hasCode(courseCode)) {
                courses.remove(i);
                totalUnits -= course.getUnits();
                return course;
            }
        }
        throw new EnrollmentException("Course " + courseCode + " was not found.");
    }

    public boolean contains(String courseCode) {
        for (Course course : courses) {
            if (course.hasCode(courseCode)) {
                return true;
            }
        }
        return false;
    }

    public int getTotalUnits() {
        return totalUnits;
    }

    public int size() {
        return courses.size();
    }

    public List<Course> asList() {
        return Collections.unmodifiableList(courses);
    }

    @Override
    public String toString() {
        return courses.toString();
    }
}
