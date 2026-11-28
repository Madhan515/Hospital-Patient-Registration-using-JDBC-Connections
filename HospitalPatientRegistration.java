
package JDBCconnections;

import java.sql.*;
import java.util.Scanner;

public class HospitalPatientRegistration {

    static final String URL = "jdbc:mysql://localhost:3306/hospital_db";
    static final String USER = "root";
    static final String PASSWORD = "MT0322152007";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            int choice;

            do {
                System.out.println("\n===== HOSPITAL PATIENT REGISTRATION =====");
                System.out.println("1. Register New Patient");
                System.out.println("2. Display All Patients");
                System.out.println("3. Search Patient By ID");
                System.out.println("4. Search Patients By Disease");
                System.out.println("5. Update Assigned Doctor");
                System.out.println("6. Delete Patient Record");
                System.out.println("7. Display Patients By Doctor");
                System.out.println("8. Exit");

                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {

                    case 1:
                        registerPatient(con);
                        break;

                    case 2:
                        displayAllPatients(con);
                        break;

                    case 3:
                        searchPatientById(con);
                        break;

                    case 4:
                        searchPatientsByDisease(con);
                        break;

                    case 5:
                        updateDoctor(con);
                        break;

                    case 6:
                        deletePatient(con);
                        break;

                    case 7:
                        displayPatientsByDoctor(con);
                        break;

                    case 8:
                        System.out.println("Thank you for using Hospital Management System!");
                        break;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }

            } while (choice != 8);

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    
    static void registerPatient(Connection con) throws SQLException {

        String query = "INSERT INTO patients VALUES (?, ?, ?, ?, ?)";

        System.out.print("Enter Patient ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Patient Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Age: ");
        int age = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Disease: ");
        String disease = sc.nextLine();

        System.out.print("Enter Doctor Name: ");
        String doctor = sc.nextLine();

        if (age < 0) {
            System.out.println("Age cannot be negative.");
            return;
        }

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, id);
            pst.setString(2, name);
            pst.setInt(3, age);
            pst.setString(4, disease);
            pst.setString(5, doctor);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient registered successfully!");
            }
        }
    }

   
    static void displayAllPatients(Connection con) throws SQLException {

        String query = "SELECT * FROM patients";

        try (PreparedStatement pst = con.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            System.out.println("\n----- ALL PATIENT DETAILS -----");

            boolean found = false;

            while (rs.next()) {
                printPatient(rs);
                found = true;
            }

            if (!found) {
                System.out.println("No patient records found.");
            }
        }
    }

    
    static void searchPatientById(Connection con) throws SQLException {

        String query = "SELECT * FROM patients WHERE patient_id = ?";

        System.out.print("Enter Patient ID: ");
        int id = sc.nextInt();

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\nPatient Found!");
                    printPatient(rs);
                } else {
                    System.out.println("Patient ID not found.");
                }
            }
        }
    }

    
    static void searchPatientsByDisease(Connection con) throws SQLException {

        String query = "SELECT * FROM patients WHERE disease LIKE ?";

        System.out.print("Enter Disease Name: ");
        String disease = sc.nextLine();

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setString(1, "%" + disease + "%");

            try (ResultSet rs = pst.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    printPatient(rs);
                    found = true;
                }

                if (!found) {
                    System.out.println("No patients found with this disease.");
                }
            }
        }
    }

    
    static void updateDoctor(Connection con) throws SQLException {

        String query =
            "UPDATE patients SET doctor_name = ? WHERE patient_id = ?";

        System.out.print("Enter Patient ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter New Doctor Name: ");
        String doctor = sc.nextLine();

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setString(1, doctor);
            pst.setInt(2, id);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                System.out.println("Doctor assigned successfully!");
                displayUpdatedPatient(con, id);
            } else {
                System.out.println("Patient ID not found.");
            }
        }
    }

   
    static void displayUpdatedPatient(Connection con, int id)
            throws SQLException {

        String query = "SELECT * FROM patients WHERE patient_id = ?";

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    printPatient(rs);
                }
            }
        }
    }

   
    static void deletePatient(Connection con) throws SQLException {

        String query = "DELETE FROM patients WHERE patient_id = ?";

        System.out.print("Enter Patient ID to Delete: ");
        int id = sc.nextInt();

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, id);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient record deleted successfully!");
            } else {
                System.out.println("Patient ID not found.");
            }
        }
    }

  
    static void displayPatientsByDoctor(Connection con) throws SQLException {

        String query = "SELECT * FROM patients WHERE doctor_name = ?";

        System.out.print("Enter Doctor Name: ");
        String doctor = sc.nextLine();

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setString(1, doctor);

            try (ResultSet rs = pst.executeQuery()) {

                boolean found = false;

                System.out.println("\n----- PATIENTS ASSIGNED TO " + doctor + " -----");

                while (rs.next()) {
                    printPatient(rs);
                    found = true;
                }

                if (!found) {
                    System.out.println("No patients assigned to this doctor.");
                }
            }
        }
    }

  
    static void printPatient(ResultSet rs) throws SQLException {

        System.out.println("--------------------------------");
        System.out.println("Patient ID: " + rs.getInt("patient_id"));
        System.out.println("Patient Name: " + rs.getString("patient_name"));
        System.out.println("Age: " + rs.getInt("age"));
        System.out.println("Disease: " + rs.getString("disease"));
        System.out.println("Doctor Name: " + rs.getString("doctor_name"));
        System.out.println("--------------------------------");
    }
}
