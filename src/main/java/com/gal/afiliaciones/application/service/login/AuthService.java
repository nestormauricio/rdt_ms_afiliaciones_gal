package com.gal.afiliaciones.application.service.login;

import java.util.Map;

public interface AuthService {
    Map<String, Object> login(String username, String password);
    String logout(String refreshToken);
}