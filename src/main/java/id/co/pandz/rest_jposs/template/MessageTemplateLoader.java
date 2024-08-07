package id.co.pandz.rest_jposs.template;

import freemarker.cache.TemplateLoader;

import java.io.*;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.security.PrivilegedActionException;
import java.security.PrivilegedExceptionAction;
import java.util.HashMap;
import java.util.Map;

public class MessageTemplateLoader implements TemplateLoader {
    private Map<String, File> templateMap = new HashMap<String, File>();

    public void putTemplate(String name, File file) {
        this.templateMap.put(name, file);
    }

    @Override
    public Object findTemplateSource(String name) throws IOException {
        return this.templateMap.get(name);
    }

    @Override
    public long getLastModified(Object templateSource) {
        return (AccessController.doPrivileged(new PrivilegedAction<Long>() {
            @Override
            public Long run() {
                return Long.valueOf(((File) templateSource).lastModified());
            }
        })).longValue();
    }

    @Override
    public Reader getReader(Object templateSource, String encoding) throws IOException {
        try {
            return AccessController.doPrivileged(new PrivilegedExceptionAction<Reader>() {
                @Override
                public Reader run() throws IOException {
                    if (!(templateSource instanceof File)) {
                        throw new IllegalArgumentException(
                                "templateSource wasn't a File, but a: " +
                                        templateSource.getClass().getName());
                    }
                    return new InputStreamReader(new FileInputStream((File) templateSource), encoding);
                }
            });
        } catch (PrivilegedActionException e) {
            throw (IOException) e.getException();
        }
    }

    @Override
    public void closeTemplateSource(Object templateSource) throws IOException {
        // Do Nothing
    }
}
