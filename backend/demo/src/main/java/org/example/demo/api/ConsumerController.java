package org.example.demo.api;

import java.math.BigInteger;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import org.example.demo.blockchain.DairyContractService;
import org.example.demo.business.ComplaintService;
import org.example.demo.business.TraceService;
import org.example.demo.model.CommonResponse;
import org.example.demo.persistence.entity.ComplaintEntity;
import org.example.demo.persistence.repo.ComplaintRepository;
import org.example.demo.security.SecurityUtil;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/consumer")
public class ConsumerController {
    private final TraceService traceService;
    private final ComplaintService complaintService;
    private final ComplaintRepository complaintRepository;
    private final DairyContractService contractService;

    public ConsumerController(
        TraceService traceService,
        ComplaintService complaintService,
        ComplaintRepository complaintRepository,
        DairyContractService contractService
    ) {
        this.traceService = traceService;
        this.complaintService = complaintService;
        this.complaintRepository = complaintRepository;
        this.contractService = contractService;
    }

    @GetMapping("/trace")
    public CommonResponse trace(@RequestParam("code") String code) {
        List<TraceService.EventView> events = traceService.traceLifecycle(code);
        List<ComplaintView> complaints = complaintRepository.findByTraceOrBatchValueOrderByCreatedAtDesc(code.trim())
            .stream()
            .map(ComplaintView::from)
            .collect(Collectors.toList());
        Object data = new Object() {
            public final List<TraceService.EventView> timeline = events;
            public final List<ComplaintView> complaintList = complaints;
        };
        return CommonResponse.ok(data);
    }

    @GetMapping("/complaints")
    public CommonResponse listComplaints(@RequestParam("ref") String ref) {
        List<ComplaintView> list = complaintRepository.findByTraceOrBatchValueOrderByCreatedAtDesc(ref.trim())
            .stream()
            .map(ComplaintView::from)
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    @PostMapping("/complaints")
    public CommonResponse createComplaint(@Valid @RequestBody CreateComplaintReq req, Authentication authentication) {
        var reporter = SecurityUtil.requireUser(authentication);
        ComplaintEntity entity = complaintService.create(req.traceOrBatch, req.content, reporter);
        try {
            BigInteger traceId = DairyContractService.parseTraceId(req.traceOrBatch);
            contractService.fileComplaint(traceId, req.content.trim());
        } catch (Exception ignored) {
        }
        return CommonResponse.ok(ComplaintView.from(entity));
    }

    public static class CreateComplaintReq {
        @NotBlank(message = "请输入溯源码或批次号")
        public String traceOrBatch;

        @NotBlank(message = "请输入投诉内容")
        public String content;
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
}
