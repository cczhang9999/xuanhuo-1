package com.yabo.util;

import java.util.Arrays;
import org.springframework.core.env.Environment;

/** Local-only synthetic workflow support. */
public final class LocalDemoSupport {
    private LocalDemoSupport() { }

    public static boolean isEnabled() {
        Environment environment = ApplicationContextUtil.getObject(Environment.class);
        return environment.getProperty("auth.local-demo.enabled", Boolean.class, false)
                && Arrays.asList(environment.getActiveProfiles()).contains("local");
    }

    public static boolean isDemoProcess(String processKey) {
        Environment environment = ApplicationContextUtil.getObject(Environment.class);
        String configuredKey = environment.getProperty("auth.local-demo.process-key", "");
        return isEnabled() && !configuredKey.isEmpty() && configuredKey.equals(processKey);
    }

    public static boolean isDemoProcessDefinitionId(String processDefinitionId) {
        return isEnabled() && processDefinitionId != null
                && processDefinitionId.startsWith("appPermissionProcess:");
    }

    public static boolean isDemoUser(String userId) {
        return isEnabled() && "local-demo".equals(userId);
    }
}
