package org.example.demo.model.bo;

import java.lang.Object;
import java.lang.String;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DairyTraceabilityFileComplaintInputBO {
  public BigInteger _traceId;

  public String _content;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(_traceId);
    args.add(_content);
    return args;
  }
}
