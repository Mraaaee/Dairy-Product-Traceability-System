package org.example.demo.service;

import java.lang.Exception;
import java.lang.String;
import java.util.Arrays;
import javax.annotation.PostConstruct;
import org.example.demo.constants.ContractConstants;
import org.example.demo.model.bo.DairyTraceabilityAddRetailInfoInputBO;
import org.example.demo.model.bo.DairyTraceabilityFileComplaintInputBO;
import org.example.demo.model.bo.DairyTraceabilityGetProductTraceInputBO;
import org.example.demo.model.bo.DairyTraceabilityIsFactoryInputBO;
import org.example.demo.model.bo.DairyTraceabilityIsLogisticsInputBO;
import org.example.demo.model.bo.DairyTraceabilityIsRancherInputBO;
import org.example.demo.model.bo.DairyTraceabilityIsRetailerInputBO;
import org.example.demo.model.bo.DairyTraceabilityProductComplaintsInputBO;
import org.example.demo.model.bo.DairyTraceabilityProductsInputBO;
import org.example.demo.model.bo.DairyTraceabilityRecordProcessingInputBO;
import org.example.demo.model.bo.DairyTraceabilityRecordTransportInputBO;
import org.example.demo.model.bo.DairyTraceabilityRegisterMilkSourceInputBO;
import org.example.demo.model.bo.DairyTraceabilitySetRoleInputBO;
import org.example.demo.model.bo.DairyTraceabilityUpdateComplaintStatusInputBO;
import org.example.demo.model.bo.DairyTraceabilityUpdateLogisticsInputBO;
import org.fisco.bcos.sdk.v3.client.Client;
import org.fisco.bcos.sdk.v3.transaction.manager.AssembleTransactionProcessor;
import org.fisco.bcos.sdk.v3.transaction.manager.TransactionProcessorFactory;
import org.fisco.bcos.sdk.v3.transaction.model.dto.CallResponse;
import org.fisco.bcos.sdk.v3.transaction.model.dto.TransactionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DairyTraceabilityService {
  @Value("${contract.dairyTraceabilityAddress}")
  private String address;

  @Autowired
  private Client client;

  private AssembleTransactionProcessor txProcessor;

  public DairyTraceabilityService() {}

  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  public Client getClient() {
    return client;
  }

  public void setClient(Client client) {
    this.client = client;
  }

  public AssembleTransactionProcessor getTxProcessor() {
    return txProcessor;
  }

  public void setTxProcessor(AssembleTransactionProcessor txProcessor) {
    this.txProcessor = txProcessor;
  }

  @PostConstruct
  public void init() throws Exception {
    this.txProcessor = TransactionProcessorFactory.createAssembleTransactionProcessor(this.client, this.client.getCryptoSuite().getCryptoKeyPair());
  }

  public CallResponse products(DairyTraceabilityProductsInputBO input) throws Exception {
    return this.txProcessor.sendCall(this.client.getCryptoSuite().getCryptoKeyPair().getAddress(), this.address, ContractConstants.DairyTraceabilityAbi, "products", input.toArgs());
  }

  public TransactionResponse fileComplaint(DairyTraceabilityFileComplaintInputBO input) throws
      Exception {
    return this.txProcessor.sendTransactionAndGetResponse(this.address, ContractConstants.DairyTraceabilityAbi, "fileComplaint", input.toArgs());
  }

  public CallResponse isLogistics(DairyTraceabilityIsLogisticsInputBO input) throws Exception {
    return this.txProcessor.sendCall(this.client.getCryptoSuite().getCryptoKeyPair().getAddress(), this.address, ContractConstants.DairyTraceabilityAbi, "isLogistics", input.toArgs());
  }

  public TransactionResponse updateLogistics(DairyTraceabilityUpdateLogisticsInputBO input) throws
      Exception {
    return this.txProcessor.sendTransactionAndGetResponse(this.address, ContractConstants.DairyTraceabilityAbi, "updateLogistics", input.toArgs());
  }

  public TransactionResponse registerMilkSource(DairyTraceabilityRegisterMilkSourceInputBO input)
      throws Exception {
    return this.txProcessor.sendTransactionAndGetResponse(this.address, ContractConstants.DairyTraceabilityAbi, "registerMilkSource", input.toArgs());
  }

  public TransactionResponse addRetailInfo(DairyTraceabilityAddRetailInfoInputBO input) throws
      Exception {
    return this.txProcessor.sendTransactionAndGetResponse(this.address, ContractConstants.DairyTraceabilityAbi, "addRetailInfo", input.toArgs());
  }

  public TransactionResponse recordTransport(DairyTraceabilityRecordTransportInputBO input) throws
      Exception {
    return this.txProcessor.sendTransactionAndGetResponse(this.address, ContractConstants.DairyTraceabilityAbi, "recordTransport", input.toArgs());
  }

  public CallResponse productComplaints(DairyTraceabilityProductComplaintsInputBO input) throws
      Exception {
    return this.txProcessor.sendCall(this.client.getCryptoSuite().getCryptoKeyPair().getAddress(), this.address, ContractConstants.DairyTraceabilityAbi, "productComplaints", input.toArgs());
  }

  public CallResponse isFactory(DairyTraceabilityIsFactoryInputBO input) throws Exception {
    return this.txProcessor.sendCall(this.client.getCryptoSuite().getCryptoKeyPair().getAddress(), this.address, ContractConstants.DairyTraceabilityAbi, "isFactory", input.toArgs());
  }

  public TransactionResponse recordProcessing(DairyTraceabilityRecordProcessingInputBO input) throws
      Exception {
    return this.txProcessor.sendTransactionAndGetResponse(this.address, ContractConstants.DairyTraceabilityAbi, "recordProcessing", input.toArgs());
  }

  public CallResponse isRetailer(DairyTraceabilityIsRetailerInputBO input) throws Exception {
    return this.txProcessor.sendCall(this.client.getCryptoSuite().getCryptoKeyPair().getAddress(), this.address, ContractConstants.DairyTraceabilityAbi, "isRetailer", input.toArgs());
  }

  public TransactionResponse updateComplaintStatus(
      DairyTraceabilityUpdateComplaintStatusInputBO input) throws Exception {
    return this.txProcessor.sendTransactionAndGetResponse(this.address, ContractConstants.DairyTraceabilityAbi, "updateComplaintStatus", input.toArgs());
  }

  public TransactionResponse setRole(DairyTraceabilitySetRoleInputBO input) throws Exception {
    return this.txProcessor.sendTransactionAndGetResponse(this.address, ContractConstants.DairyTraceabilityAbi, "setRole", input.toArgs());
  }

  public CallResponse admin() throws Exception {
    return this.txProcessor.sendCall(this.client.getCryptoSuite().getCryptoKeyPair().getAddress(), this.address, ContractConstants.DairyTraceabilityAbi, "admin", Arrays.asList());
  }

  public CallResponse isRancher(DairyTraceabilityIsRancherInputBO input) throws Exception {
    return this.txProcessor.sendCall(this.client.getCryptoSuite().getCryptoKeyPair().getAddress(), this.address, ContractConstants.DairyTraceabilityAbi, "isRancher", input.toArgs());
  }

  public CallResponse getProductTrace(DairyTraceabilityGetProductTraceInputBO input) throws
      Exception {
    return this.txProcessor.sendCall(this.client.getCryptoSuite().getCryptoKeyPair().getAddress(), this.address, ContractConstants.DairyTraceabilityAbi, "getProductTrace", input.toArgs());
  }
}
