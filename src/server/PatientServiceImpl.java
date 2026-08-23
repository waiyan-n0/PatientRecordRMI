package server;

import shared.Patient;
import shared.PatientHistory;
import shared.PatientService;
import shared.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class PatientServiceImpl extends UnicastRemoteObject implements PatientService {

    private final DepartmentDAO departmentDAO;
    private final PatientDAO patientDAO;
    private final PatientHistoryDAO historyDAO;
    private final UserDAO userDAO;

    public PatientServiceImpl() throws RemoteException {
        super();
        this.departmentDAO = new DepartmentDAO();
        this.patientDAO = new PatientDAO();
        this.historyDAO = new PatientHistoryDAO();
        this.userDAO = new UserDAO();
    }

    // =========================
    // LOGIN
    // =========================

    @Override
    public User login(String username, String password) throws RemoteException {
        return userDAO.login(username, password);
    }

    // =========================
    // PATIENT
    // =========================

    @Override
    public boolean addPatient(Patient patient) throws RemoteException {
        return patientDAO.addPatient(patient);
    }

    @Override
    public Patient getPatientByNumber(String patientNumber) throws RemoteException {
        return patientDAO.getPatientByNumber(patientNumber);
    }

    @Override
    public Patient getPatientByNumberForDoctor(String patientNumber, String doctorName) throws RemoteException {
        return patientDAO.getPatientByNumberForDoctor(patientNumber, doctorName);
    }

    @Override
    public List<Patient> getAllPatients() throws RemoteException {
        return patientDAO.getAllPatients();
    }

    @Override
    public boolean deletePatient(int patientId) throws RemoteException {
        return patientDAO.deletePatient(patientId);
    }

    @Override
    public boolean updatePatient(String patientNumber, String doctorName) throws RemoteException {
        return patientDAO.assignDoctor(patientNumber, doctorName);
    }

    @Override
    public boolean updatePatient(Patient patient) throws RemoteException {
        return patientDAO.updatePatient(patient);
    }

    @Override
    public boolean clearDoctor(int patientId) throws RemoteException {
        return patientDAO.clearDoctor(patientId);
    }

    @Override
    public boolean clearPatientDoctor(String patientNumber) throws RemoteException {
        return patientDAO.clearPatientDoctor(patientNumber);
    }

    // =========================
    // HISTORY
    // =========================

    @Override
    public boolean addPatientHistory(PatientHistory history) throws RemoteException {
        boolean inserted = historyDAO.addPatientHistory(history);

        if (!inserted) {
            return false;
        }

        // History successfully saved. Remove current doctor assignment.
        return patientDAO.clearDoctor(history.getPatientId());
    }

    @Override
    public List<PatientHistory> getPatientHistory(int patientId) throws RemoteException {
        return historyDAO.getPatientHistory(patientId);
    }

    // =========================
    // USER & DEPARTMENT
    // =========================

    @Override
    public List<User> getAllUsers() throws RemoteException {
        return userDAO.getAllUsers();
    }

    @Override
    public List<User> getDoctors() throws RemoteException {
        return userDAO.getDoctors();
    }

    @Override
    public boolean addUser(User user) throws RemoteException {
        return userDAO.addUser(user);
    }

    @Override
    public boolean updateUser(User user) throws RemoteException {
        return userDAO.updateUser(user);
    }

    @Override
    public boolean deleteUser(int userId) throws RemoteException {
        return userDAO.deleteUser(userId);
    }

    @Override
    public List<String> getDepartments() throws RemoteException {
        return departmentDAO.getAllDepartments();
    }

    @Override
    public boolean addDepartment(String departmentName) throws RemoteException {
        if (departmentName == null || departmentName.trim().isEmpty()) {
            return false;
        }
        return departmentDAO.addDepartment(departmentName.trim());
    }
}