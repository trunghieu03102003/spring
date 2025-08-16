package vn.tayjava.service;

import jakarta.servlet.http.HttpServletRequest;
import vn.tayjava.controller.request.SignInRequest;
import vn.tayjava.controller.response.TokenRespone;

public interface AuthenticationService {
    TokenRespone getAccessToken(SignInRequest request);
    TokenRespone getRefreshToken(String request);
}
