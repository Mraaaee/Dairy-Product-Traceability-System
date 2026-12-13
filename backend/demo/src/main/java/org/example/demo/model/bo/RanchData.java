package org.example.demo.model.bo;

import java.lang.Boolean;
import java.lang.String;
import java.math.BigInteger;
import org.fisco.bcos.sdk.v3.codec.datatypes.Address;
import org.fisco.bcos.sdk.v3.codec.datatypes.Bool;
import org.fisco.bcos.sdk.v3.codec.datatypes.DynamicStruct;
import org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String;
import org.fisco.bcos.sdk.v3.codec.datatypes.generated.Uint256;

public class RanchData extends DynamicStruct {
  public String cowId;

  public BigInteger milkingTime;

  public String testData;

  public Boolean qualityPass;

  public String operator;

  public RanchData(Utf8String cowId, Uint256 milkingTime, Utf8String testData, Bool qualityPass,
      Address operator) {
    super(cowId,milkingTime,testData,qualityPass,operator);
    this.cowId = cowId.getValue();
    this.milkingTime = milkingTime.getValue();
    this.testData = testData.getValue();
    this.qualityPass = qualityPass.getValue();
    this.operator = operator.getValue();
  }

  public RanchData(String cowId, BigInteger milkingTime, String testData, Boolean qualityPass,
      String operator) {
    super(new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(cowId),new org.fisco.bcos.sdk.v3.codec.datatypes.generated.Uint256(milkingTime),new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(testData),new org.fisco.bcos.sdk.v3.codec.datatypes.Bool(qualityPass),new org.fisco.bcos.sdk.v3.codec.datatypes.Address(operator));
    this.cowId = cowId;
    this.milkingTime = milkingTime;
    this.testData = testData;
    this.qualityPass = qualityPass;
    this.operator = operator;
  }
}
