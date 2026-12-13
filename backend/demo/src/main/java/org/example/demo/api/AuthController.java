package org.example.demo.api;

import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import org.example.demo.business.AuthService;
import org.example.demo.model.CommonResponse;
import org.example.demo.persistence.entity.UserEntity;
import org.example.demo.security.AuthUser;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public CommonResponse register(@Valid @RequestBody RegisterReq req) {
        UserEntity user = authService.register(
            req.email,
            req.phone,
            req.password,
            req.role,
            req.enterpriseName,
            req.licenseName
        );
        return CommonResponse.ok(UserView.from(user));
    }

    @PostMapping("/login")
    public CommonResponse login(@Valid @RequestBody LoginReq req) {
        String token = authService.login(req.identifier, req.password);
        return new CommonResponse(CommonResponse.OK, "", new TokenView(token));
    }

    @GetMapping("/me")
    public CommonResponse me(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthUser)) {
            throw new IllegalArgumentException("未登录");
        }
        AuthUser principal = (AuthUser) authentication.getPrincipal();
        return CommonResponse.ok(UserView.from(principal.getUser()));
    }

    public static class RegisterReq {
        @NotBlank(message = "请输入邮箱")
        @Email(message = "邮箱格式不正确")
        public String email;

        public String phone;

        @NotBlank(message = "请输入密码")
        @Size(min = 6, message = "密码至少 6 位")
        public String password;

        @NotNull(message = "请选择角色")
        public UserEntity.Role role;

        public String enterpriseName;
        public String licenseName;
    }

    public static class LoginReq {
        @NotBlank(message = "请输入邮箱或手机号")
        public String identifier;

        @NotBlank(message = "请输入密码")
        public String password;
    }

    public static class TokenView {
        public String token;

        public TokenView(String token) {
            this.token = token;
        }

        public String getAuthorization() {
            return "Bearer " + token;
        }
    }

    public static class UserView {
        public String id;
        public String email;
        public String phone;
        public UserEntity.Role role;
        public EnterpriseView enterprise;
        public long createdAt;

        public static UserView from(UserEntity user) {
            UserView v = new UserView();
            v.id = user.getId();
            v.email = user.getEmail();
            v.phone = user.getPhone();
            v.role = user.getRole();
            v.enterprise = user.getEnterprise() == null ? null : EnterpriseView.from(user.getEnterprise());
            v.createdAt = user.getCreatedAt() == null ? 0 : user.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }

    public static class EnterpriseView {
        public String name;
        public String licenseName;

        public static EnterpriseView from(org.example.demo.persistence.entity.EnterpriseEntity e) {
            EnterpriseView v = new EnterpriseView();
            v.name = e.getName();
            v.licenseName = e.getLicenseName();
            return v;
        }
    }
}
