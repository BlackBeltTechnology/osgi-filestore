package hu.blackbelt.osgi.filestore.security;

/*-
 * #%L
 * JUDO framework security for filestore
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

import hu.blackbelt.osgi.filestore.security.api.DownloadClaim;
import hu.blackbelt.osgi.filestore.security.api.Token;
import hu.blackbelt.osgi.filestore.security.api.exceptions.InvalidTokenException;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WithoutOsgiTest {

    private static final String ALGORITHM = "HS512";

    @Test
    void validatorAcceptsOnlyTokensOfTheSameKeyIssuerAndAudience() throws Exception {
        final KeyProvider key = new DefaultKeyProvider(ALGORITHM, secret('a'), null);
        final Token<DownloadClaim> claims = Token.<DownloadClaim>builder().jwtClaim(DownloadClaim.FILE_ID, "1").build();
        final String token = new DefaultTokenIssuer(key, ALGORITHM, "northwind", "northwind-", 5).createDownloadToken(claims);

        assertEquals("1", new DefaultTokenValidator(key, ALGORITHM, "northwind", "northwind-", 5, 60).parseDownloadToken(token).get(DownloadClaim.FILE_ID));

        assertThrows(InvalidTokenException.class, () -> new DefaultTokenValidator(new DefaultKeyProvider(ALGORITHM, secret('b'), null), ALGORITHM, "northwind", "northwind-", 5, 60).parseDownloadToken(token));
        assertThrows(InvalidTokenException.class, () -> new DefaultTokenValidator(key, ALGORITHM, "other", "northwind-", 5, 60).parseDownloadToken(token));
        assertThrows(InvalidTokenException.class, () -> new DefaultTokenValidator(key, ALGORITHM, "northwind", "other-", 5, 60).parseDownloadToken(token));
        // an upload token must not open a download
        assertThrows(InvalidTokenException.class, () -> new DefaultTokenValidator(key, ALGORITHM, "northwind", "northwind-", 5, 60).parseUploadToken(token));
        final String withoutExpiration = new DefaultTokenIssuer(key, ALGORITHM, "northwind", "northwind-", 0).createDownloadToken(claims);
        assertThrows(InvalidTokenException.class, () -> new DefaultTokenValidator(key, ALGORITHM, "northwind", "northwind-", 5, 60).parseDownloadToken(withoutExpiration));
    }

    private static String secret(final char content) {
        return Base64.getEncoder().encodeToString(String.valueOf(content).repeat(128).getBytes());
    }
}
