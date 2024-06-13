package com.gal.afiliaciones.application.service.impl.login.impl;

import java.util.Map;

public interface AuthService {
    Map<String, Object> login(String username, String password);
}
