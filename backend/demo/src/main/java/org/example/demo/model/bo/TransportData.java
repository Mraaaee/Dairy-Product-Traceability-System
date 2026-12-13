package org.example.demo.model.bo;

import java.lang.Boolean;
import java.lang.String;
import java.math.BigInteger;
import org.fisco.bcos.sdk.v3.codec.datatypes.Address;
import org.fisco.bcos.sdk.v3.codec.datatypes.Bool;
import org.fisco.bcos.sdk.v3.codec.datatypes.DynamicStruct;
import org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String;
import org.fisco.bcos.sdk.v3.codec.datatypes.generated.Int256;

public class TransportData extends DynamicStruct {
  public BigInteger temperature;

  public String vehicleInfo;

  public Boolean tempWarning;

  public String operator;

  public TransportData(Int256 temperature, Utf8String vehicleInfo, Bool tempWarning,
      Address operator) {
    super(temperature,vehicleInfo,tempWarning,operator);
    this.temperature = temperature.getValue();
    this.vehicleInfo = vehicleInfo.getValue();
    this.tempWarning = tempWarning.getValue();
    this.operator = operator.getValue();
  }

  public TransportData(BigInteger temperature, String vehicleInfo, Boolean tempWarning,
      String operator) {
    super(new org.fisco.bcos.sdk.v3.codec.datatypes.generated.Int256(temperature),new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(vehicleInfo),new org.fisco.bcos.sdk.v3.codec.datatypes.Bool(tempWarning),new org.fisco.bcos.sdk.v3.codec.datatypes.Address(operator));
    this.temperature = temperature;
    this.vehicleInfo = vehicleInfo;
    this.tempWarning = tempWarning;
    this.operator = operator;
  }
}
