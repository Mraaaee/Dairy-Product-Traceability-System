package org.example.demo.model.bo;

import java.lang.Boolean;
import java.lang.Object;
import java.lang.String;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DairyTraceabilityRegisterMilkSourceInputBO {
  public String _cowId;

  public String _testData;

  public Boolean _qualityPass;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(_cowId);
    args.add(_testData);
    args.add(_qualityPass);
    return args;
  }
}
