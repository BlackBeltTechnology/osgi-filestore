package hu.blackbelt.osgi.filestore.s3;

import hu.blackbelt.osgi.filestore.urlhandler.LocalFileStoreUrlStreamHandler;
import java.net.URLStreamHandler;
import hu.blackbelt.osgi.filestore.api.FileStoreService;
import hu.blackbelt.osgi.filestore.api.FilenameUtils;
import hu.blackbelt.osgi.filestore.urlhandler.FileStoreUrlStreamHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.sling.commons.mime.MimeTypeService;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.osgi.service.url.URLStreamHandlerService;
import com.github.davidmoten.aws.lw.client.Client;
import com.github.davidmoten.aws.lw.client.HttpMethod;
import com.github.davidmoten.aws.lw.client.Response;
import com.github.davidmoten.aws.lw.client.ResponseInputStream;
import com.github.davidmoten.aws.lw.client.ServiceException;
import com.github.davidmoten.aws.lw.client.xml.XmlElement;
import com.github.davidmoten.aws.lw.client.xml.builder.Xml;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.net.URL;
import java.util.*;

@Component(immediate = true, configurationPolicy = ConfigurationPolicy.REQUIRE)
@Designate(ocd = S3FileStoreService.Config.class)
@Slf4j
public class S3FileStoreService implements FileStoreService {

    @ObjectClassDefinition()
    public @interface Config {

        @AttributeDefinition(name = "Protocol", description = "Protocol of URL stream handler")
        String protocol();

        @AttributeDefinition(name = "Bucket name", description = "S3 bucket name")
        String bucketName();

        @AttributeDefinition(name = "Endpoint", description = "S3 endpoint URL (for MinIO/custom S3)")
        String endpoint() default "";

        @AttributeDefinition(name = "Access key", description = "S3 access key")
        String accessKey();

        @AttributeDefinition(name = "Secret key", description = "S3 secret key")
        String secretKey();

        @AttributeDefinition(name = "Region", description = "S3 region")
        String region() default "us-east-1";
    }

    public static final String FILE_ID_CANNOT_BE_NULL = "fileId cannot be null";
    public static final String NOT_FOUND_MESSAGE = "File not found";
    public static final String META_FILENAME = "filename";
    public static final String META_MIME_TYPE = "mimetype";
    public static final String META_CREATE_TIME = "createtime";
    public static final String META_SIZE = "size";
    public static final String MINUS = "-";

    private static final int MULTIPART_THRESHOLD = 5 * 1024 * 1024;

    @Reference
    MimeTypeService mimeTypeService;

    Client s3Client;
    String bucketName;
    String protocol;

    private ServiceRegistration<URLStreamHandlerService> urlStreamHandlerServiceServiceRegistration;

    /** Only for the URLs of an instance without OSGi. */
    private URLStreamHandler urlStreamHandler;

    /** For OSGi. */
    public S3FileStoreService() {
    }

    /**
     * Creates a service without OSGi.
     *
     * @param mimeTypeService finds the MIME type by file name and the other way round
     * @param protocol        protocol of the access URLs
     * @param bucketName      bucket of the files
     * @param region          region of the bucket
     * @param accessKey       access key
     * @param secretKey       secret key
     * @param endpoint        URL of a service other than AWS, null or empty: AWS
     */
    public S3FileStoreService(final MimeTypeService mimeTypeService, final String protocol, final String bucketName, final String region,
                              final String accessKey, final String secretKey, final String endpoint) {
        this.mimeTypeService = mimeTypeService;
        configure(protocol, bucketName, region, accessKey, secretKey, endpoint);
        urlStreamHandler = new LocalFileStoreUrlStreamHandler(this);
    }

    private void configure(final String configuredProtocol, final String configuredBucketName, final String region,
                           final String accessKey, final String secretKey, final String configuredEndpoint) {
        protocol = configuredProtocol != null ? configuredProtocol.toLowerCase() : null;
        bucketName = configuredBucketName;

        if (configuredEndpoint != null && configuredEndpoint.toLowerCase().startsWith("http://")) {
            log.warn("S3 filestore endpoint {} is cleartext: signed credentials and file content travel unencrypted,"
                    + " use https:// outside of local development", configuredEndpoint);
        }

        if (s3Client == null) {
            var builder = Client.s3()
                    .region(region)
                    .accessKey(accessKey)
                    .secretKey(secretKey);

            if (configuredEndpoint != null && !configuredEndpoint.isEmpty()) {
                String ep = configuredEndpoint;
                if (!ep.endsWith("/")) {
                    ep = ep + "/";
                }
                String endpoint = ep;
                builder = builder.baseUrlFactory((svc, rgn) -> endpoint);
            }
            s3Client = builder.build();
        }
    }

