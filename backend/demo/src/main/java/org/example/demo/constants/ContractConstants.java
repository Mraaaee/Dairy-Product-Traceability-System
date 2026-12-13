package org.example.demo.constants;

import java.lang.Exception;
import java.lang.RuntimeException;
import java.lang.String;

public class ContractConstants {
  public static String DairyTraceabilityAbi;

  public static String DairyTraceabilityBinary;

  public static String DairyTraceabilityGmBinary;

  static {
    try {
      DairyTraceabilityAbi = org.apache.commons.io.IOUtils.toString(Thread.currentThread().getContextClassLoader().getResource("abi/DairyTraceability.abi"));
      DairyTraceabilityBinary = org.apache.commons.io.IOUtils.toString(Thread.currentThread().getContextClassLoader().getResource("bin/ecc/DairyTraceability.bin"));
      DairyTraceabilityGmBinary = org.apache.commons.io.IOUtils.toString(Thread.currentThread().getContextClassLoader().getResource("bin/sm/DairyTraceability.bin"));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
