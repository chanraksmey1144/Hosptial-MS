package hospitalms.bootstrap;

import hospitalms.config.AppConfig;
import hospitalms.config.DBConnection;
import hospitalms.model.User;
import hospitalms.service.UserService;
import java.sql.Connection;
import java.sql.Statement;

public class SystemInitializer {
    public static void initialize() {
        try (Connection conn = DBConnection.getConnection()) {
            createRequiredTables(conn);
            seedDefaultAdminUser();
            System.out.println("System initialized successfully.");
        } catch (Exception ex) {
            System.err.println("Initialization warning: " + ex.getMessage());
        }
    }

    private static void createRequiredTables(Connection conn) throws Exception {
        Statement stmt = conn.createStatement();

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbuser (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(100) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                fullname VARCHAR(255) NOT NULL,
                role VARCHAR(100) NOT NULL,
                email VARCHAR(255)
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbdoctors (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                gender VARCHAR(20),
                specialization VARCHAR(255),
                phone VARCHAR(50)
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbpatients (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                gender VARCHAR(20),
                age INT,
                phone VARCHAR(50),
                address VARCHAR(255)
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbappointments (
                id INT AUTO_INCREMENT PRIMARY KEY,
                patient_id INT NOT NULL,
                doctor_id INT NOT NULL,
                appointment_date DATE,
                appointment_time TIME,
                status VARCHAR(50) NOT NULL DEFAULT 'Scheduled',
                CONSTRAINT fk_appointments_patient
                    FOREIGN KEY (patient_id) REFERENCES tbpatients(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT,
                CONSTRAINT fk_appointments_doctor
                    FOREIGN KEY (doctor_id) REFERENCES tbdoctors(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbbilling (
                id INT AUTO_INCREMENT PRIMARY KEY,
                patient_id INT NOT NULL,
                doctor_id INT NOT NULL,
                service VARCHAR(255),
                amount DOUBLE,
                date DATE,
                status VARCHAR(50) NOT NULL DEFAULT 'Unpaid',
                CONSTRAINT fk_billing_patient
                    FOREIGN KEY (patient_id) REFERENCES tbpatients(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT,
                CONSTRAINT fk_billing_doctor
                    FOREIGN KEY (doctor_id) REFERENCES tbdoctors(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbmedicine (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                category VARCHAR(255),
                stock INT,
                price DOUBLE
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tblabtests (
                id INT AUTO_INCREMENT PRIMARY KEY,
                test_name VARCHAR(255) NOT NULL,
                cost DOUBLE
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tblabresults (
                id INT AUTO_INCREMENT PRIMARY KEY,
                test_id INT NOT NULL,
                patient_id INT NOT NULL,
                result TEXT,
                remarks VARCHAR(255),
                CONSTRAINT fk_labresults_test
                    FOREIGN KEY (test_id) REFERENCES tblabtests(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT,
                CONSTRAINT fk_labresults_patient
                    FOREIGN KEY (patient_id) REFERENCES tbpatients(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbwards (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                capacity INT,
                type VARCHAR(100)
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbadmissions (
                id INT AUTO_INCREMENT PRIMARY KEY,
                patient_id INT NOT NULL,
                ward_id INT NOT NULL,
                bed_number INT NOT NULL,
                admission_date DATE NOT NULL,
                discharge_date DATE,
                diagnosis VARCHAR(255),
                status VARCHAR(50) NOT NULL DEFAULT 'Admitted',
                CONSTRAINT fk_admissions_patient
                    FOREIGN KEY (patient_id) REFERENCES tbpatients(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT,
                CONSTRAINT fk_admissions_ward
                    FOREIGN KEY (ward_id) REFERENCES tbwards(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbpayments (
                id INT AUTO_INCREMENT PRIMARY KEY,
                billing_id INT NOT NULL,
                amount DOUBLE,
                payment_method VARCHAR(100),
                status VARCHAR(100),
                CONSTRAINT fk_payments_billing
                    FOREIGN KEY (billing_id) REFERENCES tbbilling(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT
            )
        """);

        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS tbreports (
                id INT AUTO_INCREMENT PRIMARY KEY,
                title VARCHAR(255) NOT NULL,
                content TEXT,
                generated_at VARCHAR(100)
            )
        """);
    }

    private static void seedDefaultAdminUser() {
        User admin = new User(
                AppConfig.DEFAULT_ADMIN_USERNAME,
                AppConfig.DEFAULT_ADMIN_PASSWORD,
                AppConfig.DEFAULT_ADMIN_FULLNAME,
                AppConfig.DEFAULT_ADMIN_ROLE,
                AppConfig.DEFAULT_ADMIN_EMAIL
        );
        try {
            new UserService().createUser(admin);
        } catch (IllegalArgumentException ex) {
            if (!ex.getMessage().toLowerCase().contains("already exists")) {
                System.err.println("Failed to seed admin user: " + ex.getMessage());
            }
        } catch (Exception ex) {
            System.err.println("Failed to seed admin user: " + ex.getMessage());
        }
    }
}
