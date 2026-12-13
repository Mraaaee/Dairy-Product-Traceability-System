package org.example.demo.config;

import java.lang.String;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(
    prefix = "contract"
)
public class ContractConfig {
  private String dairyTraceabilityAddress;

  public String getDairyTraceabilityAddress() {
    return dairyTraceabilityAddress;
  }

  public void setDairyTraceabilityAddress(String dairyTraceabilityAddress) {
    this.dairyTraceabilityAddress = dairyTraceabilityAddress;
  }
}
