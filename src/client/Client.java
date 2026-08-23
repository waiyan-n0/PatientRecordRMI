package client;

import shared.PatientService;

import java.rmi.Naming;


public class Client {
	
    public static PatientService service;

    public static void main(String[] args) {
        try {
            // Connect to RMI Server
            service = (PatientService) Naming.lookup("rmi://10.178.49.34:1099/PatientService");
            System.out.println("Connected to RMI Server");
            // Open Login UI
            new LoginFrame(service);
        } catch(Exception e) {
            System.out.println("Cannot connect to server");
            e.printStackTrace();
        }


    }
}