package com.example.employeesearch;

import java.util.List;

public final class EmployeeDataset {

    private EmployeeDataset() {
    }

    public static List<Employee> sampleEmployees() {
        return List.of(
                new Employee(1, "Aarav Sharma", "Engineering", "Senior Software Engineer",
                        List.of("Java", "Spring Boot", "Microservices", "Kafka", "Docker")),
                new Employee(2, "Priya Patel", "Engineering", "Frontend Developer",
                        List.of("JavaScript", "React", "TypeScript", "CSS", "Accessibility")),
                new Employee(3, "Rahul Verma", "Data Science", "Machine Learning Engineer",
                        List.of("Python", "PyTorch", "NLP", "Embeddings", "MLOps")),
                new Employee(4, "Sneha Kulkarni", "Data Science", "Data Analyst",
                        List.of("SQL", "Tableau", "Python", "Statistics", "Excel")),
                new Employee(5, "Vikram Singh", "DevOps", "DevOps Engineer",
                        List.of("Kubernetes", "Terraform", "AWS", "CI/CD", "Linux")),
                new Employee(6, "Ananya Iyer", "Human Resources", "HR Manager",
                        List.of("Recruitment", "Employee Relations", "Onboarding", "Payroll")),
                new Employee(7, "Karan Mehta", "Finance", "Financial Analyst",
                        List.of("Accounting", "Financial Modeling", "SAP", "Budgeting")),
                new Employee(8, "Divya Nair", "Engineering", "QA Engineer",
                        List.of("Selenium", "Test Automation", "Java", "API Testing", "JIRA")),
                new Employee(9, "Arjun Reddy", "Security", "Security Engineer",
                        List.of("Penetration Testing", "Network Security", "SIEM", "Cryptography")),
                new Employee(10, "Meera Joshi", "Marketing", "Digital Marketing Specialist",
                        List.of("SEO", "Content Marketing", "Google Analytics", "Social Media")),
                new Employee(11, "Rohan Gupta", "Engineering", "Backend Developer",
                        List.of("Python", "Django", "PostgreSQL", "Redis", "REST APIs")),
                new Employee(12, "Ishita Bose", "Product", "Product Manager",
                        List.of("Roadmap Planning", "Agile", "User Research", "Stakeholder Management")));
    }
}
