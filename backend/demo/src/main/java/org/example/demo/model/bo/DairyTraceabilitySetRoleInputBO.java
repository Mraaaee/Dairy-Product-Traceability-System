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
public class DairyTraceabilitySetRoleInputBO {
  public String _user;

  public String _role;

  public Boolean _status;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(_user);
    args.add(_role);
    args.add(_status);
    return args;
  }
}
