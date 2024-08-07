package id.co.pandz.rest_jposs.participant;

import id.co.pandz.rest_jposs.constant.GeneralConstant;
import id.co.pandz.rest_jposs.qBean.QMessageConfigurator;
import id.co.pandz.rest_jposs.util.ISOLogger;
import id.co.pandz.rest_jposs.util.MessageUtil;
import org.jpos.core.Configurable;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;
import org.jpos.transaction.TransactionParticipant;
import org.jpos.util.NameRegistrar;

import java.io.Serializable;
import java.util.Map;

public class ISOMsgBuilder implements TransactionParticipant, Configurable {
    private QMessageConfigurator messageConfigurator;
    private String code;
    private String type;

    @Override
    public int prepare(long id, Serializable context) {
        Context ctx = (Context) context;
        try {
            ISOLogger.logInfo(ctx, "CONSTRUCT ISOMSG START");
            String keyValue = (String) MessageUtil.getContextValue(this.code, ctx);
            ISOMsg isoMsg = messageConfigurator.processISORequest(this.type, keyValue, ctx);
            Map<String, Object> renderContext = messageConfigurator.getRenderContext(ctx);
            for (int i = 0; i <= isoMsg.getMaxField(); i++) {
                if (!isoMsg.hasField(i))
                    continue;
                Object value = isoMsg.getValue(i);
                // update sub ISOMsg to flat String
                if (value instanceof ISOMsg) {
                    ISOMsg subMsg = (ISOMsg) value;
                    int maxFieldSubMsg = subMsg.getMaxField();
                    StringBuilder sb = new StringBuilder();
                    for (int j = 1; j <= maxFieldSubMsg; j++) {
                        sb.append(subMsg.getString(j));
                    }
                    String valueStr = sb.toString();
                    isoMsg.set(i, valueStr);
                    renderContext.put("isoreq.bit"+i, valueStr);
                }
                else {
                    renderContext.put("isoreq.bit"+i, value);
                }
            }
            ctx.put(GeneralConstant.ISO_REQUEST, isoMsg);
            return PREPARED;

        } catch (Exception e) {
            ISOLogger.logError(ctx, "ERROR CONSTRUCT ISOMSG", e);
            MessageUtil.setFailedResponse(ctx, e.getMessage(), null);

        } finally {
            ISOLogger.logInfo(ctx, "CONSTRUCT ISOMSG DONE");
        }
        return ABORTED;
    }

    @Override
    public void setConfiguration(Configuration cfg) throws ConfigurationException {
        try {
            this.code = cfg.get("code");
            this.type = cfg.get("type");
            this.messageConfigurator = QMessageConfigurator.getMessageConfigurator(cfg.get("messageConfigurator"));
        } catch (NameRegistrar.NotFoundException e) {
            throw new ConfigurationException(e);
        }
    }
}
