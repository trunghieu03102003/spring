package vn.tayjava.controller.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter
@Builder
public class TokenRespone implements Serializable {
    public String accessToken;
    public String refreshToken;
}
