package org.example.demo.business;

import java.time.LocalDateTime;
import java.util.Locale;
import javax.annotation.PostConstruct;
import org.example.demo.persistence.entity.EnterpriseEntity;
import org.example.demo.persistence.entity.UserEntity;
import org.example.demo.persistence.repo.EnterpriseRepository;
import org.example.demo.persistence.repo.UserRepository;
import org.example.demo.security.JwtTokenService;
import org.example.demo.util.IdUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final EnterpriseRepository enterpriseRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    public AuthService(
        UserRepository userRepository,
        EnterpriseRepository enterpriseRepository,
        PasswordEncoder passwordEncoder,
        JwtTokenService jwtTokenService
    ) {
        this.userRepository = userRepository;
        this.enterpriseRepository = enterpriseRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
    }

    @PostConstruct
    public void seedAdmin() {
        if (userRepository.count() > 0) return;
        LocalDateTime now = LocalDateTime.now();
        UserEntity admin = new UserEntity();
        admin.setId(IdUtil.newId());
        admin.setEmail("admin@demo.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(UserEntity.Role.admin);
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);
        userRepository.save(admin);
    }

    public UserEntity register(
        String email,
        String phone,
        String password,
        UserEntity.Role role,
        String enterpriseName,
        String licenseName
    ) {
        String normalizedEmail = normalizeEmail(email);
        if (userRepository.existsByEmail(normalizedEmail)) throw new IllegalArgumentException("该邮箱已注册");
        if (phone != null && !phone.trim().isEmpty() && userRepository.existsByPhone(phone.trim())) {
            throw new IllegalArgumentException("该手机号已注册");
        }
        LocalDateTime now = LocalDateTime.now();

        EnterpriseEntity enterprise = null;
        if (role != UserEntity.Role.consumer) {
            String name = enterpriseName == null ? "" : enterpriseName.trim();
            if (name.isEmpty()) throw new IllegalArgumentException("请输入企业名称");
            enterprise = enterpriseRepository.findByName(name).orElseGet(() -> {
                EnterpriseEntity e = new EnterpriseEntity();
                e.setId(IdUtil.newId());
                e.setName(name);
                e.setLicenseName(licenseName == null ? null : licenseName.trim());
                e.setCreatedAt(now);
                e.setUpdatedAt(now);
                return enterpriseRepository.save(e);
            });
        }

        UserEntity user = new UserEntity();
        user.setId(IdUtil.newId());
        user.setEmail(normalizedEmail);
        user.setPhone(phone == null || phone.trim().isEmpty() ? null : phone.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setEnterprise(enterprise);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return userRepository.save(user);
    }

    public String login(String identifier, String password) {
        String v = identifier == null ? "" : identifier.trim();
        if (v.isEmpty()) throw new IllegalArgumentException("请输入邮箱或手机号");

        UserEntity user = userRepository.findByEmail(normalizeEmail(v))
            .orElseGet(() -> userRepository.findByPhone(v.replace(" ", "")).orElse(null));
        if (user == null) throw new IllegalArgumentException("账号不存在");
        if (!passwordEncoder.matches(password, user.getPassword())) throw new IllegalArgumentException("密码错误");
        return jwtTokenService.createToken(user);
    }

    public UserEntity getById(String userId) {
        return userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    private static String normalizeEmail(String email) {
        String v = email == null ? "" : email.trim();
        return v.toLowerCase(Locale.ROOT);
    }
}
