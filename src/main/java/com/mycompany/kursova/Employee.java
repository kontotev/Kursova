package com.mycompany.kursova;

public class Employee {
    private int employeeID;
    private String firstName;
    private String lastName;
    private String email;
    private String hireDate;
    private int roleID;
    private String roleName;

    public Employee(int employeeID, String firstName, String lastName,
            String email, String hireDate, int roleID, String roleName) {
        this.employeeID = employeeID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.hireDate = hireDate;
        this.roleID = roleID;
        this.roleName = roleName;
    }

    public int getEmployeeID() {
        return employeeID;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getHireDate() {
        return hireDate;
    }

    public void setHireDate(String hireDate) {
        this.hireDate = hireDate;
    }

    public int getRoleID() {
        return roleID;
    }

    public String getRoleName() {
        return roleName;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
