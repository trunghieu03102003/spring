package vn.tayjava.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.tayjava.controller.request.SignInRequest;
import vn.tayjava.controller.request.SignInRequest;
import vn.tayjava.controller.response.TokenRespone;
import vn.tayjava.service.AuthenticationService;

@RestController
@RequestMapping("/auth")
@Slf4j(topic = "AUTHETICATION-CONTROLLER")
@Tag(name = "Authentication Controller")
@RequiredArgsConstructor
public class AuthenticationController {
    private final AuthenticationService authenticationService;
    @Operation(summary = "Access Token",description = "Get access token and refesh token by username and password")
    @PostMapping("/access-token")
    public TokenRespone getAccessToken(@RequestBody SignInRequest request){
        log.info("Access token request");
        //return TokenRespone.builder().access_token("accessToken").refresh_token("DUMMY-REFRESH-TOKEN").build();
        return authenticationService.getAccessToken(request);
    }
    @Operation(summary = "Refresh Token",description = "Get access token and refresh token by username and password")
        @PostMapping("/refresh-token")
    public TokenRespone getAccessToken(@RequestBody String refreshToken){
        log.info("Access token request");
        return TokenRespone.builder().accessToken("DUMMY-NEW-ACCESS-TOKEN").refreshToken("DUMMY-REFRESH-TOKEN").build();
    }
}
