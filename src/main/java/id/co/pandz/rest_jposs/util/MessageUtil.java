package id.co.pandz.rest_jposs.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.IntNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.NumericNode;
import id.co.pandz.rest_jposs.constant.GeneralConstant;
import id.co.pandz.rest_jposs.dto.ResponseCodeDetail;
import id.co.pandz.rest_jposs.dto.ResponseDto;
import io.netty.handler.codec.http.HttpResponseStatus;
import org.apache.commons.lang3.StringUtils;
import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOPackager;
import org.jpos.iso.ISOUtil;
import org.jpos.iso.packager.XMLPackager;
import org.jpos.qrest.Constants;
import org.jpos.qrest.Response;
import org.jpos.transaction.Context;

import java.net.URI;
import java.util.Map;

public class MessageUtil {
    private static ISOPackager xmlPackager;

    static {
        try {
            xmlPackager = new XMLPackager();
        } catch (ISOException e) {
            e.printStackTrace();
        }
    }
    private static Response buildFailedResponse(String message, String rc) {
        return new Response(HttpResponseStatus.OK,
                new ResponseDto<>("failed", message, rc));
    }

    private static Response buildPendingResponse(String message) {
        return new Response(HttpResponseStatus.OK,
                new ResponseDto<>("pending", message));
    }

    private static <T> Response buildSuccessResponse(String message, T data) {
        return new Response(HttpResponseStatus.OK, new ResponseDto<T>("success", message, "00", data));
    }

    public static void setFailedResponse(Context ctx, String message, String rc) {
        ctx.put(org.jpos.qrest.Constants.RESPONSE, MessageUtil.buildFailedResponse(message, rc));
    }

    public static void setPendingResponse(Context ctx, String message) {
        ctx.put(org.jpos.qrest.Constants.RESPONSE, MessageUtil.buildPendingResponse(message));
    }

    public static <T> void setSuccessResponse(Context ctx, String message, T data) {
        ctx.put(org.jpos.qrest.Constants.RESPONSE, MessageUtil.buildSuccessResponse(message, data));
    }

    public static <T> Response buildResponse(ResponseCodeDetail rcDetail) {
        ResponseDto<T> response = new ResponseDto<T>();
        response.setStatus(rcDetail.getStatus().name().toLowerCase());
        response.setMessage(rcDetail.getDescription());
        response.setResponseCode(rcDetail.getTargetRc());
        return new Response(HttpResponseStatus.OK, new ResponseDto<T>());
    }

    public static String toTrxAmount(Long amt, int zeroPadLen) {
        Long amtWithDecimal = amt * 100;
        return ISOUtil.zeropad(amtWithDecimal, zeroPadLen);
    }

    /**
     *
     * @param trxAmount
     * @return
     */
    public static Long fromTrxAmount(String trxAmount) {
        String amtWithoutDecimal = StringUtils.substring(trxAmount, 0, trxAmount.length()-2);
        return Long.valueOf(amtWithoutDecimal);
    }

    public static Object getContextValue(String value, Context context) throws Exception
    {
        Object formatedValue = StringUtils.defaultString(value);
        try {
            if (StringUtils.startsWith(value, "JSON_REQ{")) {
                formatedValue = getJsonValue(value, context);

            }
            else if (StringUtils.startsWith(value, "RC_MAP{")) {
                String params = StringUtils.substringBetween(value, "RC_MAP{", "}");
                ResponseCodeDetail detailRc = context.get(GeneralConstant.DETAIL_RC);
                if (detailRc != null) {
                    if ("status".equals(params)) {
                        formatedValue = detailRc.getStatus().toString().toLowerCase();
                    } else if ("description".equals(params)) {
                        formatedValue = getContextValue(detailRc.getDescription(), context);
                    }
                }else {
                    formatedValue = "";
                }

            } else if (StringUtils.startsWith(value, "PATH_PARAM{")) {
                Map<String, String> pathParams = context.get(Constants.PATHPARAMS);
                String paramName = StringUtils.substringBetween(value, "PATH_PARAM{", "}");
                formatedValue = pathParams.get(paramName);

            }
            else if(StringUtils.startsWith(value, "URL_SEGMENT{")) {
                String endpoint = context.get(GeneralConstant.ENDPOINT);
                String paramName = StringUtils.substringBetween(value, "URL_SEGMENT{", "}");
                URI uri = new URI(endpoint);
                String[] segments = uri.getPath().split("/");
                if ("first".equals(paramName)) {
                    formatedValue = segments[0];
                } else if ("last".equals(paramName)) {
                    formatedValue = segments[segments.length-1];
                } else {
                    if (StringUtils.isNumeric(paramName)) {
                        Integer urlSegment = Integer.valueOf(paramName);
                        formatedValue = segments[urlSegment];
                    }
                    else {
                        formatedValue = null;
                    }
                }

            }

        } finally {
            ISOLogger.logDebug(context, "GET BIT VALUE FOR [" + value + "]\tRESULT [" + formatedValue + "]");
        }
        return formatedValue;
    }

    public static String getIsoValue(String value, Context context) {
        ISOMsg isoResp = context.get(GeneralConstant.ISO_RESPONSE);
        if(isoResp != null) {
            String fieldNo = StringUtils.substringBetween(value, "ISO_RESP{", "}");
            if(StringUtils.isNotBlank(fieldNo))
                return isoResp.getString(fieldNo);
        }
        return value;
    }

    private static Object getJsonValue(String value, Context context) {
        JsonNode jsonNode = context.get(GeneralConstant.JSON_NODE);
        String fieldName = StringUtils.substringBetween(value, "JSON_REQ{", "}").trim();
        JsonNode jsonValue = (fieldName.startsWith("/")) ? jsonNode.at(fieldName) : jsonNode.findValue(fieldName);

        if(jsonValue != null && !(jsonValue instanceof NullNode)) {
            if(jsonValue instanceof NumericNode)
                return jsonValue.asLong();
            else if(jsonValue instanceof IntNode)
                return jsonValue.asInt();
            else
                return jsonValue.asText();
        }
        return "";
    }

    public static ISOMsg xml2ISOMsg(byte[] contentBytes) throws ISOException {
        ISOMsg templateReqMsg = new ISOMsg();
        templateReqMsg.setPackager(xmlPackager);
        templateReqMsg.unpack(contentBytes);
        return templateReqMsg;
    }
}
