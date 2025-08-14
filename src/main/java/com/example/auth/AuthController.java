package com.example.auth;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.authc.credential.HashedCredentialsMatcher;
import org.apache.shiro.mgt.DefaultSecurityManager;
import org.apache.shiro.realm.text.IniRealm;
import org.apache.shiro.subject.Subject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorConfig;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;

@Controller
public class AuthController {

  private final File secretFile = new File("secrets.properties");
  private final Properties secretStore = new Properties();

  public AuthController() {
    IniRealm iniRealm = new IniRealm("classpath:users.ini");

    HashedCredentialsMatcher matcher = new HashedCredentialsMatcher();
    matcher.setHashAlgorithmName("SHA-256");
    matcher.setStoredCredentialsHexEncoded(true);
    iniRealm.setCredentialsMatcher(matcher);

    DefaultSecurityManager securityManager = new DefaultSecurityManager(iniRealm);
    SecurityUtils.setSecurityManager(securityManager);

    // 🔐 Load stored secrets if available
    if (secretFile.exists()) {
      try (FileInputStream in = new FileInputStream(secretFile)) {
        secretStore.load(in);
      } catch (IOException e) {
        System.err.println("Failed to load secrets: " + e.getMessage());
      }
    }
  }

  @GetMapping("/login")
  public String redirectToRoot() {
    return "redirect:/";
  }

  @GetMapping("/")
  public String showLoginPage() {
    return "login";
  }

  @PostMapping("/login")
  public String login(
      @RequestParam String username,
      @RequestParam String password,
      Model model) {

    Subject currentUser = SecurityUtils.getSubject();
    UsernamePasswordToken token = new UsernamePasswordToken(username, password);

    try {
      currentUser.login(token);

      String secret = secretStore.getProperty(username);
      if (secret == null) {
        GoogleAuthenticator gAuth = new GoogleAuthenticator();
        GoogleAuthenticatorKey key = gAuth.createCredentials();
        secret = key.getKey();
        secretStore.setProperty(username, secret);

        // 🔐 Save updated secrets to file
        try (FileOutputStream out = new FileOutputStream(secretFile)) {
          secretStore.store(out, null);
        } catch (IOException e) {
          System.err.println("Failed to save secrets: " + e.getMessage());
        }
      }

      model.addAttribute("username", username);
      model.addAttribute("secret", secret);

      return "otp";
    } catch (AuthenticationException e) {
      model.addAttribute("error", "Invalid credentials");
      return "login";
    }
  }

  @PostMapping("/verify-otp")
  public String verifyOtp(
      @RequestParam String username,
      @RequestParam String secret,
      @RequestParam int otp,
      Model model) {

    String expectedSecret = secretStore.getProperty(username);

    if (expectedSecret == null || !expectedSecret.equals(secret)) {
      model.addAttribute("error", "Session expired or secret mismatch.");
      return "login";
    }

    GoogleAuthenticatorConfig config = new GoogleAuthenticatorConfig.GoogleAuthenticatorConfigBuilder()
        .setWindowSize(2)
        .build();

    GoogleAuthenticator gAuth = new GoogleAuthenticator(config);
    boolean isValid = gAuth.authorize(secret, otp);

    model.addAttribute("username", username);

    if (isValid) {
      return "success";
    } else {
      model.addAttribute("error", "Invalid OTP");
      model.addAttribute("secret", secret);
      return "failure";
    }
  }
}
