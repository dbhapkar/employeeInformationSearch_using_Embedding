package com.example.employeesearch;

import java.util.List;

public record Employee(
        int id,
        String name,
        String department,
        String designation,
        List<String> skills) {

    public String toSearchableText() {
        return name + " is a " + designation + " in the " + department
                + " department, skilled in " + String.join(", ", skills) + ".";
    }

    @Override
    public String toString() {
        return "Employee{id=%d, name='%s', department='%s', designation='%s', skills=%s}"
                .formatted(id, name, department, designation, skills);
    }
}
