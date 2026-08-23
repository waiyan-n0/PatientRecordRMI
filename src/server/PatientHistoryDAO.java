package server;

import shared.PatientHistory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientHistoryDAO {


    public boolean addPatientHistory(
            PatientHistory h) {

        String sql =
                "INSERT INTO patient_history " +
                "(patient_id, doctor_name, diagnosis, " +
                "treatment, prescription) " +
                "VALUES (?, ?, ?, ?, ?)";


        try (
                Connection con =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setInt(
                    1,
                    h.getPatientId()
            );

            ps.setString(
                    2,
                    h.getDoctorName()
            );

            ps.setString(
                    3,
                    h.getDiagnosis()
            );

            ps.setString(
                    4,
                    h.getTreatment()
            );

            ps.setString(
                    5,
                    h.getPrescription()
            );


            return ps.executeUpdate() > 0;


        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }


    public List<PatientHistory> getPatientHistory(
            int patientId) {

        List<PatientHistory> list =
                new ArrayList<>();


        String sql =
                "SELECT * FROM patient_history " +
                "WHERE patient_id = ? " +
                "ORDER BY history_date DESC";


        try (
                Connection con =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setInt(
                    1,
                    patientId
            );


            ResultSet rs =
                    ps.executeQuery();


            while (rs.next()) {

                PatientHistory h =
                        new PatientHistory();


                h.setHistoryId(
                        rs.getInt("history_id")
                );

                h.setPatientId(
                        rs.getInt("patient_id")
                );

                h.setDoctorName(
                        rs.getString("doctor_name")
                );

                h.setDiagnosis(
                        rs.getString("diagnosis")
                );

                h.setTreatment(
                        rs.getString("treatment")
                );

                h.setPrescription(
                        rs.getString("prescription")
                );


                Timestamp timestamp =
                        rs.getTimestamp(
                                "history_date"
                        );


                if (timestamp != null) {

                    h.setHistoryDate(
                            timestamp.toString()
                    );
                }


                list.add(h);
            }


        } catch (Exception e) {

            e.printStackTrace();
        }


        return list;
    }
}