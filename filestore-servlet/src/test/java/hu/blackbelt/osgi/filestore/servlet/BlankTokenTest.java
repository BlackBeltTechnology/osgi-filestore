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
import hu.blackbelt.osgi.filestore.security.api.DownloadClaim;
import hu.blackbelt.osgi.filestore.security.api.Token;
import hu.blackbelt.osgi.filestore.security.api.TokenIssuer;
import hu.blackbelt.osgi.filestore.security.api.TokenValidator;
import hu.blackbelt.osgi.filestore.security.api.UploadClaim;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** A blank token is a missing token: 403, and the store is not used. */
class BlankTokenTest {

    private final FileStoreService files = mock(FileStoreService.class);
    private final TokenValidator validator = mock(TokenValidator.class);
    private final HttpServletRequest request = mock(HttpServletRequest.class, RETURNS_DEEP_STUBS);
    private final HttpServletResponse response = mock(HttpServletResponse.class, RETURNS_DEEP_STUBS);

    /** The validator answers as the default one, which returns a token without claims for a blank text. */
    @BeforeEach
    void setUp() throws Exception {
        when(request.getLocale()).thenReturn(Locale.ENGLISH);
        when(validator.parseUploadToken(anyString())).thenReturn(Token.<UploadClaim>builder().build());
        when(validator.parseDownloadToken(anyString())).thenReturn(Token.<DownloadClaim>builder().build());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "\t"})
    void uploadIsRefused(final String token) throws Exception {
        when(request.getHeader(Constants.HEADER_TOKEN)).thenReturn(token);
        final UploadServlet servlet = new UploadServlet();
        TestSupport.inject(servlet, "tokenRequired", true);
        servlet.fileStoreService = files;
        servlet.tokenValidator = validator;
        servlet.tokenIssuer = mock(TokenIssuer.class);

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verifyNoInteractions(files);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "\t"})
    void downloadIsRefused(final String token) throws Exception {
        when(request.getHeader(Constants.HEADER_TOKEN)).thenReturn(token);
        when(request.getParameter(Constants.PARAM_FILE_ID)).thenReturn(null);
        final DownloadServlet servlet = new DownloadServlet();
        TestSupport.inject(servlet, "tokenRequired", true);
        servlet.fileStoreService = files;
        servlet.tokenValidator = validator;

        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verifyNoInteractions(files);
    }
}
