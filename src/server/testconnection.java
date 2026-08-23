package server;

import java.sql.Connection;

public class testconnection {

    public static void main(String[] args) {

        Connection con = DatabaseConnection.getConnection();

        if(con != null) {

            System.out.println("Database Connected Successfully!");

        } else {

            System.out.println("Connection Failed");

        }

    }

}