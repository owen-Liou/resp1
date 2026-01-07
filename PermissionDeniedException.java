package tw.gov.moda.mydata.uma.aspect;

/**
 * PermissionDeniedException 用於標記權限拒絕的異常。
 */
public class PermissionDeniedException extends RuntimeException {

  public PermissionDeniedException(String message) {
    super(message);
  }
}
