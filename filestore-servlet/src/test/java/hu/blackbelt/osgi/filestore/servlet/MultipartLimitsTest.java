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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Limits of the parser: long names have to work, a request with very many parts must not. */
class MultipartLimitsTest {

    private static final String DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    private final FileStoreService files = mock(FileStoreService.class);
    private final HttpServletRequest request = mock(HttpServletRequest.class);
    private final HttpServletResponse response = mock(HttpServletResponse.class, RETURNS_DEEP_STUBS);

    @BeforeEach
    void setUp() throws Exception {
        final Map<String, Object> attributes = new HashMap<>();
        final HttpSession session = mock(HttpSession.class);
        when(session.getId()).thenReturn("session");
        when(session.getAttribute(anyString())).thenAnswer(i -> attributes.get(i.<String>getArgument(0)));
        doAnswer(i -> attributes.put(i.getArgument(0), i.getArgument(1))).when(session).setAttribute(anyString(), any());
        when(request.getSession()).thenReturn(session);
        when(request.getLocale()).thenReturn(Locale.ENGLISH);
        when(request.getMethod()).thenReturn("POST");
        when(request.getCharacterEncoding()).thenReturn("UTF-8");
        when(request.getContentType()).thenReturn("multipart/form-data; boundary=X");
        when(files.put(any(), anyString(), anyString())).thenReturn("id");
        when(files.getAccessUrl(any())).thenReturn(new URL("file:id"));
    }

    /** 255 characters is the longest name of the usual file systems, and the letter needs two bytes. */
    @Test
    void longestNameIsAccepted() throws Exception {
        final String name = "\u0151".repeat(250) + ".docx";

        upload(1, name);

        verify(files).put(any(), eq(name), eq(DOCX));
    }

    @Test
    void someFilesAreAccepted() throws Exception {
        upload(20, "a.docx");

        verify(files, times(20)).put(any(), eq("a.docx"), eq(DOCX));
    }

    @Test
    void veryManyPartsAreRefused() throws Exception {
        upload(5000, "a.docx");

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verify(response.getWriter()).print(contains("more than 100 parts"));
        verifyNoInteractions(files);
    }

    private void upload(final int count, final String name) throws Exception {
        final StringBuilder body = new StringBuilder();
        for (int i = 0; i < count; i++) {
            body.append("--X\r\nContent-Disposition: form-data; name=\"file\"; filename=\"").append(name)
                    .append("\"\r\nContent-Type: ").append(DOCX).append("\r\n\r\nabc\r\n");
        }
        final byte[] bytes = body.append("--X--\r\n").toString().getBytes(UTF_8);
        when(request.getContentLengthLong()).thenReturn((long) bytes.length);
        when(request.getHeader("Content-length")).thenReturn(String.valueOf(bytes.length));
        final ByteArrayInputStream in = new ByteArrayInputStream(bytes);
        when(request.getInputStream()).thenReturn(new ServletInputStream() {
            @Override
            public int read() throws IOException {
                return in.read();
            }

            @Override
            public boolean isFinished() {
                return in.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(final ReadListener listener) {
                throw new UnsupportedOperationException();
            }
        });
        final UploadServlet servlet = new UploadServlet();
        servlet.maxSize = 50_000_000;
        servlet.maxFileSize = 50_000_000;
        servlet.noDataTimeout = 20_000;
        servlet.fileStoreService = files;

        servlet.doPost(request, response);
    }
}
