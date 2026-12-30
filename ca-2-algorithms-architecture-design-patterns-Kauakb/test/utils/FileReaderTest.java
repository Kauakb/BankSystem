package utils;

import model.Employee;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class FileReaderTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private List<Employee> read(String rows) throws IOException {
        Path csv = folder.newFile().toPath();
        Files.writeString(csv, "First,Last,Gender,Email,Salary,Department,Position,Title,Company\n" + rows);
        return FileReader.readEmployeesFromFile(csv.toString());
    }

    @Test
    public void quotedCommasKeepFollowingColumnsAligned() throws IOException {
        Employee employee = read("Ana,Silva,Female,asilva@x.com,30000,\"Sales, EMEA\",senior,Manager,X").getFirst();
        assertEquals("Sales, EMEA", employee.getDepartment());
        assertEquals("senior", employee.getManagerType());
        assertEquals("Manager", employee.getJobTitle());
        assertEquals("X", employee.getCompany());
    }

    @Test
    public void escapedQuotesAndEmptyFieldsSurviveImport() throws IOException {
        Employee employee = read("\"Ana \"\"AJ\"\"\",Silva,,a@x.com,\"30000\",Sales,,Manager,").getFirst();
        assertEquals("Ana \"AJ\"", employee.getFirstName());
        assertEquals(30000, employee.getSalary(), 0);
        assertEquals("", employee.getManagerType());
        assertEquals("", employee.getCompany());
    }

    @Test
    public void unclosedQuoteDoesNotAffectTheNextEmployee() throws IOException {
        List<Employee> employees = read("Bad,Row,,,1,\"Sales, EMEA\nAna,Silva,,a@x.com,30000,Sales,,Manager,X\n");
        assertEquals(1, employees.size());
        assertEquals("Ana Silva", employees.getFirst().getFullName());
    }

    @Test
    public void skipsBlankLinesAndKeepsTheSalaryFallback() throws IOException {
        List<Employee> employees = read("\nAna,Silva,Female,a@x.com,invalid,Sales,senior,Manager,X\n");
        assertEquals(1, employees.size());
        assertEquals(0, employees.getFirst().getSalary(), 0);
    }
}
