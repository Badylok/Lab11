import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Main application class responsible for reading CSV data, parsing text with Regex,
 * and reporting statistics.
 * This class handles file I/O, data extraction patterns, and report generation.
 */
public class MedicalDataParser {

    // Regex pattern to extract patient age (e.g., "patient is 30 years old")
    private static final Pattern AGE_PATTERN = Pattern.compile("patient is (\\d+) years old", Pattern.CASE_INSENSITIVE);

    // Regex pattern to extract phone number, expecting a "Cell:" label
    private static final Pattern PHONE_PATTERN = Pattern.compile("Cell:?\\s*([+\\d\\-.\\s]+?)(?:,|$)", Pattern.CASE_INSENSITIVE);

    // Regex pattern to extract email address, expecting an "Email:" label
    private static final Pattern EMAIL_PATTERN = Pattern.compile("Email:?\\s*([\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,6})", Pattern.CASE_INSENSITIVE);

    // Regex pattern to extract Doctor's name, expecting format "Surname, Name"
    private static final Pattern DOCTOR_PATTERN = Pattern.compile("Doctor:\\s*([A-Za-z\\-'.]+),\\s*([A-Za-z\\-'.]+)");

    // Regex pattern to extract medications
    // Looks for phrases like "takes", "took", or "reported taking" and captures text until the next field label or end of sentence
    private static final Pattern MEDS_PATTERN = Pattern.compile("Patient (?:took|reported taking|takes)[:]?\\s*(.*?)(?:,?\\s*(?:Cell|Email|Doctor):|$|\\.)", Pattern.CASE_INSENSITIVE);

    // Array of supported date formats to attempt when parsing the visit date string
    private static final DateTimeFormatter[] DATE_FORMATTERS = {
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("d.M.yyyy"),
            DateTimeFormatter.ofPattern("dd.MM.yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd")
    };

    /**
     * Main entry point of the program.
     * Reads the 'data.csv' file, processes each line, and generates a summary report.
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        String csvFile = "data.csv";
        List<PatientVisit> records = new ArrayList<>();
        int lineCount = 0;


        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                lineCount++;

                // Skip empty lines or lines containing only quotes/whitespace
                if (line.trim().isEmpty() || line.trim().equals("\"\"")) {
                    continue;
                }

                PatientVisit record = parseLine(line);

                if (record != null) {
                    records.add(record);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }

        generateReport(records);
    }

    /**
     * Parses a single line from the CSV file into a PatientVisit object.
     * Extracts date and description, then applies regex patterns to find specific fields.
     *
     * @param line The raw CSV line string.
     * @return A populated PatientVisit object, or null if the line structure is invalid or date cannot be parsed.
     */
    private static PatientVisit parseLine(String line) {
        String[] parts = line.split(",", 2);

        // Check if line has at least date and description parts
        if (parts.length < 2) return null;

        // Clean up quotes and potential BOM characters
        String dateStr = parts[0].trim().replace("\"", "").replace("\uFEFF", "");
        String description = parts[1].trim().replace("\"", "");

        // Try to parse the date using robust formatters
        LocalDate date = null;
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                date = LocalDate.parse(dateStr, formatter);
                break; // Parsing successful
            } catch (DateTimeParseException ignored) {
                // Continue to next format
            }
        }

        if (date == null) {
            // Log error only if it looks like a real date string but failed
            if (dateStr.length() > 5) {
                System.err.println("Invalid date format: " + dateStr);
            }
            return null;
        }

        PatientVisit visit = new PatientVisit(date);

        // Find Age
        Matcher ageMatcher = AGE_PATTERN.matcher(description);
        if (ageMatcher.find()) {
            visit.setAge(ageMatcher.group(1));
        }

        // Find Phone
        Matcher phoneMatcher = PHONE_PATTERN.matcher(description);
        if (phoneMatcher.find()) {
            visit.setPhoneNumber(phoneMatcher.group(1));
        }

        // Find Email
        Matcher emailMatcher = EMAIL_PATTERN.matcher(description);
        if (emailMatcher.find()) {
            visit.setEmail(emailMatcher.group(1));
        }

        // Find Doctor
        Matcher doctorMatcher = DOCTOR_PATTERN.matcher(description);
        if (doctorMatcher.find()) {
            // Reformat from "Surname, Name" to "Name Surname"
            String surname = doctorMatcher.group(1);
            String name = doctorMatcher.group(2);
            visit.setDoctorName(name + " " + surname);
        }

        // Find Medications
        Matcher medsMatcher = MEDS_PATTERN.matcher(description);
        if (medsMatcher.find()) {
            String medsRaw = medsMatcher.group(1);
            String[] medsArray = medsRaw.split(",");
            List<String> medList = new ArrayList<>();
            for (String med : medsArray) {
                medList.add(med.trim());
            }
            visit.setMedications(medList);
        }

        return visit;
    }

    /**
     * Generates and prints a statistical report based on the parsed records.
     * Displays total records, individual details, date range, and count of patients on medication.
     *
     * @param records The list of valid PatientVisit objects.
     */
    private static void generateReport(List<PatientVisit> records) {
        if (records.isEmpty()) {
            System.out.println("No valid records found.");
            return;
        }

        List<LocalDate> dates = new ArrayList<>();
        int patientsWithMeds = 0;

        for (PatientVisit record : records) {
            dates.add(record.getVisitDate());
            if (!record.getMedications().isEmpty()) {
                patientsWithMeds++;
            }
            System.out.println(record);
        }

        LocalDate minDate = Collections.min(dates);
        LocalDate maxDate = Collections.max(dates);

        System.out.println("\nStatistics");
        System.out.println("Total valid records processed: " + records.size());
        System.out.println("Date Range: " + minDate + " to " + maxDate);
        System.out.println("Patients taking medication: " + patientsWithMeds);
    }
}