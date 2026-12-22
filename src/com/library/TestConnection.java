package com.library;

/** Quick sanity-check: verifies the JDBC connection to the database. */
public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Testing database connection...");
        try (java.sql.Connection con = DBConnection.getConnection()) {
            System.out.println("Database connected successfully!");
            System.out.println("  URL      : " + con.getMetaData().getURL());
            System.out.println("  DB name  : " + con.getCatalog());
        } catch (Exception e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}
