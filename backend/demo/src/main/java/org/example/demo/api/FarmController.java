package org.example.demo.api;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import org.example.demo.business.TraceService;
import org.example.demo.model.CommonResponse;
import org.example.demo.persistence.entity.MilkSourceRecordEntity;
import org.example.demo.persistence.entity.TransportBatchEntity;
import org.example.demo.persistence.repo.MilkSourceRecordRepository;
import org.example.demo.persistence.repo.TransportBatchRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/farm")
public class FarmController {
    private final TraceService traceService;
    private final MilkSourceRecordRepository milkRepo;
    private final TransportBatchRepository transportRepo;

    public FarmController(TraceService traceService, MilkSourceRecordRepository milkRepo, TransportBatchRepository transportRepo) {
        this.traceService = traceService;
        this.milkRepo = milkRepo;
        this.transportRepo = transportRepo;
    }

    @PostMapping("/milk-sources")
    public CommonResponse createMilkSource(@Valid @RequestBody MilkSourceReq req) {
        MilkSourceRecordEntity entity = traceService.addMilkSource(
            req.cowId,
            req.farmId,
            LocalDateTime.parse(req.milkingTime),
            req.fat,
            req.protein,
            req.bacteria,
            req.qualified
        );
        return CommonResponse.ok(MilkSourceView.from(entity));
    }

    @GetMapping("/milk-sources")
    public CommonResponse listMilkSources(@RequestParam(defaultValue = "20") int limit) {
        List<MilkSourceView> list = milkRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, Math.min(100, Math.max(1, limit))))
            .stream()
            .map(MilkSourceView::from)
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    @PostMapping("/transports")
    public CommonResponse createTransport(@Valid @RequestBody TransportReq req) {
        TransportBatchEntity entity = traceService.addTransport(req.traceCode, req.coldChainTemp, req.vehicleInfo);
        return CommonResponse.ok(TransportView.from(entity));
    }

    @GetMapping("/transports")
    public CommonResponse listTransports(@RequestParam(defaultValue = "20") int limit) {
        List<TransportView> list = transportRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, Math.min(100, Math.max(1, limit))))
            .stream()
            .map(TransportView::from)
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    public static class MilkSourceReq {
        @NotBlank(message = "奶牛编号不能为空")
        public String cowId;

        @NotBlank(message = "牧场编号不能为空")
        public String farmId;

        @NotBlank(message = "挤奶时间不能为空")
        public String milkingTime;

        @NotNull(message = "脂肪含量不能为空")
        public BigDecimal fat;

        @NotNull(message = "蛋白质含量不能为空")
        public BigDecimal protein;

        @NotNull(message = "菌落数不能为空")
        public Integer bacteria;

        public boolean qualified;
    }

    public static class TransportReq {
        @NotBlank(message = "溯源码不能为空")
        public String traceCode;

        @NotNull(message = "冷链温度不能为空")
        public BigDecimal coldChainTemp;

        @NotBlank(message = "运输车辆信息不能为空")
        public String vehicleInfo;
    }

    public static class MilkSourceView {
        public String id;
        public String cowId;
        public String milkingTime;
        public String farmId;
        public BigDecimal fat;
        public BigDecimal protein;
        public int bacteria;
        public boolean qualified;
        public String traceCode;
        public long createdAt;

        public static MilkSourceView from(MilkSourceRecordEntity e) {
            MilkSourceView v = new MilkSourceView();
            v.id = e.getId();
            v.cowId = e.getCowId();
            v.milkingTime = e.getMilkingTime().toString();
            v.farmId = e.getFarmId();
            v.fat = e.getFat();
            v.protein = e.getProtein();
            v.bacteria = e.getBacteria() == null ? 0 : e.getBacteria();
            v.qualified = Boolean.TRUE.equals(e.getQualified());
            v.traceCode = e.getTraceCode();
            v.createdAt = e.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }

    public static class TransportView {
        public String id;
        public String traceCode;
        public BigDecimal coldChainTemp;
        public String vehicleInfo;
        public long createdAt;

        public static TransportView from(TransportBatchEntity e) {
            TransportView v = new TransportView();
            v.id = e.getId();
            v.traceCode = e.getTraceCode();
            v.coldChainTemp = e.getColdChainTemp();
            v.vehicleInfo = e.getVehicleInfo();
            v.createdAt = e.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }
}
