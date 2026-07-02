package com.tencent.wxcloudrun.util;

import javax.servlet.http.HttpServletRequest;

public final class OpenIdResolver {

  private static final String LOCAL_DEV_OPENID = "local-dev-openid";

  private OpenIdResolver() {
  }

  public static String resolve(HttpServletRequest request) {
    if (request == null) {
      return LOCAL_DEV_OPENID;
    }
    String openId = firstNonBlank(
        request.getHeader("x-wx-openid"),
        request.getHeader("X-WX-OPENID"),
        request.getHeader("x-wx-from-openid"),
        request.getHeader("X-WX-FROM-OPENID")
    );
    return openId == null ? LOCAL_DEV_OPENID : openId;
  }

  private static String firstNonBlank(String... values) {
    for (String value : values) {
      if (value != null && value.trim().length() > 0) {
        return value.trim();
      }
    }
    return null;
  }
}

