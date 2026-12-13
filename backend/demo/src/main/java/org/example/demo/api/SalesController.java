package org.example.demo.api;

import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import org.example.demo.business.TraceService;
import org.example.demo.model.CommonResponse;
import org.example.demo.persistence.entity.SalesLinkEntity;
import org.example.demo.persistence.repo.SalesLinkRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
    private final TraceService traceService;
    private final SalesLinkRepository salesRepo;

    public SalesController(TraceService traceService, SalesLinkRepository salesRepo) {
        this.traceService = traceService;
        this.salesRepo = salesRepo;
    }

    @PostMapping("/link")
    public CommonResponse createLink(@Valid @RequestBody SalesReq req) {
        SalesLinkEntity entity = traceService.addSales(req.batchNo, req.shelfLocation, req.promotion);
        traceService.syncSalesToChainForBatch(req.batchNo, req.shelfLocation, req.promotion);
        return CommonResponse.ok(SalesView.from(entity));
    }

    @GetMapping("/link")
    public CommonResponse listLinks(@RequestParam(defaultValue = "20") int limit) {
        List<SalesView> list = salesRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, Math.min(100, Math.max(1, limit))))
            .stream()
            .map(SalesView::from)
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    public static class SalesReq {
        @NotBlank(message = "批次号不能为空")
        public String batchNo;

        @NotBlank(message = "货架位置不能为空")
        public String shelfLocation;

        public String promotion;
    }

    public static class SalesView {
        public String id;
        public String batchNo;
        public String shelfLocation;
        public String promotion;
        public long createdAt;

        public static SalesView from(SalesLinkEntity e) {
            SalesView v = new SalesView();
            v.id = e.getId();
            v.batchNo = e.getBatchNo();
            v.shelfLocation = e.getShelfLocation();
            v.promotion = e.getPromotion();
            v.createdAt = e.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }
}
