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

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

/**
 * Value of the header {@code Content-Disposition} (RFC 6266). A header can contain only Latin-1 characters, so another
 * name is sent twice: {@code filename*} is the exact name, {@code filename} the nearest one for clients that do not know
 * {@code filename*}.
 */
final class ContentDisposition {

    private static final String UNCHANGED = "!#$&+-.^_`|~";
    private static final int LATIN_1 = 0xFF;

    private ContentDisposition() {
    }

    static String of(final String type, final String fileName) {
        if (fileName == null) {
            return type;
        }
        final String simple = simple(fileName);
        final String value = type + "; filename=\"" + simple + "\"";
        return simple.equals(fileName) && fileName.chars().allMatch(c -> c < 0x80) ? value : value + "; filename*=UTF-8''" + encoded(fileName);
    }

    /** Without quotation marks, which some clients do not read correctly even if they are escaped. */
    private static String simple(final String fileName) {
        final StringBuilder result = new StringBuilder();
        // macOS sends letters and accents as separate characters
        Normalizer.normalize(fileName, Normalizer.Form.NFC).codePoints().forEach(c -> {
            if (c == '"' || c == '\\' || Character.isISOControl(c)) {
                result.append('_');
            } else if (c <= LATIN_1) {
                result.appendCodePoint(c);
            } else {
                result.append(nearest(c));
            }
        });
        return result.toString();
    }

    private static String nearest(final int character) {
        final String parts = Normalizer.normalize(Character.toString(character), Normalizer.Form.NFD);
        // the long accent of Hungarian becomes the short one: these letters are in Latin-1
        final String shortAccent = Normalizer.normalize(parts.replace('\u030B', '\u0308'), Normalizer.Form.NFC);
        final String letter = isLatin1(shortAccent) ? shortAccent : parts.replaceAll("\\p{M}", "");
        return !letter.isEmpty() && isLatin1(letter) ? letter : "_";
    }

    private static boolean isLatin1(final String text) {
        return text.chars().allMatch(c -> c <= LATIN_1);
    }

    /** RFC 8187. */
    private static String encoded(final String fileName) {
        final StringBuilder result = new StringBuilder();
        for (byte b : fileName.getBytes(StandardCharsets.UTF_8)) {
            final char c = (char) (b & LATIN_1);
            if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || UNCHANGED.indexOf(c) >= 0) {
                result.append(c);
            } else {
                result.append(String.format("%%%02X", (int) c));
            }
        }
        return result.toString();
    }
}
