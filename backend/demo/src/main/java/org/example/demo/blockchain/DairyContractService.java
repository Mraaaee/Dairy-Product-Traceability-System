package org.example.demo.blockchain;

import java.math.BigInteger;
import javax.annotation.PostConstruct;
import org.example.demo.config.ContractConfig;
import org.example.demo.contracts.DairyTraceability;
import org.fisco.bcos.sdk.v3.codec.datatypes.generated.tuples.generated.Tuple5;
import org.fisco.bcos.sdk.v3.client.Client;
import org.fisco.bcos.sdk.v3.model.TransactionReceipt;
import org.fisco.bcos.sdk.v3.transaction.model.exception.ContractException;
import org.springframework.stereotype.Service;

@Service
public class DairyContractService {
    private final Client client;
    private final ContractConfig contractConfig;
    private DairyTraceability contract;

    public DairyContractService(Client client, ContractConfig contractConfig) {
        this.client = client;
        this.contractConfig = contractConfig;
    }

    @PostConstruct
    public void init() {
        String address = contractConfig.getDairyTraceabilityAddress();
        if (address == null || address.isBlank()) {
            return;
        }
        this.contract = DairyTraceability.load(address, client, client.getCryptoSuite().getCryptoKeyPair());
    }

    public BigInteger registerMilkSource(String cowId, String testData, boolean qualityPass) {
        ensureReady();
        TransactionReceipt receipt = contract.registerMilkSource(cowId, testData, qualityPass);
        return contract.getRegisterMilkSourceOutput(receipt).getValue1();
    }

    public void recordTransport(BigInteger traceId, BigInteger temp, String vehicleInfo) {
        ensureReady();
        contract.recordTransport(traceId, temp, vehicleInfo);
    }

    public void recordProcessing(BigInteger traceId, String additives, String batchNumber, String microbes, String nutrition) {
        ensureReady();
        contract.recordProcessing(traceId, additives, batchNumber, microbes, nutrition);
    }

    public void updateLogistics(BigInteger traceId, BigInteger warehouseTemp, BigInteger humidity, String receiver, String geo) {
        ensureReady();
        contract.updateLogistics(traceId, warehouseTemp, humidity, receiver, geo);
    }

    public void addRetailInfo(BigInteger traceId, String shelf, String promo) {
        ensureReady();
        contract.addRetailInfo(traceId, shelf, promo);
    }

    public Tuple5<DairyTraceability.RanchData, DairyTraceability.FactoryData, DairyTraceability.LogisticsData, DairyTraceability.RetailData, BigInteger> getProductTrace(BigInteger traceId)
        throws ContractException {
        ensureReady();
        return contract.getProductTrace(traceId);
    }

    public void fileComplaint(BigInteger traceId, String content) {
        ensureReady();
        contract.fileComplaint(traceId, content);
    }

    public static BigInteger parseTraceId(String traceCode) {
        try {
            return new BigInteger(traceCode.trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException("溯源码格式不正确");
        }
    }

    private void ensureReady() {
        if (contract == null) {
            throw new IllegalStateException("链上合约未配置或未初始化：请检查 contract.dairyTraceabilityAddress");
        }
    }
}
