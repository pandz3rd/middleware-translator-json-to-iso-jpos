package id.co.pandz.rest_jposs.util;

import id.co.pandz.rest_jposs.constant.GeneralConstant;
import id.co.pandz.rest_jposs.constant.LogLevel;
import io.micrometer.common.util.StringUtils;
import org.jpos.transaction.Context;
import org.jpos.util.LogEvent;

import java.time.LocalDateTime;

public class ISOLogger {
    public static void logDebug(Context ctx, String message) {
        log(ctx, message, null, LogLevel.DEBUG);
    }

    public static void logDebug(Context ctx, String message, String tag) {
        log(ctx, message, tag, LogLevel.DEBUG);
    }

    public static void logInfo(Context ctx, String message) {
        log(ctx, message, null, LogLevel.INFO);
    }

    public static void logInfo(Context ctx, String message, String tag) {
        log(ctx, message, tag, LogLevel.INFO);
    }

    public static void logWarn(Context ctx, String message) {
        log(ctx, message, null, LogLevel.WARN);
    }

    public static void logWarn(Context ctx, String message, String tag) {
        log(ctx, message, tag, LogLevel.WARN);
    }

    public static void logError(Context ctx, String message) {
        logError(ctx, message, null);
    }

    public static void logError(Context ctx, String message, Exception ex) {
        log(ctx, message, null, LogLevel.ERROR);
        if(ex != null)
            ctx.log(ex);
    }

    public static void logError(Context ctx, String message, String tag, Exception ex) {
        log(ctx, message, tag, LogLevel.ERROR);
        if(ex != null)
            ctx.log(ex);
    }

    private static void log(Context ctx, String message, String tag, LogLevel printLogLevel) {
        String configuredLogLevelStr =  (String) ctx.get(GeneralConstant.LOG_LEVEL, LogLevel.INFO.toString());
        LogLevel configuredLogLevel = LogLevel.valueOf(configuredLogLevelStr);
        if(configuredLogLevel.level <= printLogLevel.level) {
            LogEvent logEvent = ctx.getLogEvent();
            if(StringUtils.isNotBlank(tag))
                logEvent.addMessage(tag, LocalDateTime.now() + " ["+printLogLevel+"] "+message);
            else
                logEvent.addMessage(LocalDateTime.now() + " ["+printLogLevel+"] "+message);
        }
    }
}
