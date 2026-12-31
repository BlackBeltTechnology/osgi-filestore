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
import hu.blackbelt.osgi.filestore.security.api.TokenValidator;
import hu.blackbelt.osgi.filestore.security.api.exceptions.InvalidTokenException;
import hu.blackbelt.osgi.filestore.servlet.exceptions.MissingParameterException;
import hu.blackbelt.osgi.filestore.servlet.exceptions.TokenRequiredException;
import hu.blackbelt.osgi.filestore.servlet.utils.CorsProcessor;
import hu.blackbelt.osgi.filestore.servlet.utils.UnsafeConfigurationWarnings;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.osgi.service.component.annotations.*;
import org.ops4j.pax.web.service.http.HttpService;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import jakarta.servlet.Servlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static hu.blackbelt.osgi.filestore.servlet.Constants.*;
import static hu.blackbelt.osgi.filestore.servlet.UploadUtils.*;

/**
 * Download servlet.
 */
@Component(immediate = true, configurationPolicy = ConfigurationPolicy.REQUIRE, service = Servlet.class)
@Designate(ocd = DownloadServlet.Config.class)
@Slf4j
public class DownloadServlet extends HttpServlet {

    @ObjectClassDefinition()
    public @interface Config {

        @AttributeDefinition(name = "Servlet path")
        String servletPath();

        @AttributeDefinition(required = false, name = "Token required", description = "Enforce token check", type = AttributeType.BOOLEAN)
        boolean tokenRequired() default false;

        @AttributeDefinition(name = "CORS allow origin", description = "Comma-separated list of Access-Control-Allow-Origin")
        String cors_allowOrigin() default ALL;

        @AttributeDefinition(name = "CORS allow headers", description = "Access-Control-Allow-Credentials", type = AttributeType.BOOLEAN)
        boolean cors_allowCredentials() default true;

        @AttributeDefinition(name = "CORS allow headers", description = "Comma-separated list of Access-Control-Allow-Headers")
        String cors_allowHeaders() default HEADER_CONTENT_TYPE + "," + HEADER_ORIGIN + "," + HEADER_ACCEPT + "," + HEADER_AUTHORIZATION;

        @AttributeDefinition(name = "CORS expose headers", description = "Comma-separated list of Access-Control-Expose-Headers")
        String cors_exposeHeaders() default HEADER_CONTENT_TYPE + "," + HEADER_CONTENT_DISPOSITION;

        @AttributeDefinition(name = "CORS max age", description = "Access-Control-Max-Age")
        int cors_maxAge() default -1;

        @AttributeDefinition(name = "CORS preflight error code", description = "HTTP status code returned by failed prefligth requests", type = AttributeType.INTEGER)
        int cors_prefligthErrorStatus() default CORS_PREFLIGHT_ERROR_CODE;
    }

    private CorsProcessor corsProcessor = CorsProcessor.builder().build();
    private String servletPath;
    private boolean tokenRequired;

    @Reference
    private HttpService httpService;

    @Reference(policyOption = ReferencePolicyOption.GREEDY)
    FileStoreService fileStoreService;

    @Reference(policyOption = ReferencePolicyOption.GREEDY, cardinality = ReferenceCardinality.OPTIONAL)
    TokenValidator tokenValidator;

    /** For OSGi. */
    public DownloadServlet() {
    }

    /**
     * Creates a servlet without OSGi. The caller mounts it.
     *
     * @param fileStoreService store of the files
     * @param tokenValidator   validates download tokens
     * @param settings         settings
     */
    public DownloadServlet(final FileStoreService fileStoreService, final TokenValidator tokenValidator, final FileStoreServletSettings settings) {
        this.fileStoreService = fileStoreService;
        this.tokenValidator = tokenValidator;
        configure(settings);
    }

    @Activate
    // without types: a catch of NamespaceException would need the OSGi class also in an application without OSGi
    @SneakyThrows
    protected void activate(DownloadServlet.Config config) {
        configure(FileStoreServletSettings.builder()
                .servletPath(config.servletPath())
                .tokenRequired(config.tokenRequired())
                .corsAllowOrigin(config.cors_allowOrigin())
                .corsAllowCredentials(config.cors_allowCredentials())
                .corsAllowHeaders(config.cors_allowHeaders())
                .corsExposeHeaders(config.cors_exposeHeaders())
                .corsMaxAge(config.cors_maxAge())
                .corsPreflightErrorStatus(config.cors_prefligthErrorStatus())
                .build());
        httpService.registerServlet(servletPath, this, getInitParams(servletPath), null);
    }

