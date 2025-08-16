package vn.tayjava.controller.response;

import lombok.*;
import org.springframework.data.domain.Page;

import java.io.Serializable;
import java.util.List;
@Getter
@Setter
public class UserPageResponse extends PageResponeAbstract implements Serializable {

    private List<UserResponse> users;
}
