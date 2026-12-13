package org.example.demo.config;

import java.lang.String;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(
    prefix = "system"
)
public class SystemConfig {
  private String groupId = "1";

  private String hexPrivateKey;

  public String getGroupId() {
    return groupId;
  }

  public void setGroupId(String groupId) {
    this.groupId = groupId;
  }

  public String getHexPrivateKey() {
    return hexPrivateKey;
  }

  public void setHexPrivateKey(String hexPrivateKey) {
    this.hexPrivateKey = hexPrivateKey;
  }
}
