package org.example.demo.model.bo;

import java.lang.String;
import java.math.BigInteger;
import org.fisco.bcos.sdk.v3.codec.datatypes.Address;
import org.fisco.bcos.sdk.v3.codec.datatypes.DynamicStruct;
import org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String;
import org.fisco.bcos.sdk.v3.codec.datatypes.generated.Int256;
import org.fisco.bcos.sdk.v3.codec.datatypes.generated.Uint256;

public class LogisticsData extends DynamicStruct {
  public BigInteger warehouseTemp;

  public BigInteger humidity;

  public String receiverInfo;

  public String geoLocation;

  public BigInteger updateTime;

  public String operator;

  public LogisticsData(Int256 warehouseTemp, Uint256 humidity, Utf8String receiverInfo,
      Utf8String geoLocation, Uint256 updateTime, Address operator) {
    super(warehouseTemp,humidity,receiverInfo,geoLocation,updateTime,operator);
    this.warehouseTemp = warehouseTemp.getValue();
    this.humidity = humidity.getValue();
    this.receiverInfo = receiverInfo.getValue();
    this.geoLocation = geoLocation.getValue();
    this.updateTime = updateTime.getValue();
    this.operator = operator.getValue();
  }

  public LogisticsData(BigInteger warehouseTemp, BigInteger humidity, String receiverInfo,
      String geoLocation, BigInteger updateTime, String operator) {
    super(new org.fisco.bcos.sdk.v3.codec.datatypes.generated.Int256(warehouseTemp),new org.fisco.bcos.sdk.v3.codec.datatypes.generated.Uint256(humidity),new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(receiverInfo),new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(geoLocation),new org.fisco.bcos.sdk.v3.codec.datatypes.generated.Uint256(updateTime),new org.fisco.bcos.sdk.v3.codec.datatypes.Address(operator));
    this.warehouseTemp = warehouseTemp;
    this.humidity = humidity;
    this.receiverInfo = receiverInfo;
    this.geoLocation = geoLocation;
    this.updateTime = updateTime;
    this.operator = operator;
  }
}
