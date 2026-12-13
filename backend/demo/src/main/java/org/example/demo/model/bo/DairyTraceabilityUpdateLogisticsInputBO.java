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
public class DairyTraceabilityUpdateLogisticsInputBO {
  public BigInteger _traceId;

  public BigInteger _warehouseTemp;

  public BigInteger _humidity;

  public String _receiver;

  public String _geo;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(_traceId);
    args.add(_warehouseTemp);
    args.add(_humidity);
    args.add(_receiver);
    args.add(_geo);
    return args;
  }
}
