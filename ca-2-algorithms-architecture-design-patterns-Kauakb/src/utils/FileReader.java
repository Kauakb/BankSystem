package utils;

import model.Employee;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class FileReader {
    public static List<Employee> readEmployeesFromFile(String filename) throws IOException {
        List<Employee> employees = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new java.io.FileReader(filename))) {
            String line;
            boolean firstLine = true; // skip header

            while ((line = reader.readLine()) != null) {
                // skip blank lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                if (firstLine) {
                    firstLine = false;
                    continue; // assume header row
                }

                String[] parts = parseCsvRow(line);
                if (parts == null) {
                    System.err.println("Warning: skipping row with an unclosed CSV quote");
                    continue;
                }

                // Safely extract fields with bounds checks
                String firstName = parts.length > 0 ? parts[0] : "";
                String lastName  = parts.length > 1 ? parts[1] : "";
                String email     = parts.length > 3 ? parts[3] : "";

                // Parse salary safely: default to 0.0 on parse error or missing field
                double salary = 0.0;
                if (parts.length > 4 && !parts[4].isEmpty()) {
                    try {
                        salary = Double.parseDouble(parts[4]);
                    } catch (NumberFormatException nfe) {
                        System.err.println("Warning: malformed salary '" + parts[4] + "' — defaulting to 0.0");
                        salary = 0.0;
                    }
                }

                String department = parts.length > 5 ? parts[5] : "";
                String position   = parts.length > 6 ? parts[6] : ""; // mapped to managerType
                String jobTitle   = parts.length > 7 ? parts[7] : "";
                String company    = parts.length > 8 ? parts[8] : "";

                // Create Employee (ensure this matches your Employee constructor order)
                Employee emp = new Employee(firstName, lastName, email, salary, department, position, jobTitle, company);
                employees.add(emp);
            }

            return employees;

        } catch (FileNotFoundException e) {
            System.err.println("Error: File not found - " + filename);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }

        return employees;
    }

    // Each employee occupies one line. A doubled quote inside a quoted field is literal.
    private static String[] parseCsvRow(String line) {
        List<String> fields = new ArrayList<>(9);
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"' && quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                field.append('"');
                i++;
            } else if (c == '"' && (quoted || field.toString().isBlank())) {
                quoted = !quoted;
            } else if (c == ',' && !quoted && fields.size() < 8) {
                fields.add(field.toString().trim());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        if (quoted) return null;
        fields.add(field.toString().trim());
        return fields.toArray(String[]::new);
    }
}
