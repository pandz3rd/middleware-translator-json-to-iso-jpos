package id.co.pandz.rest_jposs;

import id.co.pandz.rest_jposs.constant.GeneralConstant;
import io.netty.handler.codec.http.FullHttpRequest;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.transaction.Context;

public class RestServer extends org.jpos.qrest.RestServer {
    private String logLevel;

    @Override
    public void queue(FullHttpRequest request, Context ctx) {
        ctx.put(GeneralConstant.LOG_LEVEL, logLevel.toUpperCase());
        super.queue(request, ctx);
    }

    @Override
    public void setConfiguration(Configuration cfg) throws ConfigurationException {
        super.setConfiguration(cfg);
        try {
            logLevel = cfg.get("logLevel", "info");
        } catch (Exception e) {
            getLog().error(e);
        }
    }
}
