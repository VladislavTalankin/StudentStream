package org.flamingpie;

import java.util.*;
import java.util.stream.Stream;

import static java.util.stream.Collectors.*;

public class Main {

    private static class Student {
        private String name;
        private Map<String, Integer> grades;

        public Student(String name, Map<String, Integer> grades) {
            this.name = name;
            this.grades = grades;
        }

        public Map<String, Integer> getGrades() {
            return grades;
        }
    }

    public static void main(String[] args) {
        List<Student> students = Arrays.asList(
                new Student("Student1", Map.of("Math", 90, "Physics", 85)),
                new Student("Student2", Map.of("Math", 95, "Physics", 88)),
                new Student("Student3", Map.of("Math", 88, "Chemistry", 92)),
                new Student("Student4", Map.of("Physics", 78, "Chemistry", 85)),
                new Student("Student5", null)
        );

        /*
         * Можно описать решение как декларативно, описывая по шагам каждое действие с потоком, а можно более компактно и производительнее через лямбду
         */

        students.parallelStream() // Декларативный стиль, оперируя лишь method reference, но это конечно overkill
                .map(Student::getGrades)
                .filter(Objects::nonNull)
                .map(Map::entrySet)
                .flatMap(Collection::stream)
                .collect(groupingByConcurrent(Map.Entry::getKey, averagingInt(Map.Entry::getValue)))
                .entrySet()
                .forEach(System.out::println);

        System.out.println();

        students.parallelStream() // Более простой, просто передав тернарную функцию в лямбда-выражении, тем более этот вариант производительнее
                .flatMap(student -> student.getGrades() != null ? student.getGrades().entrySet().stream() : Stream.empty())
                .collect(groupingByConcurrent(Map.Entry::getKey, averagingInt(Map.Entry::getValue)))
                .entrySet()
                .forEach(System.out::println);
    }
}