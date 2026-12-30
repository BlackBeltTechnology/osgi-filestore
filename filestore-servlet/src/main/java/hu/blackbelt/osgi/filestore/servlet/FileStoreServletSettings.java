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

import lombok.Builder;
import lombok.Value;

import static hu.blackbelt.osgi.filestore.servlet.Constants.CORS_PREFLIGHT_ERROR_CODE;
import static hu.blackbelt.osgi.filestore.servlet.Constants.HEADER_ACCEPT;
import static hu.blackbelt.osgi.filestore.servlet.Constants.HEADER_AUTHORIZATION;
import static hu.blackbelt.osgi.filestore.servlet.Constants.HEADER_CONTENT_DISPOSITION;
import static hu.blackbelt.osgi.filestore.servlet.Constants.HEADER_CONTENT_TYPE;
import static hu.blackbelt.osgi.filestore.servlet.Constants.HEADER_ORIGIN;

/**
 * Settings of {@link UploadServlet} and {@link DownloadServlet} without OSGi. The defaults are those of the OSGi
 * configurations, except {@link #isTokenRequired()}: here a token is required unless it is turned off.
 */
@Value
@Builder
public class FileStoreServletSettings {

    /** Path of the servlet. The servlet uses it only in its messages, the caller mounts it. */
    String servletPath;

    @Builder.Default
    boolean tokenRequired = true;

    /** Largest request in bytes, only for uploads. */
    @Builder.Default
    long maxSize = Constants.DEFAULT_REQUEST_LIMIT_KB;

    /** Largest file in bytes, only for uploads. */
    @Builder.Default
    long maxFileSize = Constants.DEFAULT_REQUEST_LIMIT_KB;

    /** Milliseconds, only for uploads. */
    @Builder.Default
    int slowUploads = Constants.DEFAULT_SLOW_DELAY_MILLIS;

    /** Milliseconds without data until an upload is canceled. */
    @Builder.Default
    int noDataTimeout = 20000;

    /** Origins separated by commas. */
    @Builder.Default
    String corsAllowOrigin = "*";

    @Builder.Default
    boolean corsAllowCredentials = true;

    /** Headers separated by commas. */
    @Builder.Default
    String corsAllowHeaders = HEADER_CONTENT_TYPE + "," + HEADER_ORIGIN + "," + HEADER_ACCEPT + "," + HEADER_AUTHORIZATION;

    /** Headers separated by commas. */
    @Builder.Default
    String corsExposeHeaders = HEADER_CONTENT_TYPE + "," + HEADER_CONTENT_DISPOSITION;

    @Builder.Default
    int corsMaxAge = -1;

    @Builder.Default
    int corsPreflightErrorStatus = CORS_PREFLIGHT_ERROR_CODE;
}
