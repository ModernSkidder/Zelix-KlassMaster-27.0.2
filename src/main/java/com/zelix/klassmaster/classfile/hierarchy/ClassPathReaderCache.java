package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.NodeVisitor;
import com.zelix.klassmaster.util.ObservableModel;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClassPathReaderCache implements NodeVisitor {
    public final boolean caseSensitive;
    public ClassPathResolver resolver;
    public boolean resolverRetained = false;
    public ZKMClasspath classpath;
    private Map classCache;

    public ClassPathReaderCache(ZKMClasspath zkmClasspath, boolean caseSensitive) throws ZKMException, IOException {
        this.classpath = zkmClasspath;
        this.caseSensitive = caseSensitive;
        zkmClasspath.addObserver(this);
        this.reset();
    }

    public static ClassPathResolver getResolver(ClassPathReaderCache classPathReaderCache) {
        return classPathReaderCache.resolver;
    }

    public static Map getClassCache(ClassPathReaderCache classPathReaderCache) {
        return classPathReaderCache.classCache;
    }

    public static boolean setResolverRetained(ClassPathReaderCache classPathReaderCache) {
        return classPathReaderCache.resolverRetained = true;
    }

    public static void resetCache(ClassPathReaderCache classPathReaderCache) throws ZKMException, IOException {
        classPathReaderCache.reset();
    }

    public static ZKMClasspath getClasspath(ClassPathReaderCache classPathReaderCache) {
        return classPathReaderCache.classpath;
    }

    public void close() {
        if (this.resolver != null) {
            this.resolver.close();
        }

        if (this.classpath != null) {
            this.classpath.closeJrtFileSystem();
        }

        this.classCache = null;
    }

    public void reset() throws ZKMException, IOException {
        if (!this.resolverRetained && this.resolver != null) {
            this.resolver.close();
        }

        this.resolver = new ClassPathResolver(this.classpath.getClasspath());
        this.resolverRetained = false;
        this.classCache = HiddenOptionFlags.USE_PARALLEL ? new ConcurrentHashMap() : ZKMUtils.createHashMap();
    }

    public Integer getClasspathRelease() {
        return this.classpath.getReleaseVersion();
    }

    @Override
    public void handleObservedChange(ObservableModel observableModel1, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        this.reset();
    }
}
