package vn.tayjava.service;

import vn.tayjava.controller.request.UserPasswordRequest;
import vn.tayjava.controller.request.UserCreateRequest;
import vn.tayjava.controller.request.UserUpdateRequest;
import vn.tayjava.controller.response.UserPageResponse;
import vn.tayjava.controller.response.UserResponse;

import java.util.List;

public interface UserService {
    UserPageResponse findAll(String keyword, String sort, int page, int size);
    UserResponse findById(Long id);
    UserResponse findByUsername(String username);
    UserResponse findByEmail(String email);
    long save(UserCreateRequest req);
    void update(UserUpdateRequest req);
    void changePassword(UserPasswordRequest req);
    void deleteById(Long id);
}
