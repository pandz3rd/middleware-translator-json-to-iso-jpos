package id.co.pandz.rest_jposs;

import id.co.pandz.rest_jposs.constant.GeneralConstant;
import id.co.pandz.rest_jposs.util.ISOLogger;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.util.CharsetUtil;
import org.jdom2.Element;
import org.jpos.core.ConfigurationException;
import org.jpos.core.XmlConfigurable;
import org.jpos.qrest.Route;
import org.jpos.transaction.Context;
import org.jpos.transaction.GroupSelector;

import java.io.Serializable;
import java.net.URI;
import java.util.*;

import static org.jpos.qrest.Constants.*;

public class Router implements GroupSelector, XmlConfigurable {
    private Map<String, List<Route<String>>> routes = new HashMap<>();

    @Override
    public int prepare(long id, Serializable context) {
        return PREPARED | NO_JOIN | READONLY;
    }

    @SuppressWarnings("rawtypes")
    @Override
    public String select(long id, Serializable context) {
        Context ctx = (Context) context;
        FullHttpRequest request = (FullHttpRequest) ctx.get(REQUEST);
        ISOLogger.logInfo(ctx, "Method: " + request.method().name());
        ISOLogger.logDebug(ctx, request.content().toString(CharsetUtil.UTF_8));
        List<Route<String>> routesByMethod = routes.get(request.method().name());
        QueryStringDecoder decoder = new QueryStringDecoder(request.uri());
        if (!decoder.parameters().isEmpty())
            ctx.put(QUERYPARAMS, decoder.parameters());

        if (routesByMethod != null) {
            Optional<Route<String>> route = routesByMethod.stream().filter(r -> r.matches(decoder.uri())).findFirst();
            String path = URI.create(decoder.uri()).getPath();
            ctx.put(GeneralConstant.ENDPOINT, path);
            if (route.isPresent()) {
                Map m = route.get().parameters(path);
                if (m != null)
                    ctx.put(PATHPARAMS, m);
                ISOLogger.logInfo(ctx, "Routes: " + path);
                ctx.getLogEvent().setTag(path.substring(1).replace('/', '_'));
                return route.get().apply(route.get(), path);
            }
        }
        return null;
    }

    @Override
    public void setConfiguration(Element e) throws ConfigurationException {
        try {
            for (Element r : e.getChildren("route")) {
                routes.computeIfAbsent(
                        r.getAttributeValue("method"),
                        k -> new ArrayList<>()).add(
                        new Route<>(
                                r.getAttributeValue("path"),
                                r.getAttributeValue("method"),
                                (t, s) -> r.getAttributeValue("name"))
                );
            }
        } catch (Throwable t) {
            throw new ConfigurationException(t);
        }
    }
}
