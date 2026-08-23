package server;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class Server {

    public static void main(String[] args) {

        try {
            // Create service object
            PatientServiceImpl service =  new PatientServiceImpl();
            LocateRegistry.createRegistry(1099);
            Naming.rebind("PatientService", service);
            System.out.println("Patient Record RMI Server Started");
            System.out.println("Waiting for clients...");
        } catch(Exception e) {
            e.printStackTrace();
        }

    }
}