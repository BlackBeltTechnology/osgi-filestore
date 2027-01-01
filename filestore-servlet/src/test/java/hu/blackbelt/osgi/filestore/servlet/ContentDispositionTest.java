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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContentDispositionTest {

    @Test
    void aSimpleNameIsSentOnce() {
        assertEquals("attachment; filename=\"report 1.pdf\"", ContentDisposition.of("attachment", "report 1.pdf"));
        assertEquals("inline", ContentDisposition.of("inline", null));
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '`', value = {
            "árvíztűrő.pdf,             árvíztürö.pdf, %C3%A1rv%C3%ADzt%C5%B1r%C5%91.pdf",
            "ŐŰ.pdf,                    ÖÜ.pdf,        %C5%90%C5%B0.pdf",
            "é.pdf,                     é.pdf,         %C3%A9.pdf",
            // as macOS sends it
            "o\u030B.pdf,              ö.pdf,         o%CC%8B.pdf",
            "Łódź – č.pdf,              _ódz _ c.pdf,  %C5%81%C3%B3d%C5%BA%20%E2%80%93%20%C4%8D.pdf",
            "日本😀.pdf,                ___.pdf,       %E6%97%A5%E6%9C%AC%F0%9F%98%80.pdf",
            "a\"b\\c.pdf,            a_b_c.pdf,     a%22b%5Cc.pdf",
            "it's (50%); *.pdf,        it's (50%); *.pdf, it%27s%20%2850%25%29%3B%20%2A.pdf"})
    void anotherNameIsSentExactlyAndSimplified(final String name, final String simple, final String exact) {
        final String once = "attachment; filename=\"" + simple + "\"";
        final boolean ascii = name.equals(simple) && name.chars().allMatch(c -> c < 0x80);
        assertEquals(ascii ? once : once + "; filename*=UTF-8''" + exact, ContentDisposition.of("attachment", name));
    }

    @Test
    void aLineBreakDoesNotStartAnotherHeader() {
        assertEquals("attachment; filename=\"a__X-Other: b\"; filename*=UTF-8''a%0D%0AX-Other%3A%20b", ContentDisposition.of("attachment", "a\r\nX-Other: b"));
    }
}
