package org.example.demo.model.bo;

import java.lang.String;
import java.math.BigInteger;
import org.fisco.bcos.sdk.v3.codec.datatypes.Address;
import org.fisco.bcos.sdk.v3.codec.datatypes.DynamicStruct;
import org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String;
import org.fisco.bcos.sdk.v3.codec.datatypes.generated.Uint256;

public class RetailData extends DynamicStruct {
  public String shelfLocation;

  public String promotionInfo;

  public BigInteger listTime;

  public String operator;

  public RetailData(Utf8String shelfLocation, Utf8String promotionInfo, Uint256 listTime,
      Address operator) {
    super(shelfLocation,promotionInfo,listTime,operator);
    this.shelfLocation = shelfLocation.getValue();
    this.promotionInfo = promotionInfo.getValue();
    this.listTime = listTime.getValue();
    this.operator = operator.getValue();
  }

  public RetailData(String shelfLocation, String promotionInfo, BigInteger listTime,
      String operator) {
    super(new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(shelfLocation),new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(promotionInfo),new org.fisco.bcos.sdk.v3.codec.datatypes.generated.Uint256(listTime),new org.fisco.bcos.sdk.v3.codec.datatypes.Address(operator));
    this.shelfLocation = shelfLocation;
    this.promotionInfo = promotionInfo;
    this.listTime = listTime;
    this.operator = operator;
  }
}
