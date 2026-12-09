/*
 * Copyright 2023 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.spreadsheet.dominokit.clipboard;

import walkingkooka.ToStringBuilder;
import walkingkooka.net.header.HasContentType;
import walkingkooka.net.header.MediaType;
import walkingkooka.spreadsheet.dominokit.AppContext;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.SpreadsheetCellRange;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.text.HasText;
import walkingkooka.text.printer.IndentingPrinter;
import walkingkooka.text.printer.TreePrintable;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonObject;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;

import java.util.Objects;
import java.util.Optional;

/**
 * Represents text with a {@link MediaType} which can be read or written to the clipboard with {@link MediaType} set
 * to text/plain. Unfortunately all current browsers only support three media type (text/plain, text/html, image/png)
 * and no suffixes therefore it is not possible to set a true mime type, thus the need for an envelope shown below.
 * <br>
 * JSON holding a range of cells
 * <pre>
 * {
 *   "mediaType": "application/json+walkingkooka.spreadsheet.value.SpreadsheetCell",
 *   "cellRange": "A1:B2",
 *   "text": {
 *     "A1": {
 *       "formula": {
 *         "text": "=1"
 *       },
 *       "style": {
 *         "text-align": "CENTER"
 *       }
 *     },
 *     "B2": {
 *       "formula": {
 *         "text": "=22"
 *       },
 *       "formatter": "text-formatter- @"
 *     }
 *   }
 * }
 * </pre>
 * JSON Holding formulas
 * <pre>
 * {
 *   "mediaType": "application/json+walkingkooka.spreadsheet.formula.SpreadsheetFormula",
 *   "cellRange": "A1",
 *   "text": {
 *     "A1": ""
 *   }
 * }
 * </pre>
 * JSON holding {@link SpreadsheetFormatterSelector}
 * <pre>
 * {
 *   "mediaType": "application/json+walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector",
 *   "cellRange": "A1:B2",
 *   "text": {
 *     "A1": "date dd/mm/yyyy",
 *     "B2": "number $0.00"
 *   }
 * }
 * </pre>
 * JSON holding {@link SpreadsheetParserSelector}
 * <pre>
 * {
 *   "mediaType": "application/json+walkingkooka.spreadsheet.formatter.SpreadsheetParserSelector",
 *   "cellRange": "A1:B2",
 *   "text": {
 *     "A1": "date dd/mm/yyyy",
 *     "B2": "number $0.00"
 *   }
 * }
 * </pre>
 * JSON holding a range of cells styles
 * <pre>
 * {
 *   "mediaType": "application/json+walkingkooka.tree.text.TextStyle",
 *   "cellRange": "A1:C3",
 *   "text": {
 *     "A1": {
 *       "color": "#000"
 *     },
 *     "B2": {
 *       "font-weight": "bold",
 *       "text-align": "left"
 *     }
 *   }
 * }
 * </pre>
 * JSON holding formatted values
 * <pre>
 * {
 *   "mediaType": "application/json+walkingkooka.tree.text.TextNode",
 *   "cellRange": "A1:B2",
 *   "text": {
 *     "A1": {
 *       "type": "text",
 *       "value": "111"
 *     },
 *     "B2": {
 *       "type": "text",
 *       "value": "222"
 *     }
 *   }
 * }
 * </pre>
 */
