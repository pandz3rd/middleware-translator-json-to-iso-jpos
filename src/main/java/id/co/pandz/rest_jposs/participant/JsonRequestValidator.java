package id.co.pandz.rest_jposs.participant;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.main.JsonSchema;
import id.co.pandz.rest_jposs.constant.GeneralConstant;
import id.co.pandz.rest_jposs.qBean.QMessageConfigurator;
import id.co.pandz.rest_jposs.util.ISOLogger;
import id.co.pandz.rest_jposs.util.JsonUtil;
import id.co.pandz.rest_jposs.util.MessageUtil;
import org.jpos.core.Configurable;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.qrest.ResultCode;
import org.jpos.transaction.Context;
import org.jpos.transaction.TransactionParticipant;
import org.jpos.util.Caller;
import org.jpos.util.NameRegistrar;

import java.io.Serializable;
import java.util.Map;

import static org.jpos.qrest.Constants.*;

public class JsonRequestValidator implements TransactionParticipant, Configurable {
    private QMessageConfigurator messageConfigurator;
    private String code;
    private String type;

    @Override
    public int prepare(long id, Serializable context) {
        Context ctx = (Context) context;
        try {
            String jsonRequest = ctx.getString(JSON_REQUEST.name());
            JsonNode node = JsonLoader.fromString(jsonRequest);
            String keyValue = (String) MessageUtil.getContextValue(this.code, ctx);
            ISOLogger.logInfo(ctx, "GET SCHEMA TYPE: " + this.type);
            ISOLogger.logInfo(ctx, "GET SCHEMA VALUE: " + keyValue);
            JsonSchema schema = messageConfigurator.getRequestSchema(this.type, keyValue);
            if(schema != null) {
//                ProcessingReport report = schema.validate(node);
//                if (!report.isSuccess()) {
//                    ctx.getResult().fail(ResultCode.BAD_REQUEST, Caller.info(), report.toString());
//                    ISOLogger.logError(ctx, report.toString());
//                    return ABORTED;
//                }
            }
            storeJsonRequestToRenderContext(node, ctx);
            ctx.put(GeneralConstant.JSON_NODE, node);
            return PREPARED;

        } catch (Exception e) {
            ISOLogger.logError(ctx, Caller.info(), e);
            ctx.getResult().fail(ResultCode.BAD_REQUEST, Caller.info(), e.toString());
        }

        return ABORTED;
    }

    private void storeJsonRequestToRenderContext(JsonNode node, Context ctx) {
        Map<String, Object> renderContext = messageConfigurator.getRenderContext(ctx);
        Map<String, Object> jsonReqContext = JsonUtil.convertValueToMap(node);

        renderContext.put("jsonreq", jsonReqContext);

        renderContext.put("endpoint", ctx.get(GeneralConstant.ENDPOINT));
        renderContext.put("pathparam", ctx.get(PATHPARAMS));
        renderContext.put("queryparam", ctx.get(QUERYPARAMS));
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
