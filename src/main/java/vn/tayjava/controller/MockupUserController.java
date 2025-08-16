package vn.tayjava.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.tayjava.common.Gender;
import vn.tayjava.controller.request.UserPasswordRequest;
import vn.tayjava.controller.request.UserCreateRequest;
import vn.tayjava.controller.request.UserUpdateRequest;
import vn.tayjava.controller.response.UserResponse;
import vn.tayjava.service.UserService;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mockup/user")
@Tag(name ="Mockup User Controller")
@RequiredArgsConstructor
public class MockupUserController {
    private final UserService userService;
    @Operation(summary = "Get user list", description = "API retrieve user from db")
    @GetMapping("/list")
    public Map<String,Object> getList(@RequestParam(required = false) String keyword,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size) {
        UserResponse userResponse1 = new UserResponse();
        userResponse1.setId(1L);
        userResponse1.setFirstName("Trung");
        userResponse1.setLastName("Hieu");
        userResponse1.setEmail("admin@gmail.com");
        userResponse1.setBirthday(new Date());
        userResponse1.setGender(Gender.MALE);
        userResponse1.setUsername("admin");
        userResponse1.setPhone("0348218261");
        UserResponse userResponse2 = new UserResponse();
        userResponse2.setId(2L);
        userResponse2.setFirstName("Trung");
        userResponse2.setLastName("Kien");
        userResponse2.setEmail("user@gmail.com");
        userResponse2.setBirthday(new Date());
        userResponse2.setGender(Gender.MALE);
        userResponse2.setUsername("user");
        userResponse2.setPhone("0348218261");
        List<UserResponse> userList = List.of(userResponse1, userResponse2);
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.OK.value());
        map.put("message", "user list");
        map.put("data", userList);
        return map;
    }
    @Operation(summary = "Get user detail", description = "API retrieve user detail by Id")
    @GetMapping("/{userId}")
    public Map<String,Object> getUserDetail(@PathVariable Long userId) {
        UserResponse userDetail = new UserResponse();
        userDetail.setId(1L);
        userDetail.setFirstName("Trung");
        userDetail.setLastName("Hieu");
        userDetail.setEmail("admin@gmail.com");
        userDetail.setBirthday(new Date());
        userDetail.setGender(Gender.MALE);
        userDetail.setUsername("admin");
        userDetail.setPhone("0348218261");
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.OK.value());
        map.put("message", "user list");
        map.put("data", userDetail);
        return map;
    }
    @Operation(summary = "Create user", description = "API add new user to db")
    @PostMapping("/add")
    public Map<String,Object> createUser(@RequestBody UserCreateRequest request) {

        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.CREATED.value());
        map.put("message", "user created successfully");
        map.put("data", userService.save(request));
        return map;
    }
    @Operation(summary = "Update user", description = "API update user to db")
    @PutMapping("/upd")
    public Map<String,Object> updateUser(@RequestBody UserUpdateRequest request) {

        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.ACCEPTED.value());
        map.put("message", "user update successfully");
        map.put("data", "");
        return map;
    }
    @Operation(summary = "Chang User Password", description = "API update password user to db")
    @PatchMapping("/change-pwd")
    public Map<String,Object> changePassword(@RequestBody UserPasswordRequest request) {

        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.NO_CONTENT.value());
        map.put("message", "Password update successfully");
        map.put("data", "");
        return map;
    }
    @Operation(summary = "Inactive user", description = "API active user to db")
    @DeleteMapping("/del/{userId}")
    public Map<String,Object> deleteUser(@PathVariable Long userId) {

        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.RESET_CONTENT.value());
        map.put("message", "User delete successfully");
        map.put("data", "");
        return map;
    }
}

