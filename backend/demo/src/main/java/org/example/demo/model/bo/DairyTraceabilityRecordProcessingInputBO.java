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
public class DairyTraceabilityRecordProcessingInputBO {
  public BigInteger _traceId;

  public String _additives;

  public String _batchNumber;

  public String _microbes;

  public String _nutrition;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(_traceId);
    args.add(_additives);
    args.add(_batchNumber);
    args.add(_microbes);
    args.add(_nutrition);
    return args;
  }
}