public final class ClipboardTextItem implements HasContentType,
    HasText,
    TreePrintable {

    public final static ClipboardTextItem EMPTY = new ClipboardTextItem(
        NO_CONTENT_TYPE,
        ""
    );

    /**
     * Extracts part or all of the cell using the {@link SpreadsheetCellClipboardKind} to JSON.
     */
    public static ClipboardTextItem toJson(final SpreadsheetCellRange range,
                                           final SpreadsheetCellClipboardKind spreadsheetCellClipboardKind,
                                           final JsonNodeMarshallContext context) {
        Objects.requireNonNull(range, "range");
        Objects.requireNonNull(spreadsheetCellClipboardKind, "spreadsheetCellClipboardKind");
        Objects.requireNonNull(context, "context");

        final MediaType mediaType = spreadsheetCellClipboardKind.contentTypeOrFail();
        final SpreadsheetCellRangeReference rangeReference = range.range();

        final SpreadsheetCellValueKind spreadsheetCellValueKind = SpreadsheetCellValueKind.valueOf(
            spreadsheetCellClipboardKind.name()
        );

        final JsonObject envelope = JsonNode.object()
            .set(
                MEDIA_TYPE_PROPERTY_NAME,
                mediaType.value()
            ).set(
                CELL_RANGE_PROPERTY_NAME,
                rangeReference.toStringMaybeStar()
            ).set(
                TEXT_PROPERTY_NAME,
                spreadsheetCellValueKind.marshall(
                    range,
                    context
                )
            );

        return ClipboardTextItem.EMPTY.setContentType(
            Optional.of(MEDIA_TYPE)
        ).setText(
            envelope.toString()
        );
    }

    /**
     * Because of clipboard API limitations text/plain is used even for JSON.
     */
    // @VisibleForTesting
    public final static MediaType MEDIA_TYPE = MediaType.TEXT_PLAIN;

    private final static JsonPropertyName MEDIA_TYPE_PROPERTY_NAME = JsonPropertyName.with("mediaType");

    private final static JsonPropertyName CELL_RANGE_PROPERTY_NAME = JsonPropertyName.with("cellRange");

    private final static JsonPropertyName TEXT_PROPERTY_NAME = JsonPropertyName.with("text");

    // @VisibleForTesting
    ClipboardTextItem(final Optional<MediaType> contentType,
                      final String text) {
        this.contentType = contentType;
        this.text = text;
    }

    // HasContentType...................................................................................................

    @Override
    public Optional<MediaType> contentType() {
        return this.contentType;
    }

    public ClipboardTextItem setContentType(final Optional<MediaType> contentType) {
        Objects.requireNonNull(contentType, "contentType");

        return this.contentType.equals(contentType) ?
            this :
            new ClipboardTextItem(
                contentType,
                this.text
            );
    }

    private final Optional<MediaType> contentType;

    // HasText.........................................................................................................

    @Override
    public String text() {
        return this.text;
    }

    public ClipboardTextItem setText(final String text) {
        Objects.requireNonNull(text, "text");

        return this.text.equals(text) ?
            this :
            new ClipboardTextItem(
                this.contentType,
                text
            );
    }

    private final String text;

    /**
     * Verifies the type and reads the values from the JSON payload. This is typically an intermediate step
     * before moving relative references in any formulas and then patching the target range.
     */
    public SpreadsheetCellRange toSpreadsheetCellRange(final AppContext context) {
        Objects.requireNonNull(context, "context");

        MEDIA_TYPE.requireContentType(
            this.contentType.orElse(null)
        );

        final JsonObject json;
        try {
            json = JsonNode.parse(this.text())
                .objectOrFail();
        } catch (final RuntimeException cause) {
            throw new IllegalArgumentException("Invalid json: " + cause.getMessage(), cause);
        }

        final SpreadsheetCellClipboardKind spreadsheetCellClipboardKind = SpreadsheetCellClipboardKind.fromMediaType(
            MediaType.parse(
                json.getOrFail(MEDIA_TYPE_PROPERTY_NAME)
                    .stringOrFail()
            )
        );

        final SpreadsheetCellRangeReference range = SpreadsheetSelection.parseCellRange(
            json.getOrFail(CELL_RANGE_PROPERTY_NAME)
                .stringOrFail()
        );

        return SpreadsheetCellValueKind.valueOf(spreadsheetCellClipboardKind.name())
            .unmarshall(
                json.getOrFail(TEXT_PROPERTY_NAME),
                context
            ).setRange(range);
    }

    // Object...........................................................................................................

    public int hashCode() {
        return Objects.hash(
            this.contentType,
            this.text
        );
    }

    public boolean equals(final Object other) {
        return this == other || other instanceof ClipboardTextItem && this.equals0((ClipboardTextItem) other);
    }

    private boolean equals0(final ClipboardTextItem other) {
        return this.contentType.equals(other.contentType) &&
            this.text.equals(other.text);
    }

    @Override
    public String toString() {
        return ToStringBuilder.empty()
            .value(this.contentType)
            .value(this.text)
            .build();
    }

    // TreePrintable....................................................................................................

    @Override
    public void printTree(final IndentingPrinter printer) {
        printer.println(this.getClass().getSimpleName());

        final MediaType contentType = this.contentType.orElse(null);

        if (null != contentType) {
            printer.indent();
            {
                printer.println(contentType.toString());
            }
        }

        printer.indent();
        {
            printer.println(this.text);
        }
        printer.outdent();

        if (null != contentType) {
            printer.outdent();
        }
    }
}
