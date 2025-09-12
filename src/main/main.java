/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package main;

import config.config;
import java.util.Scanner;

/**
 *
 * @author PC 22
 */
public class main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        config db = new config();
        
        db.connectDB();
        
        System.out.print("Enter member id: ");
        int id = sc.nextInt();
        System.out.print("Enter member name: ");
        String name = sc.next();
        System.out.print("Enter member Email: ");
        String email = sc.next();
        
        String sql = "INSERT INTO tbl_member (m_id, m_name, m_email) VALUES(?, ?, ? )";
        
        db.addRecord(sql, id, name, email );
        
        
    }
    
}
