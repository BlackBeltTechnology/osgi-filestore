package hu.blackbelt.osgi.filestore.servlet;

/*-
 * #%L
 * Filestore servlet (file upload)
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import hu.blackbelt.osgi.filestore.api.FileStoreService;
import hu.blackbelt.osgi.filestore.security.api.TokenIssuer;
import hu.blackbelt.osgi.filestore.security.api.TokenValidator;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class WithoutOsgiTest {

    /** The classes are loaded and verified in a class loader that has no OSGi, Pax Web and old servlet classes. */
    @Test
    void servletsCanBeCreatedWithoutOsgiClasses() throws Exception {
        final URL[] classPath = Arrays.stream(System.getProperty("java.class.path").split(System.getProperty("path.separator"))).map(WithoutOsgiTest::url).toArray(URL[]::new);
        try (URLClassLoader loader = new URLClassLoader(classPath, ClassLoader.getPlatformClassLoader()) {
            @Override
            protected Class<?> loadClass(final String name, final boolean resolve) throws ClassNotFoundException {
                if (name.startsWith("org.osgi.") || name.startsWith("org.ops4j.pax.")
                        || name.startsWith("javax.servlet.")) { // keep-javax
                    throw new ClassNotFoundException(name);
                }
                return super.loadClass(name, resolve);
            }
        }) {
            final Class<?> settings = loader.loadClass(FileStoreServletSettings.class.getName());
            final Object builder = settings.getMethod("builder").invoke(null);
            final Object defaults = builder.getClass().getMethod("build").invoke(builder);
            final Class<?> files = loader.loadClass(FileStoreService.class.getName());
            final Class<?> validator = loader.loadClass(TokenValidator.class.getName());
            final Class<?> issuer = loader.loadClass(TokenIssuer.class.getName());
            assertNotNull(loader.loadClass(UploadServlet.class.getName()).getConstructor(files, validator, issuer, settings).newInstance(null, null, null, defaults));
            assertNotNull(loader.loadClass(DownloadServlet.class.getName()).getConstructor(files, validator, settings).newInstance(null, null, defaults));
        }
    }

    private static URL url(final String path) {
        try {
            return java.nio.file.Path.of(path).toUri().toURL();
        } catch (java.net.MalformedURLException e) {
            throw new IllegalStateException(e);
        }
    }
}
