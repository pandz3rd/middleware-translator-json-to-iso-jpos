package id.co.pandz.rest_jposs.participant;

import id.co.pandz.rest_jposs.constant.GeneralConstant;
import id.co.pandz.rest_jposs.dto.ResponseCodeDetail;
import id.co.pandz.rest_jposs.qBean.QRcMapper;
import id.co.pandz.rest_jposs.util.ISOLogger;
import id.co.pandz.rest_jposs.util.MessageUtil;
import org.jpos.core.Configurable;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.MUX;
import org.jpos.q2.iso.QMUX;
import org.jpos.transaction.Context;
import org.jpos.transaction.TransactionParticipant;
import org.jpos.util.Log;
import org.jpos.util.NameRegistrar;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import static org.jpos.qrest.Constants.RENDER_CONTEXT;

public class SendIsoRequest extends Log implements TransactionParticipant, Configurable {
    private MUX mux;
    private Long timeout;
    private String rcMapper;

    @Override
    public int prepare(long id, Serializable context) {
        Context ctx = (Context) context;
        QRcMapper qrcMapper = QRcMapper.getRcMapper(rcMapper);
        Map<String, String> rcMap = new HashMap<String, String>();
        Map<String,Object> renderContext = ctx.get(RENDER_CONTEXT);

        try {
            ISOLogger.logInfo(ctx, "SEND ISO REQUEST START");
            ISOMsg reqMsg = ctx.get(GeneralConstant.ISO_REQUEST);
            ISOLogger.logInfo(ctx, "SEND ISO REQUEST SENT");
            ISOMsg respMsg = mux.request(reqMsg, timeout);
            ISOLogger.logInfo(ctx, "SEND ISO RESPONSE RECEIVED");

            if (respMsg != null) {
                ctx.put(GeneralConstant.ISO_RESPONSE, respMsg);

                Map<String, String> isorespMap = getIsoRespContext(renderContext);
                int maxField = respMsg.getMaxField();
                for (int i = 1; i <= maxField; i++) {
                    if(!respMsg.hasField(i))
                        continue;
                    String bitValue = respMsg.getString(i);
                    isorespMap.put("bit" + i, bitValue);
                }

                ResponseCodeDetail detailRC = qrcMapper.getDetailRC(respMsg.getString(39), ctx);
                rcMap.put("status", detailRC.getStatus().name().toLowerCase());
                rcMap.put("description", MessageUtil.getIsoValue(detailRC.getDescription(), ctx));

                renderContext.put("rc", rcMap);
                renderContext.put("isoresp", isorespMap);
            } else {
                rcMap.put("status", "pending");
                rcMap.put("description", "Timeout");
            }

        } catch (Exception e) {
            rcMap.put("status", "failed");
            rcMap.put("description", "Internal Error");
            ISOLogger.logError(ctx, "SEND ISO REQUEST ERROR", e);

        } finally {
            ISOLogger.logInfo(ctx, "SEND ISO REQUEST DONE");
        }

        renderContext.put("rc", rcMap);
        return PREPARED;
    }

    @Override
    public void setConfiguration(Configuration cfg) throws ConfigurationException {
        try {
            String muxName = cfg.get("muxName", "esb");
            Long timeout = cfg.getLong("timeout", 60000);
            this.rcMapper = cfg.get("rcMapper", "rcmapper");
            this.mux = QMUX.getMUX(muxName);
            this.timeout = timeout;
        } catch (NameRegistrar.NotFoundException e) {
            throw new ConfigurationException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> getIsoRespContext(Map<String, Object> renderContext) {
        return (Map<String, String>) renderContext.getOrDefault("isoresp", new HashMap<String, String>());
    }
}
