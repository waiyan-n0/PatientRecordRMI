package shared;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface PatientService extends Remote {

    User login(String username,String password) throws RemoteException;
    boolean addPatient(Patient patient) throws RemoteException;
    boolean updatePatient(Patient patient) throws RemoteException;
    boolean deletePatient(int patientId) throws RemoteException;
    boolean updatePatient(String patientNumber,String doctorName) throws RemoteException;
    boolean clearDoctor(int patientId) throws RemoteException;
    boolean addPatientHistory(PatientHistory history) throws RemoteException;
    boolean clearPatientDoctor(String patientNumber) throws RemoteException;
    boolean addDepartment(String departmentName) throws RemoteException;
    Patient getPatientByNumber(String patientNumber) throws RemoteException;
    Patient getPatientByNumberForDoctor(String patientNumber,String doctorName) throws RemoteException;
    
    boolean addUser(User user) throws RemoteException;
    boolean updateUser(User user) throws RemoteException;
    boolean deleteUser(int userId) throws RemoteException;
    
    List<User> getAllUsers() throws RemoteException;
    List<User> getDoctors() throws RemoteException;
    List<Patient> getAllPatients() throws RemoteException;
    List<PatientHistory> getPatientHistory(int patientId) throws RemoteException;
    List<String> getDepartments() throws RemoteException;
    
}