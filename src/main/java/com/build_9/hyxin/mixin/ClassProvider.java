package com.build_9.hyxin.mixin;

import com.build_9.hyxin.LaunchEnvironment;
import org.spongepowered.asm.service.IClassProvider;

import java.net.URL;

public class ClassProvider implements IClassProvider {

    @Override
    public URL[] getClassPath() {
        return new URL[0];
    }

    @Override
    public Class<?> findClass(String name) throws ClassNotFoundException {
        return findClassInternal(name, true);
    }

    @Override
    public Class<?> findClass(String name, boolean initialize) throws ClassNotFoundException {
        return findClassInternal(name, initialize);
    }

    @Override
    public Class<?> findAgentClass(String name, boolean initialize) throws ClassNotFoundException {
        return this.findClass(name, initialize);
    }

    /**
     * Internal method to find a class, checking for synthetic classes if the
     * class cannot be found through normal class loading.
     */
    private Class<?> findClassInternal(String name, boolean initialize) throws ClassNotFoundException {
        try {
            ClassLoader loader = LaunchEnvironment.get().findLoaderForClass(name);
            return Class.forName(name, initialize, loader);
        } catch (ClassNotFoundException e) {
            // Class not found on disk - check if it's a synthetic class (accessor/invoker)
            Class<?> syntheticClass = SyntheticClassRegistry.get().findSyntheticClass(name);
            if (syntheticClass != null) {
                return syntheticClass;
            }
            throw e;
        }
    }
}