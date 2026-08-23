package server;

import shared.Patient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    private Patient createPatient(ResultSet rs) throws SQLException {
        Patient p = new Patient();

        p.setPatientId(rs.getInt("patient_id"));
        p.setPatientNumber(rs.getString("patient_number"));
        p.setFirstName(rs.getString("first_name"));
        p.setLastName(rs.getString("last_name"));
        p.setGender(rs.getString("gender"));
        p.setAge(rs.getInt("age"));

        Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            p.setDateOfBirth(dob.toString());
        }

        p.setPhone(rs.getString("phone"));
        p.setEmail(rs.getString("email"));
        p.setAddress(rs.getString("address"));
        p.setBloodGroup(rs.getString("blood_group"));
        p.setDoctorName(rs.getString("doctor_name"));

        return p;
    }

    public boolean clearPatientDoctor(String patientNumber) {
        String sql = "UPDATE patients " +
                     "SET doctor_name = NULL " +
                     "WHERE patient_number = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patientNumber);
            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================
    // ADD PATIENT
    // =========================

    public boolean addPatient(Patient patient) {
        String sql = "INSERT INTO patients " +
                     "(patient_number, first_name, last_name, " +
                     "gender, age, date_of_birth, phone, email, " +
                     "address, blood_group, doctor_name) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patient.getPatientNumber());
            ps.setString(2, patient.getFirstName());
            ps.setString(3, patient.getLastName());
            ps.setString(4, patient.getGender());
            ps.setInt(5, patient.getAge());

            if (patient.getDateOfBirth() == null || patient.getDateOfBirth().trim().isEmpty()) {
                ps.setNull(6, Types.DATE);
            } else {
                ps.setDate(6, Date.valueOf(patient.getDateOfBirth()));
            }

            ps.setString(7, patient.getPhone());
            ps.setString(8, patient.getEmail());
            ps.setString(9, patient.getAddress());
            ps.setString(10, patient.getBloodGroup());

            if (patient.getDoctorName() == null || patient.getDoctorName().trim().isEmpty()) {
                ps.setNull(11, Types.VARCHAR);
            } else {
                ps.setString(11, patient.getDoctorName());
            }

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================
    // UPDATE PATIENT
    // =========================

    public boolean updatePatient(Patient patient) {
        String sql = "UPDATE patients SET " +
                     "age = ?, " +
                     "phone = ?, email = ?, address = ?, " +
                     "doctor_name = ? " +
                     "WHERE patient_number = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patient.getAge());


            ps.setString(2, patient.getPhone());
            ps.setString(3, patient.getEmail());
            ps.setString(4, patient.getAddress());

            if (patient.getDoctorName() == null || patient.getDoctorName().trim().isEmpty()) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, patient.getDoctorName());
            }

            ps.setString(6, patient.getPatientNumber());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================
    // FIND BY PATIENT NUMBER
    // =========================

    public Patient getPatientByNumber(String patientNumber) {
        String sql = "SELECT * FROM patients " +
                     "WHERE patient_number = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patientNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return createPatient(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // =========================
    // DOCTOR SEARCH
    // =========================

    public Patient getPatientByNumberForDoctor(String patientNumber, String doctorName) {
        String sql = "SELECT * FROM patients " +
                     "WHERE patient_number = ? " +
                     "AND doctor_name = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patientNumber);
            ps.setString(2, doctorName);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return createPatient(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // =========================
    // GET ALL (ADMIN ONLY)
    // =========================

    public List<Patient> getAllPatients() {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY patient_id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(createPatient(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // =========================
    // ASSIGN DOCTOR
    // =========================

    public boolean assignDoctor(String patientNumber, String doctorName) {
        String sql = "UPDATE patients " +
                     "SET doctor_name = ? " +
                     "WHERE patient_number = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, doctorName);
            ps.setString(2, patientNumber);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================
    // CLEAR DOCTOR
    // =========================

    public boolean clearDoctor(int patientId) {
        String sql = "UPDATE patients " +
                     "SET doctor_name = NULL " +
                     "WHERE patient_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================
    // DELETE
    // =========================

    public boolean deletePatient(int patientId) {
        String sql = "DELETE FROM patients " +
                     "WHERE patient_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}