    @Activate
    void activate(BundleContext context, Config config) {
        configure(config.protocol(), config.bucketName(), config.region(), config.accessKey(), config.secretKey(), config.endpoint());

        if (context != null) {
            Dictionary<String, Object> props = new Hashtable<>();
            props.put("url.handler.protocol", protocol);
            urlStreamHandlerServiceServiceRegistration = context.registerService(
                    URLStreamHandlerService.class, new FileStoreUrlStreamHandler(this), props);
        }
    }

    @Deactivate
    void deactivate() {
        if (urlStreamHandlerServiceServiceRegistration != null) {
            urlStreamHandlerServiceServiceRegistration.unregister();
        }
        urlStreamHandlerServiceServiceRegistration = null;
        s3Client = null;
    }

    @Override
    public String put(InputStream data, String fileName, String mimeType) throws IOException {
        String fileId = UUID.randomUUID().toString().replaceAll(MINUS, "");

        String fn = fileName;
        String mt = mimeType;

        if (isNullOrEmpty(fileName)) {
            if (!isNullOrEmpty(mimeType)) {
                fn = fileId + "." + mimeTypeService.getExtension(mimeType);
            } else {
                fn = fileId + ".bin";
            }
        } else {
            fn = FilenameUtils.makeValidFilename(fileName);
        }
        if (isNullOrEmpty(mimeType)) {
            mt = mimeTypeService.getMimeType(fn);
        }
        if (mt == null) {
            mt = "application/octet-stream";
        }

        String createTime = String.valueOf(System.currentTimeMillis());

        byte[] buffer = new byte[MULTIPART_THRESHOLD];
        int totalRead = 0;
        int bytesRead;
        while (totalRead < MULTIPART_THRESHOLD
                && (bytesRead = data.read(buffer, totalRead, MULTIPART_THRESHOLD - totalRead)) != -1) {
            totalRead += bytesRead;
        }

        if (totalRead < MULTIPART_THRESHOLD) {
            byte[] trimmed = Arrays.copyOf(buffer, totalRead);
            putSmallFile(fileId, trimmed, fn, mt, createTime);
        } else {
            int probe = data.read();
            if (probe == -1) {
                putSmallFile(fileId, buffer, fn, mt, createTime);
            } else {
                InputStream combinedStream = new SequenceInputStream(
                        new ByteArrayInputStream(buffer),
                        new SequenceInputStream(
                                new ByteArrayInputStream(new byte[]{(byte) probe}),
                                data
                        )
                );
                putLargeFile(fileId, combinedStream, fn, mt, createTime);
            }
        }

        return fileId;
    }

    private void putSmallFile(String fileId, byte[] content, String fileName, String mimeType, String createTime) {
        s3Client.path(bucketName, fileId)
                .method(HttpMethod.PUT)
                .header("Content-Type", mimeType)
                .metadata(META_FILENAME, fileName)
                .metadata(META_MIME_TYPE, mimeType)
                .metadata(META_CREATE_TIME, createTime)
                .metadata(META_SIZE, String.valueOf(content.length))
                .requestBody(content)
                .execute();
    }

    /**
     * Multipart upload. Not using the client library's {@code Multipart} helper: it sends the
     * initiate request with no body, hence no {@code Content-Length} (GCS answers 411), and writes
     * {@code xmlns="http:s3.amazonaws.com/..."} - a malformed URI - on the complete document (GCS
     * answers 400). Amazon S3 tolerates both.
     */
    private void putLargeFile(String fileId, InputStream combinedStream, String fileName, String mimeType, String createTime) throws IOException {
        String uploadId = s3Client.path(bucketName, fileId).query("uploads").method(HttpMethod.POST)
                .header("Content-Type", mimeType)
                .metadata(META_FILENAME, fileName)
                .metadata(META_MIME_TYPE, mimeType)
                .metadata(META_CREATE_TIME, createTime)
                .requestBody(new byte[0]) // empty, not absent: this is what emits Content-Length: 0
                .responseAsXml().content("UploadId");

        try {
            Xml complete = Xml.create("CompleteMultipartUpload");
            byte[] buffer = new byte[MULTIPART_THRESHOLD];
            int partNumber = 0;
            int read;
            while ((read = readFully(combinedStream, buffer)) > 0) {
                partNumber++;
                String eTag = s3Client.path(bucketName, fileId)
                        .query("partNumber", String.valueOf(partNumber)).query("uploadId", uploadId)
                        .method(HttpMethod.PUT)
                        .requestBody(read == buffer.length ? buffer : Arrays.copyOf(buffer, read))
                        .responseExpectStatusCode(200)
                        .firstHeader("ETag").orElseThrow(() -> new IOException("Part upload returned no ETag"));
                complete = complete.element("Part")
                        .element("ETag").content(eTag).up()
                        .element("PartNumber").content(String.valueOf(partNumber)).up()
                        .up();
            }

            // CompleteMultipartUpload may answer 200 with an <Error> document, so the status alone
            // does not prove the object exists.
            XmlElement result = s3Client.path(bucketName, fileId).query("uploadId", uploadId)
                    .method(HttpMethod.POST)
                    .requestBody(complete.toString())
                    .responseAsXml();
            if ("Error".equals(result.name())) {
                StringBuilder detail = new StringBuilder();
                for (XmlElement child : result.children()) {
                    detail.append(' ').append(child.name()).append('=').append(child.content());
                }
                throw new IOException("CompleteMultipartUpload answered 200 with an error:" + detail);
            }
        } catch (IOException | RuntimeException e) {
            abortQuietly(fileId, uploadId, e);
            throw e;
        }
    }

