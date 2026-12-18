
package com.parabank.models;

public class PayeeData {

    private String name;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String phoneNumber;
    private String accountNumber;
    private String verifyAccountNumber;

    // Parameterized constructor
    public PayeeData(
            String name,
            String address,
            String city,
            String state,
            String zipCode,
            String phoneNumber,
            String accountNumber,
            String verifyAccountNumber) {

        this.name = name;
        this.address = address;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.phoneNumber = phoneNumber;
        this.accountNumber = accountNumber;
        this.verifyAccountNumber = verifyAccountNumber;
    }

    // Getters and setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getVerifyAccountNumber() {
        return verifyAccountNumber;
    }

    public void setVerifyAccountNumber(
            String verifyAccountNumber) {

        this.verifyAccountNumber = verifyAccountNumber;
    }
}
