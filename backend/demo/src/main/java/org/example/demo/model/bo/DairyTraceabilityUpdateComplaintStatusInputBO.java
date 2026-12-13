package org.example.demo.model.bo;

import java.lang.Object;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DairyTraceabilityUpdateComplaintStatusInputBO {
  public BigInteger _traceId;

  public BigInteger _complaintId;

  public BigInteger _status;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(_traceId);
    args.add(_complaintId);
    args.add(_status);
    return args;
  }
}
