package org.example.demo.model.bo;

import java.lang.String;
import java.math.BigInteger;
import org.fisco.bcos.sdk.v3.codec.datatypes.Address;
import org.fisco.bcos.sdk.v3.codec.datatypes.DynamicStruct;
import org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String;
import org.fisco.bcos.sdk.v3.codec.datatypes.generated.Uint256;

public class FactoryData extends DynamicStruct {
  public String additives;

  public String batchNumber;

  public String microbiometrics;

  public String nutrition;

  public BigInteger processTime;

  public String operator;

  public FactoryData(Utf8String additives, Utf8String batchNumber, Utf8String microbiometrics,
      Utf8String nutrition, Uint256 processTime, Address operator) {
    super(additives,batchNumber,microbiometrics,nutrition,processTime,operator);
    this.additives = additives.getValue();
    this.batchNumber = batchNumber.getValue();
    this.microbiometrics = microbiometrics.getValue();
    this.nutrition = nutrition.getValue();
    this.processTime = processTime.getValue();
    this.operator = operator.getValue();
  }

  public FactoryData(String additives, String batchNumber, String microbiometrics, String nutrition,
      BigInteger processTime, String operator) {
    super(new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(additives),new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(batchNumber),new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(microbiometrics),new org.fisco.bcos.sdk.v3.codec.datatypes.Utf8String(nutrition),new org.fisco.bcos.sdk.v3.codec.datatypes.generated.Uint256(processTime),new org.fisco.bcos.sdk.v3.codec.datatypes.Address(operator));
    this.additives = additives;
    this.batchNumber = batchNumber;
    this.microbiometrics = microbiometrics;
    this.nutrition = nutrition;
    this.processTime = processTime;
    this.operator = operator;
  }
}
