package tw.gov.moda.mydata.uma.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tw.gov.moda.mydata.uma.helper.AuthHelper;
import tw.gov.nat.mydata.auth.AccessToken;

@Aspect
@Component
@RequiredArgsConstructor
public class PermissionAspect {
  private static final Logger log = LoggerFactory.getLogger(PermissionAspect.class);

  private final AuthHelper authHelper;

  @Value("${app.permission.api-authorities.enable}")
  private boolean apiAuthorityEnabled;

  //api 權限清單
  private static final Map<String, List<String>> permissionMap = new HashMap<>();

  // 靜態初始化塊，用於讀取和解析 JSON 檔案
  static {
    Resource resourceFile = new ClassPathResource("api-authorities.json");

    try {
      ApiAuthority[] authorities = new ObjectMapper().readValue(resourceFile.getInputStream(), ApiAuthority[].class);
      for (ApiAuthority authority : authorities) {
        permissionMap.put(authority.getOperationId(), authority.getAuthorityCodes());
      }
    } catch (IOException e) {
      log.error("讀取api權限清單失敗", e);
      throw new RuntimeException("讀取api權限清單失敗", e);
    }
  }

  /**
   * 定義 Pointcut，匹配所有在 @RestController 類內且帶有 @PermissionTag 註解的方法。
   */
  @Pointcut("within(@org.springframework.web.bind.annotation.RestController *) && @annotation(tw.gov.moda.mydata.uma.aspect.PermissionTag)")
  public void restControllerMethodsWithPermissionTag() {}

  /**
   * 在匹配的方法執行前執行此通知，檢查方法的權限。
   * @param joinPoint 包含目標方法的相關信息
   */
  @Before("restControllerMethodsWithPermissionTag()")
  public void checkPermission(JoinPoint joinPoint) {
    final String tag = "checkPermission";
    if (!apiAuthorityEnabled) return;

    final Optional<AccessToken> accessToken = authHelper.getAccessToken();
    //有登入才判斷權限
    if (accessToken.isPresent()) {
      // 獲取目標方法
      MethodSignature signature = (MethodSignature) joinPoint.getSignature();
      Method method = signature.getMethod();

      // 獲取方法上的 @PermissionTag 註解
      PermissionTag permissionTag = method.getAnnotation(PermissionTag.class);
      String operationId = permissionTag.id(); // 獲取註解中的標識符
      log.debug("{} - operationId: {}", tag, operationId);

      // 檢查權限，如果不在權限列表中，拋出 PermissionDeniedException
      List<String> authorityCodeList = permissionMap.get(operationId);
      log.debug("{} - authorityCodeList: {}", tag, authorityCodeList);
      if (authorityCodeList == null) {
        log.error("找不到對應的權限清單: {}", operationId);
        throw new PermissionDeniedException("權限不合法");
      }else {
        // 檢查權限
        boolean hasPermission = accessToken.get().getPermissions().stream()
            .anyMatch(authorityCodeList::contains);
        if (!hasPermission) {
            log.error("權限不合法-未授予該權限: {}", authorityCodeList);
          throw new PermissionDeniedException("權限不合法-未授予該權限");
        }
      }
    }
  }
}
