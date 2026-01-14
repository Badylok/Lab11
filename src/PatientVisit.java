import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single patient visit record containing personal and medical details.
 * Encapsulates data extracted from the text analysis of visit descriptions.
 */
public class PatientVisit {
    // Data fields are private for encapsulation
    private LocalDate visitDate;
    private String age;
    private String phoneNumber;
    private String email;
    private String doctorName;
    private List<String> medications;

    /**
     * Constructs a new PatientVisit object with the specified date.
     * Initializes other fields to default "not found" values.
     *
     * @param visitDate The date of the visit.
     */
    public PatientVisit(LocalDate visitDate) {
        this.visitDate = visitDate;
        this.age = "not found";
        this.phoneNumber = "not found";
        this.email = "not found";
        this.doctorName = "not found";
        this.medications = new ArrayList<>();
    }

    /**
     * Gets the date of the visit.
     * @return The visit date.
     */
    public LocalDate getVisitDate() {
        return visitDate;
    }

    /**
     * Gets the patient's age.
     * @return The age as a string.
     */
    public String getAge() {
        return age;
    }

    /**
     * Sets the patient's age.
     * @param age The age to set.
     */
    public void setAge(String age) {
        this.age = age;
    }

    /**
     * Gets the patient's phone number.
     * @return The phone number.
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Sets the patient's phone number.
     * @param phoneNumber The phone number to set.
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Gets the patient's email address.
     * @return The email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the patient's email address.
     * @param email The email address to set.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gets the attending doctor's name.
     * @return The doctor's name.
     */
    public String getDoctorName() {
        return doctorName;
    }

    /**
     * Sets the attending doctor's name.
     * @param doctorName The doctor's name to set.
     */
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    /**
     * Gets the list of medications.
     * @return A list of medication names.
     */
    public List<String> getMedications() {
        return medications;
    }

    /**
     * Sets the list of medications.
     * @param medications The list of medications to set.
     */
    public void setMedications(List<String> medications) {
        this.medications = medications;
    }

    /**
     * Returns a formatted string representation of the visit details.
     * Used for reporting and display purposes.
     *
     * @return A formatted string containing date, doctor, age, phone, email, and medications.
     */
    @Override
    public String toString() {
        String medsString = medications.isEmpty() ? "None/Not found" : String.join(", ", medications);
        return String.format(
                "Date: %s | Doctor: %-20s | Patient Age: %-3s | Phone: %-12s | Email: %-25s | Meds: %s",
                visitDate, doctorName, age, phoneNumber, email, medsString
        );
    }
}