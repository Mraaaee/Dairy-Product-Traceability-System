package org.example.demo.api;

import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import org.example.demo.business.TraceService;
import org.example.demo.model.CommonResponse;
import org.example.demo.persistence.entity.ProcessingBatchEntity;
import org.example.demo.persistence.repo.ProcessingBatchSourceRepository;
import org.example.demo.persistence.repo.ProcessingBatchRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/factory")
public class FactoryController {
    private final TraceService traceService;
    private final ProcessingBatchRepository processingRepo;
    private final ProcessingBatchSourceRepository processingSourceRepo;

    public FactoryController(TraceService traceService, ProcessingBatchRepository processingRepo, ProcessingBatchSourceRepository processingSourceRepo) {
        this.traceService = traceService;
        this.processingRepo = processingRepo;
        this.processingSourceRepo = processingSourceRepo;
    }

    @PostMapping("/processing")
    public CommonResponse createProcessing(@Valid @RequestBody ProcessingReq req) {
        ProcessingBatchEntity batch = traceService.addProcessing(
            req.batchNo,
            req.traceCodes,
            req.additives,
            req.microbeIndex,
            req.nutritionIndex
        );
        List<String> traceCodes = processingSourceRepo.findByIdProcessingBatchId(batch.getId())
            .stream()
            .map((s) -> s.getId().getTraceCode())
            .collect(Collectors.toList());
        return CommonResponse.ok(ProcessingView.from(batch, traceCodes));
    }

    @GetMapping("/processing")
    public CommonResponse listProcessing(@RequestParam(defaultValue = "20") int limit) {
        List<ProcessingView> list = processingRepo
            .findAllByOrderByCreatedAtDesc(PageRequest.of(0, Math.min(100, Math.max(1, limit))))
            .stream()
            .map((b) -> {
                List<String> traceCodes = processingSourceRepo.findByIdProcessingBatchId(b.getId())
                    .stream()
                    .map((s) -> s.getId().getTraceCode())
                    .collect(Collectors.toList());
                return ProcessingView.from(b, traceCodes);
            })
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    @PostMapping("/quality")
    public CommonResponse uploadQuality(@Valid @RequestBody QualityReq req) {
        var report = traceService.uploadQualityByBatchId(req.batchId, req.reportName, req.microbeIndex, req.nutritionIndex);
        return CommonResponse.ok(new Object() {
            public String id = report.getId();
            public String batchId = report.getProcessingBatch().getId();
            public String reportName = report.getReportName();
            public String microbeIndex = report.getMicrobeIndex();
            public String nutritionIndex = report.getNutritionIndex();
            public long createdAt = report.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        });
    }

    public static class ProcessingReq {
        public String batchNo;

        @NotEmpty(message = "至少关联 1 个溯源码")
        public List<String> traceCodes;

        public String additives;
        public String microbeIndex;
        public String nutritionIndex;
    }

    public static class QualityReq {
        @NotBlank(message = "批次不能为空")
        public String batchId;

        public String reportName;
        public String microbeIndex;
        public String nutritionIndex;
    }

    public static class ProcessingView {
        public String id;
        public String batchNo;
        public List<String> traceCodes;
        public String additives;
        public String microbeIndex;
        public String nutritionIndex;
        public String reportName;
        public long createdAt;

        public static ProcessingView from(ProcessingBatchEntity e, List<String> traceCodes) {
            ProcessingView v = new ProcessingView();
            v.id = e.getId();
            v.batchNo = e.getBatchNo();
            v.traceCodes = traceCodes;
            v.additives = e.getAdditives();
            v.microbeIndex = e.getMicrobeIndex();
            v.nutritionIndex = e.getNutritionIndex();
            v.reportName = e.getReportName();
            v.createdAt = e.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }
}