    /** Best effort: an abort failure is attached to {@code cause}, never replaces it. */
    private void abortQuietly(String fileId, String uploadId, Exception cause) {
        try {
            s3Client.path(bucketName, fileId).query("uploadId", uploadId).method(HttpMethod.DELETE).execute();
        } catch (RuntimeException abortFailure) {
            cause.addSuppressed(abortFailure);
        }
    }

    /** Fills {@code buffer} unless the stream ends first. @return bytes read, 0 at end of stream. */
    private static int readFully(InputStream data, byte[] buffer) throws IOException {
        int total = 0;
        int read;
        while (total < buffer.length && (read = data.read(buffer, total, buffer.length - total)) != -1) {
            total += read;
        }
        return total;
    }

    @Override
    public boolean exists(String id) {
        String fileId = getStrippedId(id);
        return s3Client.path(bucketName, fileId).exists();
    }

    @Override
    public InputStream get(String id) throws IOException {
        String fileId = getStrippedId(id);
        ResponseInputStream response = s3Client.path(bucketName, fileId).responseInputStream();
        if (response.statusCode() == 404) {
            response.close();
            throw new IllegalArgumentException(NOT_FOUND_MESSAGE);
        }
        return response;
    }

    @Override
    public String getMimeType(String id) throws IOException {
        String fileId = getStrippedId(id);
        try {
            return getObjectMetadata(fileId).get(META_MIME_TYPE);
        } catch (ServiceException e) {
            throw new IllegalArgumentException(NOT_FOUND_MESSAGE);
        }
    }

    @Override
    public String getFileName(String id) throws IOException {
        String fileId = getStrippedId(id);
        try {
            return getObjectMetadata(fileId).get(META_FILENAME);
        } catch (ServiceException e) {
            throw new IllegalArgumentException(NOT_FOUND_MESSAGE);
        }
    }

    @Override
    public long getSize(String id) throws IOException {
        String fileId = getStrippedId(id);
        try {
            Map<String, String> metadata = getObjectMetadata(fileId);
            String metaSize = metadata.get(META_SIZE);
            if (metaSize != null) {
                return Long.parseLong(metaSize);
            }
            String contentLength = metadata.get("__content-length__");
            if (contentLength != null) {
                return Long.parseLong(contentLength);
            }
            throw new IllegalArgumentException(NOT_FOUND_MESSAGE);
        } catch (ServiceException e) {
            throw new IllegalArgumentException(NOT_FOUND_MESSAGE);
        }
    }

    @Override
    public Date getCreateTime(String id) throws IOException {
        String fileId = getStrippedId(id);
        try {
            long createTime = Long.parseLong(getObjectMetadata(fileId).get(META_CREATE_TIME));
            return new Date(createTime);
        } catch (ServiceException e) {
            throw new IllegalArgumentException(NOT_FOUND_MESSAGE);
        }
    }

    @Override
    public URL getAccessUrl(String id) throws IOException {
        String fileId = getStrippedId(id);
        return new URL(null, protocol + ":" + fileId + MINUS + getFileName(fileId), urlStreamHandler);
    }

    @Override
    public String getProtocol() {
        return protocol;
    }

    private Map<String, String> getObjectMetadata(String fileId) {
        Response response = s3Client.path(bucketName, fileId)
                .method(HttpMethod.HEAD)
                .response();
        if (!response.isOk()) {
            throw new ServiceException(response.statusCode(), "Object not found");
        }
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : response.metadata().entrySet()) {
            result.put(entry.getKey(), entry.getValue());
        }
        response.firstHeader("Content-Length")
                .ifPresent(cl -> result.put("__content-length__", cl));
        return result;
    }

    static boolean isNullOrEmpty(String string) {
        return string == null || string.isEmpty();
    }

    private String getStrippedId(String id) {
        if (id == null) {
            throw new IllegalArgumentException(FILE_ID_CANNOT_BE_NULL);
        }
        if (id.contains(":") && id.split(":").length >= 2) {
            return id.split(":")[1];
        }
        return id;
    }
}
