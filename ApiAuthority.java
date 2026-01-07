package tw.gov.moda.mydata.uma.aspect;

import java.util.List;
import lombok.Data;

/**
 * api 權限
 */
@Data
public class ApiAuthority {
  private String operationId;
  private List<String> authorityCodes;
}
