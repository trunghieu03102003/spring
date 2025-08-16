package vn.tayjava.controller.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserPasswordRequest {
    @NotNull(message = "firstName must be not null")
    private Long id;
    @NotBlank(message = "firstName must be not blank")
    private String password;
    @NotBlank(message = "firstName must be not blank")
    private String confirmPassword;
}
