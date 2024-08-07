package id.co.pandz.rest_jposs.qBean;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.main.JsonSchema;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import id.co.pandz.rest_jposs.template.MessageTemplateLoader;
import id.co.pandz.rest_jposs.util.ISOLogger;
import id.co.pandz.rest_jposs.util.MessageUtil;
import org.apache.commons.lang3.StringUtils;
import org.jdom2.Element;
import org.jpos.iso.ISOMsg;
import org.jpos.q2.QBeanSupport;
import org.jpos.transaction.Context;
import org.jpos.util.LogEvent;
import org.jpos.util.Logger;
import org.jpos.util.NameRegistrar;

import java.io.File;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.jpos.qrest.Constants.RENDER_CONTEXT;

public class QMessageConfigurator extends QBeanSupport implements QMessageConfiguratorMBean {
    public static final String PREFIX = "msgcfg.";
    public static final String ISO_REQUEST = "iso-request";
    public static final String RESPONSE_JSON = "response-json";
    private freemarker.template.Configuration fcfg;
    private MessageTemplateLoader messageTemplateLoader;
    private Map<String, JsonSchema> requestSchemaMap = new HashMap<String, JsonSchema>();

    public JsonSchema getRequestSchema(String type, String code) {
        return requestSchemaMap.get(type+code);
    }

    public ISOMsg processISORequest(String type, String code, Context ctx) throws Exception {
        String renderedMsgStr = process(StringUtils.defaultString(type)+code+ISO_REQUEST, ctx);
        return MessageUtil.xml2ISOMsg(renderedMsgStr.getBytes());
    }

    public String processJSONResponse(String type, String code, Context ctx) throws Exception {
        return process(StringUtils.defaultString(type)+code+RESPONSE_JSON, ctx);
    }

    protected String process(String name, Context ctx) throws Exception {
        ISOLogger.logInfo(ctx, "FIND TEMPLATE: " + name);
        Template template = fcfg.getTemplate(name);
        StringWriter sw = new StringWriter();
        try {
            template.process(getRenderContext(ctx), sw);
            return sw.toString();
        } catch (TemplateException e) {
            throw e;
        }
    }

    public Map<String,Object> getRenderContext (Context ctx) {
        Map<String,Object> rctx = ctx.get(RENDER_CONTEXT);
        if (rctx == null) {
            rctx = new HashMap<>();
            ctx.put (RENDER_CONTEXT, rctx);
        }
        return rctx;
    }

    @Override
    public void setName(String name) {
        NameRegistrar.register(PREFIX+name, this);
    }

    public static QMessageConfigurator getMessageConfigurator(String name) throws NameRegistrar.NotFoundException {
        return NameRegistrar.get(PREFIX+name);
    }

    @Override
    protected void startService() throws Exception {
        super.startService();
        this.messageTemplateLoader = new MessageTemplateLoader();
        this.fcfg = new Configuration(Configuration.VERSION_2_3_31);
        this.fcfg.setNumberFormat("computer");
        LogEvent logEvent = log.createInfo();

        logEvent.addMessage("[INFO] ", "Start Message Configuration");

        List<Element> librariesElmList = getPersist().getChildren("libraries");
        for (Element librariesElm : librariesElmList) {
            String librariesName = librariesElm.getAttributeValue("name");
            List<Element> libElmList = librariesElm.getChildren("library");
            for (Element msgElm : libElmList) {
                String nameVal = msgElm.getAttributeValue("name");
                String templateVal = msgElm.getAttributeValue("template");

                logEvent.addMessage("[INFO] ", "Name value: " + nameVal);
                logEvent.addMessage("[INFO] ", "Template value: " + templateVal);

                logEvent.addMessage(librariesName, "PROCESSING LIBRARY ["+nameVal+"] TEMPLATE ["+templateVal+"]");

                File libraryFile = new File(templateVal);
                if (!libraryFile.exists())
                    throw new Exception("LIBRARY FILE NOT FOUND ["+templateVal+"]");
                this.messageTemplateLoader.putTemplate(nameVal, libraryFile);
            }
        }

        List<Element> messagesElmList = getPersist().getChildren("messages");
        for (Element messagesElm : messagesElmList) {
            String messagesName = messagesElm.getAttributeValue("name");
            List<Element> msgElmList = messagesElm.getChildren("message");

            for (Element msgElm : msgElmList) {
                String typeVal = msgElm.getAttributeValue("type", "");
                String codeVal = msgElm.getAttributeValue("code");
                String requestSchemaVal = msgElm.getAttributeValue("request-schema");
                String isoRequestVal = msgElm.getAttributeValue("iso-request");
                String responseJsonVal = msgElm.getAttributeValue("response-json");

                logEvent.addMessage(messagesName, "PROCESSING TEMPLATE ["+typeVal+"."+codeVal+"] "
                        + "REQUEST-SCHEMA ["+requestSchemaVal+"] "
                        + "ISO-REQUEST ["+isoRequestVal+"] "
                        + "RESPONSE-JSON ["+responseJsonVal+"]");

                if(StringUtils.isAnyBlank(codeVal, isoRequestVal, responseJsonVal)) {
                    throw new Exception("INVALID CONFIGURATION FOR "+messagesName +" ATTRIBUTE [code, iso-request, response-json] IS MANDATORY");
                }

                if (StringUtils.isNotBlank(requestSchemaVal)) {
                    File requestSchemaFile = new File(requestSchemaVal);
                    if (requestSchemaFile.exists()) {
                        JsonNode nodeSchema = JsonLoader.fromFile(requestSchemaFile);
                        JsonSchema jsonSchema = JsonSchemaFactory.byDefault().getJsonSchema(nodeSchema);
                        requestSchemaMap.put(typeVal+codeVal, jsonSchema);
                    }
                }

                File isoRequestFile = new File(isoRequestVal);
                if (!isoRequestFile.exists())
                    throw new Exception("FILE NOT FOUND ["+isoRequestVal+"]");

                File responseJsonFile = new File(responseJsonVal);
                if (!responseJsonFile.exists())
                    throw new Exception("FILE NOT FOUND ["+responseJsonVal+"]");

                this.messageTemplateLoader.putTemplate(typeVal+codeVal+ISO_REQUEST, isoRequestFile);
                this.messageTemplateLoader.putTemplate(typeVal+codeVal+RESPONSE_JSON, responseJsonFile);
            }
        }
        fcfg.setTemplateLoader(this.messageTemplateLoader);

        String name = getPersist().getAttributeValue("name");
        if(StringUtils.isNotBlank(name))
            setName(name);

        Logger.log(logEvent);
    }

    @Override
    protected void stopService() throws Exception {
        super.stopService();
        String name = getPersist().getAttributeValue("name");
        NameRegistrar.unregister(PREFIX+name);
    }
}
