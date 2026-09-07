package com.mycompany.project;

import javax.swing.JFrame;
import javax.swing.JOptionPane;


public class Session {


    private static int userId;

    private static String username;

    private static String fullName;

    private static String studentId;

    private static String strand;

    private static String role;



    // LOGIN SAVE USER DATA

    public static void login(
            int id,
            String user,
            String name,
            String studId,
            String userStrand,
            String userRole
    ){

        userId = id;

        username = user;

        fullName = name;

        studentId = studId;

        strand = userStrand;

        role = userRole;

    }




    // LOGOUT

    public static void logout(){

        userId = 0;

        username = null;

        fullName = null;

        studentId = null;

        strand = null;

        role = null;

    }





    // CHECK IF LOGGED IN

    public static boolean isLoggedIn(){

        return userId != 0;

    }





    // USED BY BUTTONS LIKE BORROW/RETURN

    public static boolean requireLogin(JFrame frame){


        if(!isLoggedIn()){


            JOptionPane.showMessageDialog(
                    frame,
                    "Please login first.",
                    "Login Required",
                    JOptionPane.WARNING_MESSAGE
            );


            return false;

        }


        return true;

    }







    // GETTERS


    public static int getUserId(){

        return userId;

    }


    public static String getUsername(){

        return username;

    }


    public static String getFullName(){

        return fullName;

    }


    public static String getStudentId(){

        return studentId;

    }


    public static String getStrand(){

        return strand;

    }


    public static String getRole(){

        return role;

    }


}