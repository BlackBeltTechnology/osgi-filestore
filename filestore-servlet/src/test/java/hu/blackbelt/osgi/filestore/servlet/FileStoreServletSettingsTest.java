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

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStoreServletSettingsTest {

    /** Except servletPath, which has no default, and tokenRequired. */
    @Test
    void defaultsAreThoseOfTheOsgiConfigurations() throws Exception {
        final FileStoreServletSettings settings = FileStoreServletSettings.builder().build();
        final Map<String, Object> upload = Map.of("maxSize", settings.getMaxSize(), "maxFileSize", settings.getMaxFileSize(),
                "slowUploads", settings.getSlowUploads(), "noDataTimeout", settings.getNoDataTimeout());
        final Map<String, Object> both = Map.of("cors_allowOrigin", settings.getCorsAllowOrigin(), "cors_allowCredentials", settings.isCorsAllowCredentials(),
                "cors_allowHeaders", settings.getCorsAllowHeaders(), "cors_exposeHeaders", settings.getCorsExposeHeaders(),
                "cors_maxAge", settings.getCorsMaxAge(), "cors_prefligthErrorStatus", settings.getCorsPreflightErrorStatus());

        for (Map.Entry<String, Object> setting : upload.entrySet()) {
            assertEquals(UploadServlet.Config.class.getMethod(setting.getKey()).getDefaultValue(), setting.getValue(), setting.getKey());
        }
        for (Class<?> config : new Class<?>[]{UploadServlet.Config.class, DownloadServlet.Config.class}) {
            for (Map.Entry<String, Object> setting : both.entrySet()) {
                assertEquals(config.getMethod(setting.getKey()).getDefaultValue(), setting.getValue(), config + " " + setting.getKey());
            }
        }
        assertEquals(upload.size() + both.size() + 2, Stream.of(UploadServlet.Config.class.getMethods()).map(Method::getDeclaringClass).filter(UploadServlet.Config.class::equals).count());
        assertTrue(settings.isTokenRequired());
    }
}
