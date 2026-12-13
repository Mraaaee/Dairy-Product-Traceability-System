package org.example.demo.api;

import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import org.example.demo.business.AlertService;
import org.example.demo.business.ComplaintService;
import org.example.demo.model.CommonResponse;
import org.example.demo.persistence.entity.AlertEntity;
import org.example.demo.persistence.entity.ComplaintEntity;
import org.example.demo.persistence.entity.UserEntity;
import org.example.demo.persistence.repo.UserRepository;
import org.example.demo.security.SecurityUtil;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository userRepository;
    private final ComplaintService complaintService;
    private final AlertService alertService;

    public AdminController(UserRepository userRepository, ComplaintService complaintService, AlertService alertService) {
        this.userRepository = userRepository;
        this.complaintService = complaintService;
        this.alertService = alertService;
    }

    @GetMapping("/users")
    public CommonResponse listUsers(@RequestParam(defaultValue = "100") int limit) {
        List<UserView> list = userRepository.findAll()
            .stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .limit(Math.min(500, Math.max(1, limit)))
            .map(UserView::from)
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    @GetMapping("/complaints")
    public CommonResponse listComplaints(@RequestParam(defaultValue = "50") int limit) {
        List<ComplaintView> list = complaintService.page(PageRequest.of(0, Math.min(200, Math.max(1, limit))))
            .stream()
            .map(ComplaintView::from)
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    @PostMapping("/complaints/{id}/status")
    public CommonResponse updateComplaintStatus(
        @PathVariable("id") String id,
        @Valid @RequestBody UpdateComplaintStatusReq req,
        Authentication authentication
    ) {
        UserEntity admin = SecurityUtil.requireUser(authentication);
        ComplaintEntity.Status status = ComplaintEntity.Status.valueOf(req.status);
        ComplaintEntity entity = complaintService.updateStatus(id, status, admin);
        return CommonResponse.ok(ComplaintView.from(entity));
    }

    @GetMapping("/alerts")
    public CommonResponse listAlerts(@RequestParam(defaultValue = "50") int limit) {
        List<AlertView> list = alertService.page(PageRequest.of(0, Math.min(200, Math.max(1, limit))))
            .stream()
            .map(AlertView::from)
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    @PostMapping("/alerts/{id}/resolve")
    public CommonResponse resolveAlert(@PathVariable("id") String id, Authentication authentication) {
        UserEntity admin = SecurityUtil.requireUser(authentication);
        AlertEntity a = alertService.resolve(id, admin);
        return CommonResponse.ok(AlertView.from(a));
    }

    public static class UpdateComplaintStatusReq {
        @NotBlank(message = "状态不能为空")
        public String status;
    }

    public static class UserView {
        public String id;
        public String email;
        public String role;
        public String enterprise;
        public long createdAt;

        public static UserView from(UserEntity u) {
            UserView v = new UserView();
            v.id = u.getId();
            v.email = u.getEmail();
            v.role = u.getRole().name();
            v.enterprise = u.getEnterprise() == null ? "" : u.getEnterprise().getName();
            v.createdAt = u.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }

    public static class ComplaintView {
        public String id;
        public String traceOrBatch;
        public String content;
        public String status;
        public long createdAt;
        public long updatedAt;

        public static ComplaintView from(ComplaintEntity e) {
            ComplaintView v = new ComplaintView();
            v.id = e.getId();
            v.traceOrBatch = e.getTraceOrBatch();
            v.content = e.getContent();
            v.status = e.getStatus().name();
            v.createdAt = e.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            v.updatedAt = e.getUpdatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }

    public static class AlertView {
        public String id;
        public String type;
        public String ref;
        public String message;
        public boolean resolved;
        public long createdAt;

        public static AlertView from(AlertEntity a) {
            AlertView v = new AlertView();
            v.id = a.getId();
            v.type = a.getType().name();
            v.ref = a.getRef();
            v.message = a.getMessage();
            v.resolved = Boolean.TRUE.equals(a.getResolved());
            v.createdAt = a.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }
}
