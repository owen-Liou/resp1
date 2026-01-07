package tw.gov.moda.mydata.uma.aspect;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * PermissionTag 註解用於標記 API 方法的唯一標識符。
 */
@Target(ElementType.METHOD)  // 表示這個註解只能用於方法上
@Retention(RetentionPolicy.RUNTIME)  // 表示這個註解會在運行時保留，可通過反射訪問
public @interface PermissionTag {
  String id();  // 設定一個必需的屬性，用來存儲標識符
}