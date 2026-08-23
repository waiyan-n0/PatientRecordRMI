package client;

import shared.Patient;
import shared.PatientService;
import shared.User;

import javax.swing.*;
import java.awt.*;

public class SearchPatientFrame extends JFrame {

    private final PatientService service;
    private final User user;

    private JTextField patientNumberField;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public SearchPatientFrame(
            PatientService service,
            User user) {

        this.service = service;
        this.user = user;

        setTitle("Search Patient");

        setSize(500, 250);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        createUI();

        setVisible(true);
    }


    // =====================================================
    // CREATE UI
    // =====================================================

    private void createUI() {

        JPanel panel =
                new JPanel(
                        new GridLayout(
                                3,
                                2,
                                10,
                                10
                        )
                );


        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        30,
                        30,
                        30,
                        30
                )
        );


        // -------------------------------------------------
        // PATIENT NUMBER
        // -------------------------------------------------

        panel.add(
                new JLabel(
                        "Patient Number:"
                )
        );


        patientNumberField =
                new JTextField();


        panel.add(
                patientNumberField
        );


        // -------------------------------------------------
        // SEARCH BUTTON
        // -------------------------------------------------

        JButton searchButton =
                new JButton(
                        "Search Patient"
                );


        panel.add(
                new JLabel()
        );


        panel.add(
                searchButton
        );


        searchButton.addActionListener(
                e -> searchPatient()
        );


        // -------------------------------------------------
        // CANCEL BUTTON
        // -------------------------------------------------

        JButton cancelButton =
                new JButton(
                        "Cancel"
                );


        panel.add(
                new JLabel()
        );


        panel.add(
                cancelButton
        );


        cancelButton.addActionListener(
                e -> dispose()
        );


        add(panel);
    }


    // =====================================================
    // SEARCH PATIENT
    // =====================================================

    private void searchPatient() {

    String patientNumber =
            patientNumberField
                    .getText()
                    .trim();

    if (patientNumber.isEmpty()) {

        JOptionPane.showMessageDialog(
                this,
                "Enter Patient Number."
        );

        return;
    }

    try {

        Patient patient;


        // ==========================================
        // ADMIN
        // ==========================================

        if (user != null &&
                user.getRole() != null &&
                user.getRole()
                        .equalsIgnoreCase("Admin")) {

            patient =
                    service.getPatientByNumber(
                            patientNumber
                    );
        }


        // ==========================================
        // DOCTOR
        // ==========================================

        else if (user != null &&
                user.getRole() != null &&
                user.getRole()
                        .equalsIgnoreCase("Doctor")) {

            patient =
                    service.getPatientByNumberForDoctor(
                            patientNumber,
                            user.getFullName()
                    );
        }


        // ==========================================
        // RECEPTIONIST
        // ==========================================

        else {

            patient =
                    service.getPatientByNumber(
                            patientNumber
                    );
        }


        // ==========================================
        // PATIENT NOT FOUND
        // ==========================================

        if (patient == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Patient not found or you do not "
                    + "have permission to view this patient."
            );

            return;
        }


        // ==========================================
        // OPEN PATIENT DETAIL
        // ==========================================

        new PatientDetailFrame(
                service,
                patient,
                user
        );


    } catch (Exception e) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                "Search error:\n"
                + e.getMessage()
        );
    }
}
}