package org.example.demo.api;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import org.example.demo.business.TraceService;
import org.example.demo.model.CommonResponse;
import org.example.demo.persistence.entity.DeliveryUpdateEntity;
import org.example.demo.persistence.entity.WarehouseRecordEntity;
import org.example.demo.persistence.repo.DeliveryUpdateRepository;
import org.example.demo.persistence.repo.WarehouseRecordRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logistics")
public class LogisticsController {
    private final TraceService traceService;
    private final WarehouseRecordRepository warehouseRepo;
    private final DeliveryUpdateRepository deliveryRepo;

    public LogisticsController(TraceService traceService, WarehouseRecordRepository warehouseRepo, DeliveryUpdateRepository deliveryRepo) {
        this.traceService = traceService;
        this.warehouseRepo = warehouseRepo;
        this.deliveryRepo = deliveryRepo;
    }

    @PostMapping("/warehouse")
    public CommonResponse createWarehouse(@Valid @RequestBody WarehouseReq req) {
        WarehouseRecordEntity entity = traceService.addWarehouse(req.batchNo, req.temperature, req.humidity);
        traceService.syncLogisticsToChainForBatch(req.batchNo);
        return CommonResponse.ok(WarehouseView.from(entity));
    }

    @GetMapping("/warehouse")
    public CommonResponse listWarehouse(@RequestParam(defaultValue = "20") int limit) {
        List<WarehouseView> list = warehouseRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, Math.min(100, Math.max(1, limit))))
            .stream()
            .map(WarehouseView::from)
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    @PostMapping("/delivery")
    public CommonResponse createDelivery(@Valid @RequestBody DeliveryReq req) {
        DeliveryUpdateEntity entity = traceService.addDelivery(req.batchNo, req.receiverInfo, req.geoInfo);
        traceService.syncLogisticsToChainForBatch(req.batchNo);
        return CommonResponse.ok(DeliveryView.from(entity));
    }

    @GetMapping("/delivery")
    public CommonResponse listDelivery(@RequestParam(defaultValue = "20") int limit) {
        List<DeliveryView> list = deliveryRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, Math.min(100, Math.max(1, limit))))
            .stream()
            .map(DeliveryView::from)
            .collect(Collectors.toList());
        return CommonResponse.ok(list);
    }

    public static class WarehouseReq {
        @NotBlank(message = "批次号不能为空")
        public String batchNo;

        @NotNull(message = "仓内温度不能为空")
        public BigDecimal temperature;

        @NotNull(message = "仓内湿度不能为空")
        public BigDecimal humidity;
    }

    public static class DeliveryReq {
        @NotBlank(message = "批次号不能为空")
        public String batchNo;

        @NotBlank(message = "签收人信息不能为空")
        public String receiverInfo;

        @NotBlank(message = "地理信息不能为空")
        public String geoInfo;
    }

    public static class WarehouseView {
        public String id;
        public String batchNo;
        public BigDecimal temperature;
        public BigDecimal humidity;
        public long createdAt;

        public static WarehouseView from(WarehouseRecordEntity e) {
            WarehouseView v = new WarehouseView();
            v.id = e.getId();
            v.batchNo = e.getBatchNo();
            v.temperature = e.getTemperature();
            v.humidity = e.getHumidity();
            v.createdAt = e.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }

    public static class DeliveryView {
        public String id;
        public String batchNo;
        public String receiverInfo;
        public String geoInfo;
        public long createdAt;

        public static DeliveryView from(DeliveryUpdateEntity e) {
            DeliveryView v = new DeliveryView();
            v.id = e.getId();
            v.batchNo = e.getBatchNo();
            v.receiverInfo = e.getReceiverInfo();
            v.geoInfo = e.getGeoInfo();
            v.createdAt = e.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            return v;
        }
    }
}
