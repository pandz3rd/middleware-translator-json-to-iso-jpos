package id.co.pandz.rest_jposs.qBean;

import id.co.pandz.rest_jposs.constant.Status;
import id.co.pandz.rest_jposs.dto.ResponseCodeDetail;
import id.co.pandz.rest_jposs.util.ISOLogger;
import io.micrometer.common.util.StringUtils;
import org.jdom2.Element;
import org.jpos.q2.QBeanSupport;
import org.jpos.transaction.Context;
import org.jpos.util.NameRegistrar;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QRcMapper extends QBeanSupport implements QRcMapperMBean {
    private Map<String, ResponseCodeDetail> rcMapping = new HashMap<String, ResponseCodeDetail>();

    @Override
    protected void startService() throws Exception {
        super.startService();

        List<Element> responseCodeElmList = getPersist().getChildren("response-code");
        for (Element responseCodeElm : responseCodeElmList) {

            String sourceRc = responseCodeElm.getAttributeValue("source-rc");
            String targetRc = responseCodeElm.getAttributeValue("target-rc");
            String status = responseCodeElm.getAttributeValue("status");
            String description = responseCodeElm.getAttributeValue("description");

            rcMapping.put(sourceRc, new ResponseCodeDetail(sourceRc, targetRc, Status.valueOf(status.toUpperCase()), description));
        }

        String name = getPersist().getAttributeValue("name");
        if(StringUtils.isNotBlank(name))
            setName(name);
    }

    @Override
    public void setName(String name) {
        NameRegistrar.register("rcmapper." + name, this);
    }

    @Override
    protected void stopService() throws Exception {
        super.stopService();
        String name = getPersist().getAttributeValue("name");
        NameRegistrar.unregister("rcmapper." + name);
    }

    public static QRcMapper getRcMapper(String name) {
        return (QRcMapper) NameRegistrar.get("rcmapper." + name, 3000l);
    }

    @Override
    public boolean containsKey(String sourceRc) {
        return rcMapping.containsKey(sourceRc);
    }

    @Override
    public ResponseCodeDetail getDetailRC(String sourceRc, Context ctx) {
        if(containsKey(sourceRc))
            return rcMapping.get(sourceRc);
        ISOLogger.logWarn(ctx, "RC MAPPING FOR [" + sourceRc + "] NOT FOUND");
        return ResponseCodeDetail.builder()
                .description("RC MAPPING FOR [" + sourceRc + "] NOT FOUND")
                .status(Status.FAILED)
                .targetRc(sourceRc)
                .build();
    }
}
