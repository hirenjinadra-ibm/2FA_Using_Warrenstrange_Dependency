package com.example.auth;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;

public class TotpManager {
  private final GoogleAuthenticator gAuth = new GoogleAuthenticator();

  public String createSecretKey() {
    GoogleAuthenticatorKey key = gAuth.createCredentials();
    return key.getKey();
  }

  public boolean isCodeValid(String secret, int code) {
    return gAuth.authorize(secret, code);
  }
}
