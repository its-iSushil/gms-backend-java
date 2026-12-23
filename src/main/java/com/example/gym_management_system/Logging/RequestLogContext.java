package com.example.gym_management_system.Logging;

import org.slf4j.MDC;

public final class RequestLogContext {

    public static final String RID = "rid";
    public static final String HTTP = "http";

    private RequestLogContext() {
    }

    public static void put(String rid, String http) {
        if (rid != null) {
            MDC.put(RID, rid);
        }
        if (http != null) {
            MDC.put(HTTP, http);
        }
    }

    public static String getRid() {
        return MDC.get(RID);
    }

    public static String getHttp() {
        return MDC.get(HTTP);
    }
    
    public static void clear() {
        MDC.remove(RID);
        MDC.remove(HTTP);
    }
}
