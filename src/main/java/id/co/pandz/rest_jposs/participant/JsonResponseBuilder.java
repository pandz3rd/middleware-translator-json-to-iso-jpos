package id.co.pandz.rest_jposs.participant;

import id.co.pandz.rest_jposs.constant.GeneralConstant;
import id.co.pandz.rest_jposs.dto.ResponseCodeDetail;
import id.co.pandz.rest_jposs.qBean.QMessageConfigurator;
import id.co.pandz.rest_jposs.qBean.QRcMapper;
import id.co.pandz.rest_jposs.util.ISOLogger;
import id.co.pandz.rest_jposs.util.MessageUtil;
import io.netty.handler.codec.http.HttpResponseStatus;
import org.jpos.core.Configurable;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.iso.ISOMsg;
import org.jpos.qrest.Constants;
import org.jpos.qrest.Response;
import org.jpos.transaction.Context;
import org.jpos.transaction.TransactionParticipant;
import org.jpos.util.Log;
import org.jpos.util.NameRegistrar;

import java.io.Serializable;

public class JsonResponseBuilder extends Log implements TransactionParticipant, Configurable {
    private QMessageConfigurator messageConfigurator;
    private String code;
    private String type;
    private String rcMapper;

    @Override
    public int prepare(long id, Serializable context) {
        Context ctx = (Context) context;
        try {
            ISOLogger.logInfo(ctx, "JSON RESPONSE BUILDER START");
            String keyValue = (String) MessageUtil.getContextValue(this.code, ctx);
            String jsonRespString = messageConfigurator.processJSONResponse(type, keyValue, ctx);
            ISOLogger.logDebug(ctx, jsonRespString);
            ctx.put(Constants.RESPONSE, new Response(HttpResponseStatus.OK, jsonRespString));

        } catch (Exception e) {
            ISOLogger.logError(ctx, "JSON RESPONSE BUILDER ERROR", e);
            ISOMsg isoRespMsg = ctx.get(GeneralConstant.ISO_RESPONSE);
            if (isoRespMsg != null) {
                // Already got response from esb but there is exception when build json response
                QRcMapper qrcMapper = QRcMapper.getRcMapper(rcMapper);
                ResponseCodeDetail detailRC = qrcMapper.getDetailRC(isoRespMsg.getString(39), ctx);
                ctx.put(org.jpos.qrest.Constants.RESPONSE, MessageUtil.buildResponse(detailRC));
            }

        } finally {
            ISOLogger.logInfo(ctx, "JSON RESPONSE BUILDER DONE");
        }
        return PREPARED;
    }

    @Override
    public void setConfiguration(Configuration cfg) throws ConfigurationException {
        try {
            this.code = cfg.get("code");
            this.type = cfg.get("type");
            this.messageConfigurator = QMessageConfigurator.getMessageConfigurator(cfg.get("messageConfigurator"));
            this.rcMapper = cfg.get("rcMapper", "rcmapper");
        } catch (NameRegistrar.NotFoundException e) {
            throw new ConfigurationException(e);
        }
    }
}
