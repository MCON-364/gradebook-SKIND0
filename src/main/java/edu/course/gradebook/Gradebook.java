package edu.course.gradebook;

import java.util.*;

public class Gradebook {
    private final Map<String, List<Integer>> gradesByStudent = new HashMap<>();
    private final Deque<UndoAction> undoStack = new ArrayDeque<>();
    private final LinkedList<String> activityLog = new LinkedList<>();

    // i couldn't figure out to do this in the method. so i created new ones.
    static class UndoAddGrade implements UndoAction {
        private final String studentName;

        UndoAddGrade(String studentName) {
            this.studentName = studentName;
        }

        @Override
        public void undo(Gradebook gb) {
            var grades = gb.findStudentGrades(studentName).get();
            grades.remove(grades.size() - 1);
        }
    }

    static class UndoRemoveStudent implements UndoAction {
        private final String studentName;
        private final List<Integer> savedGrades;

        UndoRemoveStudent(String studentName, List<Integer> savedGrades) {
            this.studentName = studentName;
            this.savedGrades = savedGrades;
        }

        @Override
        public void undo(Gradebook gb) {
            gb.gradesByStudent.put(studentName, savedGrades);
        }
    }

    public Optional<List<Integer>> findStudentGrades(String name) {
        return Optional.ofNullable(gradesByStudent.get(name));
    }

    public boolean addStudent(String name) {
        if (gradesByStudent.containsKey(name)) {
            return false;
        }
        var newGradeList = new ArrayList<Integer>();
        gradesByStudent.put(name, newGradeList);
        activityLog.add("Added student: " + name);
        return true;
    }

    public boolean addGrade(String name, int grade) {
        var gradesOpt = findStudentGrades(name);
        if (gradesOpt.isEmpty()) {
            return false;
        }
        var grades = gradesOpt.get();
        grades.add(grade);

        undoStack.push(new UndoAddGrade(name));
        activityLog.add("Added grade " + grade + " for " + name);
        return true;
    }

    public boolean removeStudent(String name) {
        if(!gradesByStudent.containsKey(name)) {
            return false;
        }
        var saved = new ArrayList<>(gradesByStudent.get(name));
        undoStack.push(new UndoRemoveStudent(name, saved));
        gradesByStudent.remove(name);
        activityLog.add("Removed student: " + name);
        return true;
    }

    public Optional<Double> averageFor(String name) {
        var gradesOpt = findStudentGrades(name);
        if  (gradesOpt.isEmpty()) {
            return Optional.empty();
        }
        var grades = gradesOpt.get();
        if (grades.isEmpty()){
            return Optional.empty();
        }
        var sum = 0;
        for (var grade : grades) {
            sum += grade;
        }
        var average = (double) sum / grades.size();
        return Optional.of(average);
    }

    public Optional<String> letterGradeFor(String name) {
        var avgOpt = averageFor(name);
        if (avgOpt.isEmpty()) {
            return Optional.empty();
        }
        var average = avgOpt.get();
        var letter = switch ((int) (double) average / 10) {
            case 10, 9 -> {
                yield "A";
            }
            case 8 -> {
                yield "B";
            }
            case 7 -> {
                yield "C";
            }
            case 6 -> {
                yield "D";
            }
            default -> {
                yield "F";
            }
        };
        return Optional.of(letter);
    }

    public Optional<Double> classAverage() {
        var totalGrades = 0;
        var sum = 0;
        for (var grade : gradesByStudent.values()) {
            for (var grades : grade) {
                sum += grades;
                totalGrades++;
            }
        }
        if (totalGrades == 0) {
            return Optional.empty();
        }
        var average = (double) sum / totalGrades;
        return Optional.of(average);

    }

    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        var action = undoStack.pop();
        action.undo(this);
        activityLog.add("Undone action");
        return true;
    }

    public List<String> recentLog(int maxItems) {
        if(activityLog.isEmpty()) {
            return new ArrayList<>();
        }
        var numberToReturn = Math.min(maxItems, activityLog.size());
        var startIndex = activityLog.size() - numberToReturn;

        return new ArrayList<>(activityLog.subList(startIndex, activityLog.size()));
    }
}
