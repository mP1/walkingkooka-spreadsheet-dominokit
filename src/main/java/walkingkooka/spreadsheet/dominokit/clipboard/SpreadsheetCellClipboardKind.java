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

import walkingkooka.collect.list.Lists;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.net.HasUrlFragment;
import walkingkooka.net.UrlFragment;
import walkingkooka.net.header.HasContentType;
import walkingkooka.net.header.MediaType;
import walkingkooka.predicate.Predicates;
import walkingkooka.spreadsheet.dominokit.fetcher.SpreadsheetDeltaFetcher;
import walkingkooka.spreadsheet.dominokit.history.SpreadsheetCellClipboardHistoryToken;
import walkingkooka.spreadsheet.dominokit.viewport.SpreadsheetViewportComponent;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.net.SpreadsheetMediaTypes;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetCellRange;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.text.CaseKind;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.provider.ValidatorSelector;

import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;


/**
 * Used to mark the type of the clipboard value in a {@link SpreadsheetCellClipboardHistoryToken}.
 * For the moment this only supports possible cell values from the {@link SpreadsheetViewportComponent},
 * which means the clipboard can only holds cells or components of a cell such as the formula text.
 */
public enum SpreadsheetCellClipboardKind implements HasContentType,
    HasUrlFragment {

    /**
     * The clipboard value is {@link SpreadsheetCell}.
     */
    CELL(
        SpreadsheetCell.class,
        SpreadsheetMediaTypes.JSON_CELL
        // returns the entire cell
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.postCells(
                id,
                range.range(),
                range.cells()
            );
        }
    },

    /**
     * The clipboard value is cells to {@link walkingkooka.datetime.DateTimeSymbols}.
     */
    CURRENCY(
        Currency.class,
        SpreadsheetMediaTypes.JSON_CURRENCY
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsCurrency(
                id,
                range.range(),
                toMap(
                    range,
                    SpreadsheetCell::currency
                )
            );
        }
    },

    /**
     * The clipboard value is cells to {@link CurrencyExchangeRaterSelector}.
     */
    CURRENCY_EXCHANGE_RATER(
        CurrencyExchangeRaterSelector.class,
        SpreadsheetMediaTypes.JSON_CURRENCY_EXCHANGE_RATER
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsCurrencyExchangeRater(
                id,
                range.range(),
                toMap(
                    range,
                    SpreadsheetCell::currencyExchangeRater
                )
            );
        }
    },

    /**
     * The clipboard value is cells to {@link walkingkooka.datetime.DateTimeSymbols}.
     */
    DATE_TIME_SYMBOLS(
        DateTimeSymbols.class,
        SpreadsheetMediaTypes.JSON_DATE_TIME_SYMBOLS
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsDateTimeSymbols(
                id,
                range.range(),
                toMap(
                    range,
                    SpreadsheetCell::dateTimeSymbols
                )
            );
        }
    },

    /**
     * The clipboard value is cells to {@link DecimalNumberSymbols}.
     */
    DECIMAL_NUMBER_SYMBOLS(
        DecimalNumberSymbols.class,
        SpreadsheetMediaTypes.JSON_DECIMAL_NUMBER_SYMBOLS
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsDecimalNumberSymbols(
                id,
                range.range(),
                toMap(
                    range,
                    SpreadsheetCell::decimalNumberSymbols
                )
            );
        }
    },

    /**
     * The clipboard value is cells to {@link SpreadsheetFormatterSelector}.
     */
    FORMATTER(
        SpreadsheetFormatterSelector.class,
        SpreadsheetMediaTypes.JSON_FORMATTER
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsFormatter(
                id,
                range.range(),
                toMap(
                    range,
                    SpreadsheetCell::formatter
                )
            );
        }
    },

    /**
     * The clipboard value is cells to {@link String formula text}.
     */
    FORMULA(
        SpreadsheetFormula.class,
        SpreadsheetMediaTypes.JSON_FORMULA
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsFormulaText(
                id,
                range.range(),
                toMap(
                    range,
                    (SpreadsheetCell cell) -> cell.formula().text()
                )
            );
        }
    },

    /**
     * The clipboard value is cells to {@link Locale}.
     */
    LOCALE(
        Locale.class,
        SpreadsheetMediaTypes.JSON_LOCALE
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsLocale(
                id,
                range.range(),
                toMap(
                    range,
                    SpreadsheetCell::locale
                )
            );
        }
    },


    /**
     * The clipboard value is a formatted text or output.
     */
    OUTPUT(
        TextNode.class,
        SpreadsheetMediaTypes.JSON_OUTPUT
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            throw new UnsupportedOperationException("Pasting OUTPUT not supported");
        }
    },

    /**
     * The clipboard value is a cells to {@link SpreadsheetParserSelector}.
     */
    PARSER(
        SpreadsheetParserSelector.class,
        SpreadsheetMediaTypes.JSON_PARSER
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsParser(
                id,
                range.range(),
                toMap(
                    range,
                    SpreadsheetCell::parser
                )
            );
        }
    },

    /**
     * The clipboard value is cells to {@link TextStyle}.
     */
    STYLE(
        TextStyle.class,
        SpreadsheetMediaTypes.JSON_STYLE
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsStyle(
                id,
                range.range(),
                toMap(
                    range,
                    SpreadsheetCell::style
                )
            );
        }
    },

    /**
     * The clipboard value is a cells to {@link ValidatorSelector}.
     */
    VALIDATOR(
        ValidatorSelector.class,
        SpreadsheetMediaTypes.JSON_VALIDATOR
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsValidator(
                id,
                range.range(),
                toMap(
                    range,
                    SpreadsheetCell::validator
                )
            );
        }
    },

    /**
     * The value entered or the result of the expression.
     */
    VALUE(
        Object.class,
        SpreadsheetMediaTypes.JSON_VALUE
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsValue(
                id,
                range.range(),
                toMap(
                    range,
                    (SpreadsheetCell cell) -> cell.formula()
                        .value()
                )
            );
        }
    },

    /**
     * The clipboard value is a formatted text.
     */
    VALUE_TYPE(
        ValueType.class,
        SpreadsheetMediaTypes.JSON_VALUE_TYPE
    ) {

        @Override
        public void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                      final SpreadsheetId id,
                                      final SpreadsheetCellRange range) {
            fetcher.patchCellsValueType(
                id,
                range.range(),
                toMap(
                    range,
                    (SpreadsheetCell cell) -> cell.formula()
                        .valueType()
                )
            );
        }
    };

    SpreadsheetCellClipboardKind(final Class<?> type,
                                 final MediaType mediaType) {
        this.mediaTypeClass = type;
        this.mediaType = mediaType;

        final String name = this.name();

        this.spreadsheetCellValueKind = SpreadsheetCellValueKind.valueOf(name);

        this.urlFragment = UrlFragment.parse(
            CaseKind.SNAKE.change(
                name,
                CaseKind.KEBAB
            )
        );

        this.predicate = name.equals("CELL") ?
            Predicates.always() :
            Predicate.isEqual(this);
    }

    /**
     * Extracts the cell or cell property selected by this {@link SpreadsheetCellClipboardKind}. Some values will be wrapped inside an {@link java.util.Optional}.
     * This will be used by the {@link walkingkooka.spreadsheet.dominokit.history.SpreadsheetCellClipboardCopyHistoryToken} and {@link walkingkooka.spreadsheet.dominokit.history.SpreadsheetCellClipboardCutHistoryToken}
     * to convert cells to the required value before they are serialized to the clipboard as text.
     */
    public Object cellValue(final SpreadsheetCell cell) {
        return this.spreadsheetCellValueKind.cellValue(cell);
    }

    private final SpreadsheetCellValueKind spreadsheetCellValueKind;

    /**
     * All {@link SpreadsheetCellClipboardKind} except for {@link #CELL} only match themselves while {@link #CELL} matches all enum values.
     * If the clipboard value is a {@link SpreadsheetCell} all PASTE menu items will be enabled, while other value types will only enable themselves,
     * eg if clipboard value is a {@link TextStyle} only PASTE STYLE will be enabled.
     */
    public Predicate<SpreadsheetCellClipboardKind> predicate() {
        return predicate;
    }

    private final Predicate<SpreadsheetCellClipboardKind> predicate;

    /**
     * Performs a PATCH using the given {@link SpreadsheetCellRange range}.
     */
    public abstract void saveOrUpdateCells(final SpreadsheetDeltaFetcher fetcher,
                                           final SpreadsheetId id,
                                           final SpreadsheetCellRange range);

    static <T> Map<SpreadsheetCellReference, T> toMap(final SpreadsheetCellRange range,
                                                      final Function<SpreadsheetCell, T> valueExtractor) {
        final Map<SpreadsheetCellReference, T> map = SpreadsheetSelectionMaps.cell();
        for (final SpreadsheetCell cell : range.cells()) {
            map.put(
                cell.reference(),
                valueExtractor.apply(cell)
            );
        }

        return map;
    }

    // HasContentType...................................................................................................

    @Override
    public Optional<MediaType> contentType() {
        return Optional.of(this.mediaType);
    }

    @Override
    public MediaType contentTypeOrFail() {
        return this.mediaType;
    }

    private final MediaType mediaType;

    /**
     * Getter that returns the class type for this {@link MediaType}. This can be used to unmarshall values from a clipboard,
     * when in JSON form.
     */
    public Class<?> mediaTypeClass() {
        return this.mediaTypeClass;
    }

    private final Class<?> mediaTypeClass;

    // HasUrlFragment...................................................................................................

    @Override
    public UrlFragment urlFragment() {
        return this.urlFragment;
    }

    private final transient UrlFragment urlFragment;

    /**
     * Parses the given {@link UrlFragment} component attempting to match the equivalent {@link SpreadsheetCellClipboardKind}.
     * This is used to turn a history token fragment into a {@link SpreadsheetCellClipboardHistoryToken} such as CUT | COPY | PASTE.
     */
    public static SpreadsheetCellClipboardKind parse(final String string) {
        Objects.requireNonNull(string, "string");

        return Arrays.stream(values())
            .filter(e -> e.urlFragment.value().equals(string))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Invalid SpreadsheetCellClipboardKind: " + CharSequences.quote(string)));
    }

    /**
     * Scans the current {@link MediaType} for the equivalent {@link SpreadsheetCellClipboardKind}. This is used
     * to determine the type of a json payload written to the clipboard.
     */
    public static SpreadsheetCellClipboardKind fromMediaType(final MediaType mediaType) {
        Objects.requireNonNull(mediaType, "mediaType");

        return Arrays.stream(values())
            .filter(e -> e.mediaType.equals(mediaType))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown MediaType: " + mediaType));
    }

    /**
     * Because {@link SpreadsheetCellClipboardKind#values} ordering is not guaranteed this getter is provided.
     */
    public static List<SpreadsheetCellClipboardKind> menuItemValues() {
        return VALUES;
    }

    private final static List<SpreadsheetCellClipboardKind> VALUES = Lists.of(
        CELL,
        FORMULA,
        CURRENCY,
        DATE_TIME_SYMBOLS,
        DECIMAL_NUMBER_SYMBOLS,
        FORMATTER,
        LOCALE,
        OUTPUT,
        PARSER,
        STYLE,
        VALIDATOR,
        VALUE,
        VALUE_TYPE
    );

    static {
        TextNode.text("Hello");
    }
}
