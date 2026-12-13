package org.example.demo.business;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.example.demo.blockchain.DairyContractService;
import org.example.demo.persistence.entity.AlertEntity;
import org.example.demo.persistence.entity.DeliveryUpdateEntity;
import org.example.demo.persistence.entity.MilkSourceRecordEntity;
import org.example.demo.persistence.entity.ProcessingBatchEntity;
import org.example.demo.persistence.entity.ProcessingBatchSourceEntity;
import org.example.demo.persistence.entity.ProcessingBatchSourceKey;
import org.example.demo.persistence.entity.QualityReportEntity;
import org.example.demo.persistence.entity.SalesLinkEntity;
import org.example.demo.persistence.entity.TransportBatchEntity;
import org.example.demo.persistence.entity.WarehouseRecordEntity;
import org.example.demo.persistence.repo.AlertRepository;
import org.example.demo.persistence.repo.DeliveryUpdateRepository;
import org.example.demo.persistence.repo.MilkSourceRecordRepository;
import org.example.demo.persistence.repo.ProcessingBatchRepository;
import org.example.demo.persistence.repo.ProcessingBatchSourceRepository;
import org.example.demo.persistence.repo.QualityReportRepository;
import org.example.demo.persistence.repo.SalesLinkRepository;
import org.example.demo.persistence.repo.TransportBatchRepository;
import org.example.demo.persistence.repo.WarehouseRecordRepository;
import org.example.demo.util.IdUtil;
import org.fisco.bcos.sdk.v3.transaction.model.exception.ContractException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TraceService {
    private final DairyContractService contractService;
    private final MilkSourceRecordRepository milkRepo;
    private final TransportBatchRepository transportRepo;
    private final ProcessingBatchRepository processingRepo;
    private final ProcessingBatchSourceRepository processingSourceRepo;
    private final QualityReportRepository qualityRepo;
    private final WarehouseRecordRepository warehouseRepo;
    private final DeliveryUpdateRepository deliveryRepo;
    private final SalesLinkRepository salesRepo;
    private final AlertRepository alertRepo;

    public TraceService(
        DairyContractService contractService,
        MilkSourceRecordRepository milkRepo,
        TransportBatchRepository transportRepo,
        ProcessingBatchRepository processingRepo,
        ProcessingBatchSourceRepository processingSourceRepo,
        QualityReportRepository qualityRepo,
        WarehouseRecordRepository warehouseRepo,
        DeliveryUpdateRepository deliveryRepo,
        SalesLinkRepository salesRepo,
        AlertRepository alertRepo
    ) {
        this.contractService = contractService;
        this.milkRepo = milkRepo;
        this.transportRepo = transportRepo;
        this.processingRepo = processingRepo;
        this.processingSourceRepo = processingSourceRepo;
        this.qualityRepo = qualityRepo;
        this.warehouseRepo = warehouseRepo;
        this.deliveryRepo = deliveryRepo;
        this.salesRepo = salesRepo;
        this.alertRepo = alertRepo;
    }

    @Transactional
    public MilkSourceRecordEntity addMilkSource(
        String cowId,
        String farmId,
        LocalDateTime milkingTime,
        BigDecimal fat,
        BigDecimal protein,
        int bacteria,
        boolean qualified
    ) {
        String testData = String.format(
            "{\"milkingTime\":\"%s\",\"fat\":%s,\"protein\":%s,\"bacteria\":%d}",
            milkingTime.toString(),
            fat.toPlainString(),
            protein.toPlainString(),
            bacteria
        );
        BigInteger traceId = contractService.registerMilkSource(cowId, testData, qualified);
        String traceCode = traceId.toString();

        LocalDateTime now = LocalDateTime.now();
        MilkSourceRecordEntity entity = new MilkSourceRecordEntity();
        entity.setId(IdUtil.newId());
        entity.setTraceCode(traceCode);
        entity.setCowId(cowId.trim());
        entity.setFarmId(farmId.trim());
        entity.setMilkingTime(milkingTime);
        entity.setFat(fat);
        entity.setProtein(protein);
        entity.setBacteria(bacteria);
        entity.setQualified(qualified);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        milkRepo.save(entity);

        if (!qualified) {
            upsertAlert(AlertEntity.Type.原奶不合格, traceCode, "原奶检测不合格，已禁止进入加工环节：" + traceCode);
        }
        return entity;
    }

    @Transactional
    public TransportBatchEntity addTransport(String traceCode, BigDecimal coldChainTemp, String vehicleInfo) {
        BigInteger traceId = DairyContractService.parseTraceId(traceCode);
        contractService.recordTransport(traceId, coldChainTemp.toBigInteger(), vehicleInfo.trim());

        LocalDateTime now = LocalDateTime.now();
        TransportBatchEntity entity = new TransportBatchEntity();
        entity.setId(IdUtil.newId());
        entity.setTraceCode(traceCode.trim());
        entity.setColdChainTemp(coldChainTemp);
        entity.setVehicleInfo(vehicleInfo.trim());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        transportRepo.save(entity);

        if (coldChainTemp.compareTo(BigDecimal.ZERO) < 0 || coldChainTemp.compareTo(new BigDecimal("4")) > 0) {
            upsertAlert(AlertEntity.Type.运输温度异常, traceCode, "运输温度异常（建议 0~4°C）：" + coldChainTemp + "°C");
        }
        return entity;
    }

    @Transactional
    public ProcessingBatchEntity addProcessing(
        String batchNo,
        List<String> traceCodes,
        String additives,
        String microbeIndex,
        String nutritionIndex
    ) {
        if (traceCodes == null || traceCodes.isEmpty()) throw new IllegalArgumentException("至少关联 1 个溯源码");
        String b = batchNo == null || batchNo.trim().isEmpty() ? createBatchNo() : batchNo.trim();

        ProcessingBatchEntity batch = processingRepo.findByBatchNo(b).orElseGet(() -> {
            LocalDateTime now = LocalDateTime.now();
            ProcessingBatchEntity e = new ProcessingBatchEntity();
            e.setId(IdUtil.newId());
            e.setBatchNo(b);
            e.setAdditives(additives == null ? "" : additives.trim());
            e.setMicrobeIndex(microbeIndex == null ? "" : microbeIndex.trim());
            e.setNutritionIndex(nutritionIndex == null ? "" : nutritionIndex.trim());
            e.setCreatedAt(now);
            e.setUpdatedAt(now);
            return processingRepo.save(e);
        });

        batch.setAdditives(additives == null ? "" : additives.trim());
        batch.setMicrobeIndex(microbeIndex == null ? "" : microbeIndex.trim());
        batch.setNutritionIndex(nutritionIndex == null ? "" : nutritionIndex.trim());
        batch.setUpdatedAt(LocalDateTime.now());
        processingRepo.save(batch);

        for (String traceCode : traceCodes.stream().map(String::trim).filter((s) -> !s.isEmpty()).collect(Collectors.toList())) {
            BigInteger traceId = DairyContractService.parseTraceId(traceCode);
            contractService.recordProcessing(traceId, batch.getAdditives(), batch.getBatchNo(), batch.getMicrobeIndex(), batch.getNutritionIndex());
            ProcessingBatchSourceKey key = new ProcessingBatchSourceKey();
            key.setProcessingBatchId(batch.getId());
            key.setTraceCode(traceCode);
            if (!processingSourceRepo.existsById(key)) {
                ProcessingBatchSourceEntity link = new ProcessingBatchSourceEntity();
                link.setId(key);
                link.setCreatedAt(LocalDateTime.now());
                processingSourceRepo.save(link);
            }
        }
        return batch;
    }

    @Transactional
    public QualityReportEntity uploadQualityByBatchId(String batchId, String reportName, String microbeIndex, String nutritionIndex) {
        ProcessingBatchEntity batch = processingRepo.findById(batchId).orElseThrow(() -> new IllegalArgumentException("批次不存在"));
        batch.setReportName(reportName == null || reportName.trim().isEmpty() ? null : reportName.trim());
        if (microbeIndex != null) batch.setMicrobeIndex(microbeIndex.trim());
        if (nutritionIndex != null) batch.setNutritionIndex(nutritionIndex.trim());
        batch.setUpdatedAt(LocalDateTime.now());
        processingRepo.save(batch);

        List<ProcessingBatchSourceEntity> sources = processingSourceRepo.findByIdProcessingBatchId(batch.getId());
        for (ProcessingBatchSourceEntity s : sources) {
            BigInteger traceId = DairyContractService.parseTraceId(s.getId().getTraceCode());
            contractService.recordProcessing(traceId, batch.getAdditives(), batch.getBatchNo(), batch.getMicrobeIndex(), batch.getNutritionIndex());
        }

        QualityReportEntity report = new QualityReportEntity();
        report.setId(IdUtil.newId());
        report.setProcessingBatch(batch);
        report.setReportName(batch.getReportName());
        report.setMicrobeIndex(batch.getMicrobeIndex());
        report.setNutritionIndex(batch.getNutritionIndex());
        report.setCreatedAt(LocalDateTime.now());
        return qualityRepo.save(report);
    }

    @Transactional
    public WarehouseRecordEntity addWarehouse(String batchNo, BigDecimal temperature, BigDecimal humidity) {
        LocalDateTime now = LocalDateTime.now();
        WarehouseRecordEntity entity = new WarehouseRecordEntity();
        entity.setId(IdUtil.newId());
        entity.setBatchNo(batchNo.trim());
        entity.setTemperature(temperature);
        entity.setHumidity(humidity);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        warehouseRepo.save(entity);

        boolean tempBad = temperature.compareTo(BigDecimal.ZERO) < 0 || temperature.compareTo(new BigDecimal("10")) > 0;
        boolean humBad = humidity.compareTo(new BigDecimal("30")) < 0 || humidity.compareTo(new BigDecimal("80")) > 0;
        if (tempBad || humBad) {
            List<String> parts = new ArrayList<>();
            if (tempBad) parts.add("温度 " + temperature + "°C");
            if (humBad) parts.add("湿度 " + humidity + "%");
            upsertAlert(AlertEntity.Type.仓储环境异常, batchNo.trim(), "仓储环境异常（建议温度 0~10°C、湿度 30~80%）：" + String.join("，", parts));
        }
        return entity;
    }

    @Transactional
    public DeliveryUpdateEntity addDelivery(String batchNo, String receiverInfo, String geoInfo) {
        LocalDateTime now = LocalDateTime.now();
        DeliveryUpdateEntity entity = new DeliveryUpdateEntity();
        entity.setId(IdUtil.newId());
        entity.setBatchNo(batchNo.trim());
        entity.setReceiverInfo(receiverInfo.trim());
        entity.setGeoInfo(geoInfo.trim());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        deliveryRepo.save(entity);
        return entity;
    }

    @Transactional
    public SalesLinkEntity addSales(String batchNo, String shelfLocation, String promotion) {
        LocalDateTime now = LocalDateTime.now();
        SalesLinkEntity entity = new SalesLinkEntity();
        entity.setId(IdUtil.newId());
        entity.setBatchNo(batchNo.trim());
        entity.setShelfLocation(shelfLocation.trim());
        entity.setPromotion(promotion == null ? "" : promotion.trim());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        salesRepo.save(entity);
        return entity;
    }

    @Transactional
    public void syncLogisticsToChainForBatch(String batchNo) {
        ProcessingBatchEntity batch = processingRepo.findByBatchNo(batchNo.trim()).orElseThrow(() -> new IllegalArgumentException("批次不存在"));
        List<ProcessingBatchSourceEntity> sources = processingSourceRepo.findByIdProcessingBatchId(batch.getId());
        WarehouseRecordEntity w = warehouseRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 1))
            .stream()
            .filter((x) -> Objects.equals(x.getBatchNo(), batchNo.trim()))
            .findFirst()
            .orElse(null);
        DeliveryUpdateEntity d = deliveryRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 1))
            .stream()
            .filter((x) -> Objects.equals(x.getBatchNo(), batchNo.trim()))
            .findFirst()
            .orElse(null);

        BigInteger warehouseTemp = w == null ? BigInteger.ZERO : w.getTemperature().toBigInteger();
        BigInteger hum = w == null ? BigInteger.ZERO : w.getHumidity().toBigInteger();
        String receiver = d == null ? "" : d.getReceiverInfo();
        String geo = d == null ? "" : d.getGeoInfo();

        for (ProcessingBatchSourceEntity s : sources) {
            BigInteger traceId = DairyContractService.parseTraceId(s.getId().getTraceCode());
            contractService.updateLogistics(traceId, warehouseTemp, hum, receiver, geo);
        }
    }

    @Transactional
    public void syncSalesToChainForBatch(String batchNo, String shelfLocation, String promotion) {
        ProcessingBatchEntity batch = processingRepo.findByBatchNo(batchNo.trim()).orElseThrow(() -> new IllegalArgumentException("批次不存在"));
        List<ProcessingBatchSourceEntity> sources = processingSourceRepo.findByIdProcessingBatchId(batch.getId());
        for (ProcessingBatchSourceEntity s : sources) {
            BigInteger traceId = DairyContractService.parseTraceId(s.getId().getTraceCode());
            contractService.addRetailInfo(traceId, shelfLocation.trim(), promotion == null ? "" : promotion.trim());
        }
    }

    public List<EventView> traceLifecycle(String code) {
        String input = code == null ? "" : code.trim();
        if (input.isEmpty()) return List.of();

        List<EventView> events = new ArrayList<>();
        MilkSourceRecordEntity milk = milkRepo.findByTraceCode(input).orElse(null);
        if (milk != null) {
            events.add(new EventView(
                toEpoch(milk.getMilkingTime()),
                "奶源登记",
                String.format("奶牛编号：%s｜检测：脂肪 %s、蛋白 %s、菌落数 %d｜结果：%s",
                    milk.getCowId(),
                    milk.getFat().toPlainString(),
                    milk.getProtein().toPlainString(),
                    milk.getBacteria(),
                    Boolean.TRUE.equals(milk.getQualified()) ? "合格" : "不合格"
                )
            ));
        }

        transportRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 200))
            .stream()
            .filter((t) -> Objects.equals(t.getTraceCode(), input))
            .forEach((t) -> events.add(new EventView(
                toEpoch(t.getCreatedAt()),
                "运输批次记录",
                "冷链温度：" + t.getColdChainTemp() + "°C｜车辆：" + t.getVehicleInfo()
            )));

        ProcessingBatchEntity processingByBatch = processingRepo.findByBatchNo(input).orElse(null);
        List<String> batchNos = new ArrayList<>();
        if (processingByBatch != null) batchNos.add(processingByBatch.getBatchNo());

        processingRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 200))
            .stream()
            .filter((b) -> {
                List<ProcessingBatchSourceEntity> sources = processingSourceRepo.findByIdProcessingBatchId(b.getId());
                return sources.stream().anyMatch((s) -> Objects.equals(s.getId().getTraceCode(), input));
            })
            .forEach((b) -> {
                batchNos.add(b.getBatchNo());
                events.add(new EventView(
                    toEpoch(b.getCreatedAt()),
                    "生产加工记录",
                    "批次号：" + b.getBatchNo() + "｜添加剂：" + (b.getAdditives().isEmpty() ? "-" : b.getAdditives()) +
                        "｜质检：微生物 " + (b.getMicrobeIndex().isEmpty() ? "-" : b.getMicrobeIndex()) +
                        "，营养 " + (b.getNutritionIndex().isEmpty() ? "-" : b.getNutritionIndex())
                ));
            });

        for (String batchNo : batchNos.stream().distinct().collect(Collectors.toList())) {
            warehouseRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 200))
                .stream()
                .filter((w) -> Objects.equals(w.getBatchNo(), batchNo))
                .forEach((w) -> events.add(new EventView(
                    toEpoch(w.getCreatedAt()),
                    "仓储环境监测",
                    "批次号：" + batchNo + "｜温度：" + w.getTemperature() + "°C｜湿度：" + w.getHumidity() + "%"
                )));
            deliveryRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 200))
                .stream()
                .filter((d) -> Objects.equals(d.getBatchNo(), batchNo))
                .forEach((d) -> events.add(new EventView(
                    toEpoch(d.getCreatedAt()),
                    "配送信息更新",
                    "批次号：" + batchNo + "｜签收人：" + d.getReceiverInfo() + "｜地理信息：" + d.getGeoInfo()
                )));
            salesRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 200))
                .stream()
                .filter((s) -> Objects.equals(s.getBatchNo(), batchNo))
                .forEach((s) -> events.add(new EventView(
                    toEpoch(s.getCreatedAt()),
                    "销售关联",
                    "批次号：" + batchNo + "｜货架位置：" + s.getShelfLocation() + "｜促销：" + (s.getPromotion().isEmpty() ? "-" : s.getPromotion())
                )));
        }

        events.sort(Comparator.comparingLong(EventView::getTime));
        return events;
    }

    public ContractTraceView traceFromChain(String traceCode) throws ContractException {
        BigInteger traceId = DairyContractService.parseTraceId(traceCode);
        var t = contractService.getProductTrace(traceId);
        ContractTraceView v = new ContractTraceView();
        v.setTraceCode(traceCode.trim());
        v.setCowId(t.getValue1().cowId);
        v.setTestData(t.getValue1().testData);
        v.setQualityPass(Boolean.TRUE.equals(t.getValue1().qualityPass));
        v.setTransportTemp(t.getValue3().warehouseTemp);
        v.setTransportVehicle(t.getValue1().operator);
        v.setBatchNo(t.getValue2().batchNumber);
        v.setMicrobes(t.getValue2().microbiometrics);
        v.setNutrition(t.getValue2().nutrition);
        v.setWarehouseTemp(t.getValue3().warehouseTemp);
        v.setHumidity(t.getValue3().humidity);
        v.setReceiver(t.getValue3().receiverInfo);
        v.setGeo(t.getValue3().geoLocation);
        v.setShelf(t.getValue4().shelfLocation);
        v.setPromo(t.getValue4().promotionInfo);
        v.setStatus(t.getValue5());
        return v;
    }

    private void upsertAlert(AlertEntity.Type type, String ref, String message) {
        AlertEntity exists = alertRepo.findByTypeAndRef(type, ref).orElse(null);
        if (exists != null) return;
        LocalDateTime now = LocalDateTime.now();
        AlertEntity a = new AlertEntity();
        a.setId(IdUtil.newId());
        a.setType(type);
        a.setRef(ref);
        a.setMessage(message);
        a.setResolved(false);
        a.setCreatedAt(now);
        a.setUpdatedAt(now);
        alertRepo.save(a);
    }

    private static String createBatchNo() {
        LocalDateTime now = LocalDateTime.now();
        String y = String.valueOf(now.getYear());
        String m = String.format("%02d", now.getMonthValue());
        String d = String.format("%02d", now.getDayOfMonth());
        String rand = IdUtil.newId().substring(0, 4).toUpperCase();
        return "B" + y + m + d + "-" + rand;
    }

    private static long toEpoch(LocalDateTime dt) {
        return dt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public static class EventView {
        private long time;
        private String title;
        private String detail;

        public EventView(long time, String title, String detail) {
            this.time = time;
            this.title = title;
            this.detail = detail;
        }

        public long getTime() {
            return time;
        }

        public String getTitle() {
            return title;
        }

        public String getDetail() {
            return detail;
        }
    }

    public static class ContractTraceView {
        private String traceCode;
        private String cowId;
        private String testData;
        private boolean qualityPass;
        private BigInteger status;
        private String batchNo;
        private String microbes;
        private String nutrition;
        private BigInteger warehouseTemp;
        private BigInteger humidity;
        private String receiver;
        private String geo;
        private String shelf;
        private String promo;
        private BigInteger transportTemp;
        private String transportVehicle;

        public String getTraceCode() { return traceCode; }
        public void setTraceCode(String traceCode) { this.traceCode = traceCode; }
        public String getCowId() { return cowId; }
        public void setCowId(String cowId) { this.cowId = cowId; }
        public String getTestData() { return testData; }
        public void setTestData(String testData) { this.testData = testData; }
        public boolean isQualityPass() { return qualityPass; }
        public void setQualityPass(boolean qualityPass) { this.qualityPass = qualityPass; }
        public BigInteger getStatus() { return status; }
        public void setStatus(BigInteger status) { this.status = status; }
        public String getBatchNo() { return batchNo; }
        public void setBatchNo(String batchNo) { this.batchNo = batchNo; }
        public String getMicrobes() { return microbes; }
        public void setMicrobes(String microbes) { this.microbes = microbes; }
        public String getNutrition() { return nutrition; }
        public void setNutrition(String nutrition) { this.nutrition = nutrition; }
        public BigInteger getWarehouseTemp() { return warehouseTemp; }
        public void setWarehouseTemp(BigInteger warehouseTemp) { this.warehouseTemp = warehouseTemp; }
        public BigInteger getHumidity() { return humidity; }
        public void setHumidity(BigInteger humidity) { this.humidity = humidity; }
        public String getReceiver() { return receiver; }
        public void setReceiver(String receiver) { this.receiver = receiver; }
        public String getGeo() { return geo; }
        public void setGeo(String geo) { this.geo = geo; }
        public String getShelf() { return shelf; }
        public void setShelf(String shelf) { this.shelf = shelf; }
        public String getPromo() { return promo; }
        public void setPromo(String promo) { this.promo = promo; }
        public BigInteger getTransportTemp() { return transportTemp; }
        public void setTransportTemp(BigInteger transportTemp) { this.transportTemp = transportTemp; }
        public String getTransportVehicle() { return transportVehicle; }
        public void setTransportVehicle(String transportVehicle) { this.transportVehicle = transportVehicle; }
    }
}

