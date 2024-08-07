package id.co.pandz.rest_jposs.participant;

import org.jpos.transaction.AbortParticipant;
import org.jpos.transaction.Context;
import org.jpos.util.Logger;

import java.io.Serializable;

public class LogPrinterParticipant implements AbortParticipant {
    @Override
    public int prepare(long id, Serializable o) {
        return PREPARED | READONLY;
    }

    @Override
    public void commit(long id, Serializable context) {
        Context ctx = (Context) context;
        Logger.log(ctx.getLogEvent());
    }

    @Override
    public void abort(long id, Serializable context) {
        Context ctx = (Context) context;
        Logger.log(ctx.getLogEvent());
    }
}
