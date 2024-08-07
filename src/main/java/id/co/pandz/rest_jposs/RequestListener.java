package id.co.pandz.rest_jposs;

import org.jpos.core.Configurable;
import org.jpos.core.Configuration;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISORequestListener;
import org.jpos.iso.ISOSource;
import org.jpos.space.Space;
import org.jpos.space.SpaceFactory;
import org.jpos.transaction.Context;
import org.jpos.transaction.ContextConstants;

public class RequestListener implements ISORequestListener, Configurable {
    private String queueName;
    private Space<String, Context> sp;
    private Long timeout;

    @Override
    public boolean process(ISOSource isoSrc, ISOMsg isoMsg) {
        Context ctx = new Context();
        ctx.put(ContextConstants.REQUEST.toString(), isoMsg);
        ctx.put(ContextConstants.SOURCE.toString(), isoSrc);
        sp.out(queueName, ctx, timeout);
        return false;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void setConfiguration(Configuration cfg)
    {
        queueName = cfg.get("queue");
        timeout = cfg.getLong("timeout");
        sp =  SpaceFactory.getSpace(cfg.get("space"));
    }
}
