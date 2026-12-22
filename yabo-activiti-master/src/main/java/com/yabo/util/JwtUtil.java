 package com.yabo.util;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
 import javax.crypto.SecretKey;
 import javax.crypto.spec.SecretKeySpec;
import java.util.HashMap;
import java.util.Map;

 import org.apache.commons.lang3.StringUtils;

 import com.yabo.exception.TokenInvalidateException;

 import io.jsonwebtoken.Claims;
 import io.jsonwebtoken.Jwts;
 import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
 import org.springframework.stereotype.Component;

 @Component
 public class JwtUtil {
 	@Value("${jwt.secret}")
 	private String tempJWTSecret;
	@Value("${auth.local-demo.enabled:false}")
	private boolean localDemoAuthEnabled;
	@Resource
	private Environment environment;

 	private static String JWT_SECRET;
	private static volatile boolean LOCAL_DEMO_AUTH_ENABLED;
	private static final String LOCAL_DEMO_TOKEN = "local-demo-token";

 	@PostConstruct
 	public void setJwtSecret(){
 		JWT_SECRET = this.tempJWTSecret;
		LOCAL_DEMO_AUTH_ENABLED = this.localDemoAuthEnabled && hasLocalProfile();
 	}

	private boolean hasLocalProfile() {
		for (String profile : environment.getActiveProfiles()) {
			if ("local".equals(profile)) {
				return true;
			}
		}
		return false;
	}

 	public static Claims verifyJwt(String token) {
 		if(StringUtils.isEmpty(token)) return null;
		String normalizedToken = normalizeToken(token);
		if (isLocalDemoToken(normalizedToken)) {
			Map<String, Object> userData = new HashMap<String, Object>();
			userData.put("user_id", "local-demo");
			userData.put("name", "本地演示用户");
			Claims claims = Jwts.claims();
			claims.put("data", userData);
			return claims;
		}
 		SecretKey key = generalKey();
		token = normalizedToken;

 		try {
 			return Jwts.parser().setSigningKey(key).parseClaimsJws(token).getBody();
 		} catch (Exception e) {
 			throw new TokenInvalidateException("token无效！");
 		}
 	}

	public static boolean isLocalDemoToken(String token) {
		return LOCAL_DEMO_AUTH_ENABLED && LOCAL_DEMO_TOKEN.equals(normalizeToken(token));
	}

	private static String normalizeToken(String token) {
		if (token == null) {
			return null;
		}
		String normalizedToken = token.trim();
		if (normalizedToken.regionMatches(true, 0, "bearer", 0, 6)) {
			return normalizedToken.substring(6).trim();
		}
		return normalizedToken;
	}

 	public static SecretKey generalKey() {
         SecretKey key = new SecretKeySpec(JWT_SECRET.getBytes(), "HmacSHA256");
         return key;
     }
 }