    private void configure(final FileStoreServletSettings settings) {
        corsProcessor = CorsProcessor.builder()
                .allowOrigins(settings.getCorsAllowOrigin() != null ? Arrays.asList(settings.getCorsAllowOrigin().split("\\s*,\\s*")) : Collections.emptyList())
                .allowCredentials(settings.isCorsAllowCredentials())
                .allowHeaders(Stream
                        .concat(
                                (settings.getCorsAllowHeaders() != null ? Arrays.asList(settings.getCorsAllowHeaders().split("\\s*,\\s*")) : Collections.<String>emptyList()).stream(),
                                Arrays.asList(HEADER_TOKEN).stream())
                        .collect(Collectors.toSet()))
                .exposeHeaders(Stream
                        .concat(
                                (settings.getCorsExposeHeaders() != null ? Arrays.asList(settings.getCorsExposeHeaders().split("\\s*,\\s*")) : Collections.<String>emptyList()).stream(),
                                Arrays.asList(HEADER_CONTENT_DISPOSITION).stream())
                        .collect(Collectors.toSet()))
                .maxAge(settings.getCorsMaxAge())
                .preflightErrorStatus(settings.getCorsPreflightErrorStatus())
                .build();
        servletPath = settings.getServletPath();
        tokenRequired = settings.isTokenRequired();
        UnsafeConfigurationWarnings.check(servletPath, tokenRequired, settings.getCorsAllowOrigin(), settings.isCorsAllowCredentials());
    }

    @Deactivate
    protected void deactivate() {
        httpService.unregister(servletPath);
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (corsProcessor.process(request, response, Arrays.asList(METHOD_GET, METHOD_OPTIONS))) {
            super.service(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        PER_THREAD_REQUEST.set(request);
        try {
            if (tokenRequired && tokenValidator == null) {
                throw new IllegalStateException(UploadUtils.getMessage(KEY_NOT_READY));
            }
            final Token<DownloadClaim> downloadToken;
            if (tokenValidator != null) {
                downloadToken = UploadUtils.isBlank(request.getHeader(HEADER_TOKEN)) ? null : tokenValidator.parseDownloadToken(request.getHeader(HEADER_TOKEN));
                if (downloadToken == null) {
                    throw new TokenRequiredException(UploadUtils.getMessage(KEY_MISSING_TOKEN, HEADER_TOKEN));
                }
            } else {
                downloadToken = null;
            }
            String fileId = request.getParameter(PARAM_FILE_ID);
            String inlineDispositionFromUrl = request.getParameter(DownloadClaim.DISPOSITION.getJwtClaimName());

            if (downloadToken != null) {
                final String tokenFileId = (String) downloadToken.get(DownloadClaim.FILE_ID);
                if (fileId != null && !Objects.equals(fileId, tokenFileId)) {
                    throw new InvalidTokenException(null);
                } else if (fileId == null) {
                    fileId = tokenFileId;
                }
            } else if (fileId == null) {
                throw new MissingParameterException(UploadUtils.getMessage(KEY_MISSING_PARAMETER, PARAM_FILE_ID));
            }
            String fileName = fileStoreService.getFileName(fileId);
            String contentType = fileStoreService.getMimeType(fileId);
            long size = fileStoreService.getSize(fileId);
            Optional<String> disposition = Optional.ofNullable(inlineDispositionFromUrl);
            if (disposition.isEmpty()) {
                disposition = Optional.ofNullable(downloadToken).map(t -> (String) t.get(DownloadClaim.DISPOSITION));
            }

            if (fileName == null && downloadToken != null) {
                fileName = (String) downloadToken.get(DownloadClaim.FILE_NAME);
            }
            if (contentType == null && downloadToken != null) {
                contentType = (String) downloadToken.get(DownloadClaim.FILE_MIME_TYPE);
            }
            if (fileName != null) {
                response.setHeader("Content-Disposition", disposition.orElse("attachment") + "; filename=\"" + fileName + "\"");
            } else {
                response.setHeader("Content-Disposition", disposition.orElse("attachment"));
            }
            if (contentType != null) {
                response.setContentType(contentType);
            }
            if (size < Integer.MAX_VALUE && size >= 0) {
                response.setContentLength((int) size);
            }

            final InputStream in = fileStoreService.get(fileId);
            final OutputStream out = response.getOutputStream();

            copyFromInputStreamToOutputStream(in, out);
        } catch (TokenRequiredException e) {
            response.setContentType(MIMETYPE_TEXT_PLAIN);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            renderJsonResponse(request, response, String.format(XML_ERROR_S_ERROR, e.getMessage()));
        } catch (InvalidTokenException e) {
            response.setContentType(MIMETYPE_TEXT_PLAIN);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            renderJsonResponse(request, response, String.format(XML_ERROR_S_ERROR, UploadUtils.getMessage(KEY_INVALID_TOKEN)));
        } catch (MissingParameterException e) {
            response.setContentType(MIMETYPE_TEXT_PLAIN);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderJsonResponse(request, response, String.format(XML_ERROR_S_ERROR, e.getMessage()));
        } catch (Exception e) {
            response.setContentType(MIMETYPE_TEXT_PLAIN);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            log.error(String.format(MSG_S_EXCEPTION_S, request.getSession().getId(), e.getMessage()), e);
            renderJsonResponse(request, response, String.format(XML_ERROR_S_ERROR, e.getMessage()));
        } finally {
            PER_THREAD_REQUEST.set(null);
        }
    }

    private Dictionary getInitParams(String name) {
        Dictionary dictionary = new Hashtable();
        dictionary.put("servlet-name", "DownloadServlet-" + name);
        return dictionary;
    }

}
