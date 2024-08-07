package id.co.pandz.rest_jposs.qBean;

import id.co.pandz.rest_jposs.dto.ResponseCodeDetail;
import org.jpos.q2.QBeanSupportMBean;
import org.jpos.transaction.Context;

public interface QRcMapperMBean extends QBeanSupportMBean {
    ResponseCodeDetail getDetailRC(String sourceRc, Context ctx);

    boolean containsKey(String sourceRc);
}
