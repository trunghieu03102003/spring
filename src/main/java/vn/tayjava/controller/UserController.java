package vn.tayjava.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.tayjava.common.Gender;
import vn.tayjava.controller.request.UserPasswordRequest;
import vn.tayjava.controller.request.UserCreateRequest;
import vn.tayjava.controller.request.UserUpdateRequest;
import vn.tayjava.controller.response.UserPageResponse;
import vn.tayjava.controller.response.UserResponse;
import vn.tayjava.service.UserService;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/user")
@Tag(name ="User Controller")
@RequiredArgsConstructor
@Slf4j
@Validated
public class UserController {
    private final UserService userService;
    @Operation(summary = "Get user list", description = "API retrieve user from db")
    @GetMapping("/list")
    public Map<String,Object> getList(@RequestParam(required = false) String keyword,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "0") String sort,
                                    @RequestParam(defaultValue = "20") int size) {
        log.info("Get user list");
        UserPageResponse pageResponse = userService.findAll(keyword, sort, page, size);
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.OK.value());
        map.put("message", "user list");
        map.put("data", pageResponse);  
        return  map;
    }
    @Operation(summary = "Get user detail", description = "API retrieve user detail by Id")
    @GetMapping("/{userId}")
    public Map<String,Object> getUserDetail(@PathVariable @Min(value = 1,message = "userId must be equals or greater than 1") Long userId) {
        UserResponse userDetail = userService.findById(userId);
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.OK.value());
        map.put("message", "user created successfully");
        map.put("data", userDetail);
        return map;
    }
    @Operation(summary = "Create user", description = "API add new user to db")
    @PostMapping("/add")
    public ResponseEntity<Object> createUser(@RequestBody @Valid UserCreateRequest request) {

        Map<String,Object> result = new LinkedHashMap<>();
        result.put("status", HttpStatus.CREATED.value());
        result.put("message", "user created successfully");
        result.put("data", userService.save(request));
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }
    @Operation(summary = "Update user", description = "API update user to db")
    @PutMapping("/upd")
    public Map<String,Object> updateUser(@RequestBody @Valid UserUpdateRequest request) {
        log.info("updateUser " + request);
        userService.update(request);
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.ACCEPTED.value());
        map.put("message", "user update successfully");
        map.put("data", "");
        return map;
    }
    @Operation(summary = "Chang User Password", description = "API update password user to db")
    @PatchMapping("/change-pwd")
    public Map<String,Object> changePassword(@RequestBody @Valid UserPasswordRequest request) {
        log.info("updateUser " + request);
        userService.changePassword(request);
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.NO_CONTENT.value());
        map.put("message", "Password update successfully");
        map.put("data", "");
        return map;
    }
    @GetMapping("/confirm-email")
    public void confirmEmail(@RequestParam String secretCode, HttpServletResponse response) throws IOException {
        log.info("confirmEmail " + secretCode);
        try {

        }
        catch (Exception e) {
            log.error(e.getMessage());
        }
        finally {
            response.sendRedirect("https://tayjava.vn/wb-admin");
        }
    }
    @Operation(summary = "Inactive user", description = "API active user to db")
    @DeleteMapping("/del/{userId}")
    public Map<String,Object> deleteUser(@PathVariable Long userId) {
        userService.deleteById(userId);
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("status", HttpStatus.RESET_CONTENT.value());
        map.put("message", "User delete successfully");
        map.put("data", "");
        return map;
    }
}

