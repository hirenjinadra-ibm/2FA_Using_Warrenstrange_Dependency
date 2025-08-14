# 🔐 Spring Boot + Apache Shiro + Google Authenticator POC

This Proof of Concept (POC) demonstrates how to implement **Two-Factor Authentication (2FA)** in a Spring Boot application using **Apache Shiro** for authentication and the [`googleauth`](https://github.com/wstrange/GoogleAuth) library for generating and verifying **Time-Based One-Time Passwords (TOTP)** compatible with Google Authenticator.

---

## 📦 Dependency Used

Add the following to your `pom.xml` to use the Google Authenticator-compatible TOTP library:

```xml
<dependency>
  <groupId>com.warrenstrange</groupId>
  <artifactId>googleauth</artifactId>
  <version>1.4.0</version>
</dependency>

The googleauth library is licensed under BSD-3-Clause.

## Follow these steps to set up and run the project:

1.  git clone https://github.com/hirenjinadra-ibm/2FA_Using_Warrenstrange_Dependency
    cd 2FA_Using_Warrenstrange_Dependency

2.  Configure Apache Shiro
    Create a users.ini file in src/main/resources with test credentials:
    alice = 27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a,user
    This defines a user 'alice' with password 'hello123'.

3.  Build the project : mvn clean install
     
4.  Run the application : mvn spring-boot:run
    The app will start at http://localhost:8080

5.  Test the flow :
    -   Go to /login and enter your credentials (alice / hello123)
    -   If valid, you'll be redirected to the OTP page
    -   Setup your Google authenticator app with the 'secret key' given on the page.
    -   Enter the 6-digit code from your Google Authenticator app
    -   If the code matches, you'll be logged in successfully