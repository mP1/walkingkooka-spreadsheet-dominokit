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

import org.junit.jupiter.api.Test;
import walkingkooka.collect.set.Sets;
import walkingkooka.color.Color;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.net.HasUrlFragmentTesting;
import walkingkooka.net.UrlFragment;
import walkingkooka.net.header.HasContentTypeTesting;
import walkingkooka.net.header.MediaType;
import walkingkooka.predicate.PredicateTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.format.pattern.SpreadsheetPattern;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.CharSequences;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.TextStylePropertyName;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.provider.ValidatorSelector;

import java.util.Arrays;
import java.util.Currency;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellClipboardKindTest implements PublicClassTesting<SpreadsheetCellClipboardKind>,
    HasContentTypeTesting,
    HasUrlFragmentTesting,
    ParseStringTesting<SpreadsheetCellClipboardKind>,
    PredicateTesting,
    HasSpreadsheetMetadataTesting,
    TreePrintableTesting {

    private final static CurrencyExchangeRaterSelector CURRENCY_EXCHANGE_RATER_SELECTOR = CurrencyExchangeRaterSelector.parse("currency-exchange-rater-123");

    private final static Optional<Object> VALUE = Optional.of("string111");

    private final static Optional<ValueType> VALUE_TYPE = Optional.of(ValueType.TEXT);

    private final static SpreadsheetCell CELL = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setText("=1+2")
                .setValueType(VALUE_TYPE)
                .setValue(VALUE)
        ).setCurrency(OPTIONAL_CURRENCY)
        .setCurrencyExchangeRater(
            Optional.of(CURRENCY_EXCHANGE_RATER_SELECTOR)
        ).setDateTimeSymbols(OPTIONAL_DATE_TIME_SYMBOLS)
        .setDecimalNumberSymbols(OPTIONAL_DECIMAL_NUMBER_SYMBOLS)
        .setFormatter(
            Optional.of(
                SpreadsheetFormatterSelector.parse("hello-formatter")
            )
        ).setLocale(OPTIONAL_LOCALE)
        .setParser(
            Optional.of(
                SpreadsheetPattern.parseNumberParsePattern("$0.00")
                    .spreadsheetParserSelector()
            )
        ).setStyle(
            TextStyle.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.BLACK
            )
        ).setValidator(
            Optional.of(
                ValidatorSelector.parse("validator-111")
            )
        ).setOutput(
            Optional.of(
                TextNode.text("*** OUTPUT ***")
            )
        );

    @Test
    public void testEnumOrderingMatchesSpreadsheetCellValueKind() {
        this.checkEquals(
            Arrays.stream(SpreadsheetCellValueKind.values())
                .map(Enum::name)
                .sorted()
                .collect(Collectors.joining(", ")),
            Arrays.stream(SpreadsheetCellClipboardKind.values())
                .map(Enum::name)
                .sorted()
                .collect(Collectors.joining(", "))
        );
    }

    // predicate........................................................................................................

    @Test
    public void testPredicateCell() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.CELL,
            SpreadsheetCellClipboardKind.values()
        );
    }

    @Test
    public void testPredicateCurrency() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY
        );
    }

    @Test
    public void testPredicateCurrencyExchangeRater() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY_EXCHANGE_RATER
        );
    }

    @Test
    public void testPredicateDateTimeSymbols() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testPredicateFormatter() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.FORMATTER
        );
    }
    
    @Test
    public void testPredicateFormula() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.FORMULA
        );
    }

    @Test
    public void testPredicateLocale() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.LOCALE
        );
    }

    @Test
    public void testPredicateOutput() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.OUTPUT
        );
    }

    @Test
    public void testPredicaterParser() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.PARSER
        );
    }

    @Test
    public void testPredicateStyle() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.STYLE
        );
    }

    @Test
    public void testPredicateValidator() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.VALIDATOR
        );
    }

    @Test
    public void testPredicateValue() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.VALUE
        );
    }

    @Test
    public void testPredicateValueType() {
        this.predicateAndCheck(
            SpreadsheetCellClipboardKind.VALUE_TYPE
        );
    }
    
    private void predicateAndCheck(final SpreadsheetCellClipboardKind kind) {
        this.predicateAndCheck(
            kind,
            kind
        );
    }

    private void predicateAndCheck(final SpreadsheetCellClipboardKind kind,
                                   final SpreadsheetCellClipboardKind... trueKinds) {
        this.predicateAndCheck(
            kind,
            Sets.of(trueKinds)
        );
    }

    private void predicateAndCheck(final SpreadsheetCellClipboardKind kind,
                                   final Set<SpreadsheetCellClipboardKind> trueKinds) {
        final Predicate<SpreadsheetCellClipboardKind> predicate = kind.predicate();

        for (final SpreadsheetCellClipboardKind possible : SpreadsheetCellClipboardKind.values()) {
            this.testAndCheck(
                predicate,
                possible,
                trueKinds.contains(possible)
            );
        }
    }

    // toValue..........................................................................................................

    @Test
    public void testCellValueWithCell() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.CELL,
            CELL,
            CELL
        );
    }

    @Test
    public void testCellValueWithCurrency() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY,
            CELL,
            CURRENCY
        );
    }

    @Test
    public void testCellValueWithCurrencyExchangeRater() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY_EXCHANGE_RATER,
            CELL,
            CURRENCY_EXCHANGE_RATER_SELECTOR
        );
    }

    @Test
    public void testCellValueWithDateTimeSymbol() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.DATE_TIME_SYMBOLS,
            CELL,
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testCellValueWithFormatter() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.FORMATTER,
            CELL,
            CELL.formatter()
                .orElse(null)
        );
    }

    @Test
    public void testCellValueWithFormatterEmpty() {
        final SpreadsheetCell cell = CELL.setFormatter(SpreadsheetCell.NO_FORMATTER);

        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.FORMATTER,
            cell,
            null
        );
    }

    @Test
    public void testCellValueWithFormula() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.FORMULA,
            CELL,
            SpreadsheetFormula.EMPTY.setText(
                CELL.formula()
                    .text()
            )
        );
    }

    @Test
    public void testCellValueWithFormulaEmptyFormula() {
        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY);

        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.FORMULA,
            cell,
            cell.formula()
        );
    }

    @Test
    public void testCellValueWithLocale() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.LOCALE,
            CELL,
            LOCALE
        );
    }
    
    @Test
    public void testCellValueWithOutput() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.OUTPUT,
            CELL,
            CELL.output()
                .orElse(null)
        );
    }

    @Test
    public void testCellValueWithOutputEmpty() {
        final SpreadsheetCell cell = CELL.setOutput(SpreadsheetCell.NO_OUTPUT);

        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.OUTPUT,
            cell,
            null
        );
    }

    @Test
    public void testCellValueWithParser() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.PARSER,
            CELL,
            CELL.parser()
                .orElse(null)
        );
    }

    @Test
    public void testCellValueWithParserEmpty() {
        final SpreadsheetCell cell = CELL.setParser(SpreadsheetCell.NO_PARSER);

        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.PARSER,
            cell,
            null
        );
    }

    @Test
    public void testCellValueWithStyle() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.STYLE,
            CELL,
            CELL.style()
        );
    }

    @Test
    public void testCellValueWithStyleEmpty() {
        final SpreadsheetCell cell = CELL.setStyle(TextStyle.EMPTY);

        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.STYLE,
            cell,
            cell.style()
        );
    }

    @Test
    public void testCellValueWithValidator() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.VALIDATOR,
            CELL,
            CELL.validator()
                .orElse(null)
        );
    }

    @Test
    public void testCellValueWithValidatorEmpty() {
        final SpreadsheetCell cell = CELL.setValidator(SpreadsheetCell.NO_VALIDATOR);

        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.VALIDATOR,
            cell,
            null
        );
    }

    @Test
    public void testCellValueWithValue() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.VALUE,
            CELL,
            VALUE.orElse(null)
        );
    }

    @Test
    public void testCellValueWithValueEmpty() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.VALUE,
            CELL.setFormula(
                CELL.formula()
                    .setValue(
                        Optional.empty()
                    )
            ),
            null
        );
    }

    @Test
    public void testCellValueWithWithValue() {
        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.VALUE,
            CELL,
            VALUE.orElse(null)
        );
    }

    @Test
    public void testCellValueWithWithValueTypeEmpty() {
        final SpreadsheetCell cell = CELL.setFormula(
            CELL.formula()
                .setValueType(SpreadsheetFormula.NO_VALUE_TYPE)
        );

        this.cellValueAndCheck(
            SpreadsheetCellClipboardKind.VALUE_TYPE,
            cell,
            null
        );
    }

    private void cellValueAndCheck(final SpreadsheetCellClipboardKind kind,
                                   final SpreadsheetCell cell,
                                   final Object expected) {
        this.checkNotEquals(
            Optional.class,
            null != expected ?
                expected.getClass() :
                null
        );

        final Object value = kind.cellValue(cell);

        this.checkNotEquals(
            Optional.class,
            null != value ?
                value.getClass() :
                null
        );

        this.checkEquals(
            expected,
            value,
            () -> kind + " toValue " + cell
        );

        final Object valueOrNull = value instanceof Optional ?
            Optional.class.cast(value).orElse(null) :
            value;
        final Class<?> type = kind.mediaTypeClass();
        this.checkEquals(
            null != valueOrNull,
            type.isInstance(valueOrNull),
            () -> kind + " toValue " + CharSequences.quoteIfChars(value) + " is not instanceof " + type.getName()
        );
    }

    // HasContentType...................................................................................................

    @Test
    public void testContentTypeWithCell() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.CELL,
            MediaType.parse("application/json+walkingkooka.spreadsheet.value.SpreadsheetCell")
        );
    }

    @Test
    public void testContentTypeWithCurrency() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY,
            MediaType.parse("application/json+java.util.Currency")
        );
    }

    @Test
    public void testContentTypeWithCurrencyExchangeRater() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY_EXCHANGE_RATER,
            MediaType.parse("application/json+walkingkooka.currency.provider.CurrencyExchangeRaterSelector")
        );
    }

    @Test
    public void testContentTypeWithDateTimeSymbols() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.DATE_TIME_SYMBOLS,
            MediaType.parse("application/json+walkingkooka.datetime.DateTimeSymbols")
        );
    }

    @Test
    public void testContentTypeWithDecimalNumberSymbols() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.DECIMAL_NUMBER_SYMBOLS,
            MediaType.parse("application/json+walkingkooka.math.DecimalNumberSymbols")
        );
    }

    @Test
    public void testContentTypeWithFormatter() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.FORMATTER,
            MediaType.parse("application/json+walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector")
        );
    }

    @Test
    public void testContentTypeWithFormula() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.FORMULA,
            MediaType.parse("application/json+walkingkooka.spreadsheet.formula.SpreadsheetFormula")
        );
    }

    @Test
    public void testContentTypeWithLocale() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.LOCALE,
            MediaType.parse("application/json+java.util.Locale")
        );
    }

    @Test
    public void testContentTypeWithOutput() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.OUTPUT,
            MediaType.parse("application/json+walkingkooka.tree.text.TextNode")
        );
    }

    @Test
    public void testContentTypeWithParser() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.PARSER,
            MediaType.parse("application/json+walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector")
        );
    }

    @Test
    public void testContentTypeWithStyle() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.STYLE,
            MediaType.parse("application/json+walkingkooka.tree.text.TextStyle")
        );
    }

    @Test
    public void testContentTypeWithValidator() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.VALIDATOR,
            MediaType.parse("application/json+walkingkooka.validation.provider.ValidatorSelector")
        );
    }

    @Test
    public void testContentTypeWithValue() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.VALUE,
            MediaType.parse("application/json+java.lang.Object")
        );
    }

    @Test
    public void testContentTypeWithValueType() {
        this.contentTypeAndCheck(
            SpreadsheetCellClipboardKind.VALUE_TYPE,
            MediaType.parse("application/json+walkingkooka.validation.ValueType")
        );
    }

    // mediaTypeClass...................................................................................................

    @Test
    public void testMediaTypeClassWithCell() {
        this.mediaTypeClassAndCheck(
            SpreadsheetCellClipboardKind.CELL,
            SpreadsheetCell.class
        );
    }

    @Test
    public void testMediaTypeClassWithFormula() {
        this.mediaTypeClassAndCheck(
            SpreadsheetCellClipboardKind.FORMULA,
            SpreadsheetFormula.class
        );
    }

    @Test
    public void testMediaTypeClassWithCurrency() {
        this.mediaTypeClassAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY,
            Currency.class
        );
    }

    @Test
    public void testMediaTypeClassWithCurrencyExchangeRaterSelector() {
        this.mediaTypeClassAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY_EXCHANGE_RATER,
            CurrencyExchangeRaterSelector.class
        );
    }

    @Test
    public void testMediaTypeClassWithDateTimeSymbols() {
        this.mediaTypeClassAndCheck(
            SpreadsheetCellClipboardKind.DATE_TIME_SYMBOLS,
            DateTimeSymbols.class
        );
    }

    @Test
    public void testMediaTypeClassWithStyle() {
        this.mediaTypeClassAndCheck(
            SpreadsheetCellClipboardKind.STYLE,
            TextStyle.class
        );
    }

    private void mediaTypeClassAndCheck(final SpreadsheetCellClipboardKind kind,
                                        final Class<?> type) {
        this.checkEquals(
            type,
            kind.mediaTypeClass()
        );
    }

    // parse............................................................................................................

    @Test
    public void testParseWithCell() {
        this.parseStringAndCheck(
            "cell",
            SpreadsheetCellClipboardKind.CELL
        );
    }

    @Test
    public void testParseWithWithCurrency() {
        this.parseStringAndCheck(
            "currency",
            SpreadsheetCellClipboardKind.CURRENCY
        );
    }

    @Test
    public void testParseWithWithDateTimeSymbols() {
        this.parseStringAndCheck(
            "date-time-symbols",
            SpreadsheetCellClipboardKind.DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testParseWithFormula() {
        this.parseStringAndCheck(
            "formula",
            SpreadsheetCellClipboardKind.FORMULA
        );
    }

    @Override //
    public SpreadsheetCellClipboardKind parseString(final String string) {
        return SpreadsheetCellClipboardKind.parse(string);
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragmentWithCell() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.CELL,
            UrlFragment.with("cell")
        );
    }

    @Test
    public void testUrlFragmentWithCurrency() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY,
            UrlFragment.with("currency")
        );
    }

    @Test
    public void testUrlFragmentWithCurrencyExchangeRaterSelector() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY_EXCHANGE_RATER,
            UrlFragment.with("currency-exchange-rater")
        );
    }

    @Test
    public void testUrlFragmentWithDateTimeSymbols() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.DATE_TIME_SYMBOLS,
            UrlFragment.with("date-time-symbols")
        );
    }

    @Test
    public void testUrlFragmentWithDecimalNumberSymbols() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.DECIMAL_NUMBER_SYMBOLS,
            UrlFragment.with("decimal-number-symbols")
        );
    }

    @Test
    public void testUrlFragmentWithFormatter() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.FORMATTER,
            UrlFragment.with("formatter")
        );
    }

    @Test
    public void testUrlFragmentWithFormula() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.FORMULA,
            UrlFragment.with("formula")
        );
    }

    @Test
    public void testUrlFragmentWithLocale() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.LOCALE,
            UrlFragment.with("locale")
        );
    }

    @Test
    public void testUrlFragmentWithParser() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.PARSER,
            UrlFragment.with("parser")
        );
    }

    @Test
    public void testUrlFragmentWithStyle() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.STYLE,
            UrlFragment.with("style")
        );
    }

    @Test
    public void testUrlFragmentWithValidator() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.VALIDATOR,
            UrlFragment.with("validator")
        );
    }

    @Test
    public void testUrlFragmentWithValue() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.VALUE,
            UrlFragment.with("value")
        );
    }

    @Test
    public void testUrlFragmentWithValueType() {
        this.urlFragmentAndCheck(
            SpreadsheetCellClipboardKind.VALUE_TYPE,
            UrlFragment.with("value-type")
        );
    }

    // fromMediaType....................................................................................................

    @Test
    public void testFromMediaTypeWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellClipboardKind.fromMediaType(null)
        );
    }

    @Test
    public void testFromMediaTypeWithUnknownFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetCellClipboardKind.fromMediaType(MediaType.TEXT_PLAIN)
        );
    }

    @Test
    public void testFromMediaTypeWithCell() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.CELL.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.CELL
        );
    }

    @Test
    public void testFromMediaTypeWithCurrency() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.CURRENCY.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.CURRENCY
        );
    }

    @Test
    public void testFromMediaTypeWithDateTimeSymbols() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.DATE_TIME_SYMBOLS.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testFromMediaTypeWithDecimalNumberSymbols() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.DECIMAL_NUMBER_SYMBOLS.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testFromMediaTypeWithFormatter() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.FORMATTER.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.FORMATTER
        );
    }

    @Test
    public void testFromMediaTypeWithFormula() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.FORMULA.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.FORMULA
        );
    }

    @Test
    public void testFromMediaTypeWithLocale() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.LOCALE.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.LOCALE
        );
    }

    @Test
    public void testFromMediaTypeWithOutput() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.OUTPUT.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.OUTPUT
        );
    }

    @Test
    public void testFromMediaTypeWithParser() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.PARSER.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.PARSER
        );
    }

    @Test
    public void testFromMediaTypeWithValue() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.VALUE.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.VALUE
        );
    }
    
    @Test
    public void testFromMediaTypeWithValueType() {
        this.fromMediaTypeAndCheck(
            SpreadsheetCellClipboardKind.VALUE_TYPE.contentTypeOrFail(),
            SpreadsheetCellClipboardKind.VALUE_TYPE
        );
    }

    @Test
    public void testFromMediaTypeWithAllValues() {
        for (final SpreadsheetCellClipboardKind kind : SpreadsheetCellClipboardKind.values()) {
            this.fromMediaTypeAndCheck(
                kind.contentTypeOrFail(),
                kind
            );
        }
    }

    private void fromMediaTypeAndCheck(final MediaType mediaType,
                                       final SpreadsheetCellClipboardKind expected) {
        this.checkEquals(
            expected,
            SpreadsheetCellClipboardKind.fromMediaType(mediaType),
            () -> "fromMediaType " + mediaType
        );
    }

    // Class............................................................................................................

    @Override
    public Class<SpreadsheetCellClipboardKind> type() {
        return SpreadsheetCellClipboardKind.class;
    }
}
