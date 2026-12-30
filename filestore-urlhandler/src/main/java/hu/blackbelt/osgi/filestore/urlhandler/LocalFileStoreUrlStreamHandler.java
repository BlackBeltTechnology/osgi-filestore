package hu.blackbelt.osgi.filestore.urlhandler;

/*-
 * #%L
 * URL handler for filestore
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

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Opens the URLs of one file store without OSGi. It is given to each URL when the URL is created, so the protocol does
 * not have to be registered. On OSGi {@link FileStoreUrlStreamHandler} is registered as a service instead.
 */
public class LocalFileStoreUrlStreamHandler extends URLStreamHandler {

    /** Id of a file in the database. The other stores use ids without hyphens. */
    private static final Pattern UUID_WITH_HYPHENS = Pattern.compile("\\p{XDigit}{8}(-\\p{XDigit}{4}){3}-\\p{XDigit}{12}(?=-)");

    private final FileStoreService fileStoreService;

    public LocalFileStoreUrlStreamHandler(final FileStoreService fileStoreService) {
        this.fileStoreService = fileStoreService;
    }

    @Override
    protected URLConnection openConnection(final URL url) {
        return open(url, fileStoreService);
    }

    // here and not in the other class: that one needs OSGi classes
    static URLConnection open(final URL url, final FileStoreService fileStoreService) {
        final String fileIdAndName = url.toString().substring((fileStoreService.getProtocol() + ":").length());
        final Matcher uuid = UUID_WITH_HYPHENS.matcher(fileIdAndName);
        final String fileId = uuid.lookingAt() ? uuid.group() : fileIdAndName.substring(0, fileIdAndName.indexOf('-'));
        return new FileStoreUrlConnection(url, fileStoreService, fileId);
    }
}
