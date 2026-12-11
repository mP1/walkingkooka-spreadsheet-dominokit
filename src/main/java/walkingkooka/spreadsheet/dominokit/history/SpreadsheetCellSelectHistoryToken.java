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

package walkingkooka.spreadsheet.dominokit.history;

import walkingkooka.net.UrlFragment;
import walkingkooka.spreadsheet.dominokit.AppContext;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetName;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToCurrencyMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToDateTimeSymbolsMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToDecimalNumberSymbolsMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToLocaleMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetFormulaMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetParserSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToTextStyleMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToValidatorSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToValueTypeMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellSet;
import walkingkooka.spreadsheet.viewport.AnchoredSpreadsheetSelection;
import walkingkooka.text.cursor.TextCursor;

/**
 * This token selects one or more cells for viewing or editing.
 * <pre>
 * /123/SpreadsheetName456/cell/A1/
 * /123/SpreadsheetName456/cell/B2:C3
 * /123/SpreadsheetName456/cell/Label123
 *
 * /spreadsheet-id/spreadsheet-name/cell/cell-or-cell-range-or-label
 * </pre>
 */
public final class SpreadsheetCellSelectHistoryToken extends SpreadsheetCellHistoryToken {

    static SpreadsheetCellSelectHistoryToken with(final SpreadsheetId spreadsheetId,
                                                  final SpreadsheetName spreadsheetName,
                                                  final AnchoredSpreadsheetSelection anchoredSelection) {
        return new SpreadsheetCellSelectHistoryToken(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection
        );
    }

    private SpreadsheetCellSelectHistoryToken(final SpreadsheetId spreadsheetId,
                                              final SpreadsheetName spreadsheetName,
                                              final AnchoredSpreadsheetSelection anchoredSelection) {
        super(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection
        );
    }

    @Override
    UrlFragment cellUrlFragment() {
        return SELECT;
    }

    @Override
    public HistoryToken clearAction() {
        return this.selectionSelect();
    }

    @Override //
    HistoryToken replaceSpreadsheetIdSpreadsheetNameAnchoredSelection(final SpreadsheetId spreadsheetId,
                                                                      final SpreadsheetName spreadsheetName,
                                                                      final AnchoredSpreadsheetSelection anchoredSelection) {
        return selection(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection
        );
    }

    @Override
    public void onHistoryTokenChange0(final HistoryToken previous,
                                      final AppContext context) {
        // SpreadsheetViewportComponent will give focus to cell
    }

    /**
     * Handles parsing /cell/save tokens.
     */
    HistoryToken parseCellSave(final TextCursor cursor) {
        final String component = parseComponentOrEmpty(cursor);

        final HistoryToken result;

        // there will be more such as cell/pattern-formatter/pattern-parse/style
        switch (component) {
            case CELL_STRING:
                result = cellSaveCell(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    parseJson(
                        cursor,
                        SpreadsheetCellSet.class
                    )
                );
                break;
            case CURRENCY_STRING:
                result = cellSaveCurrency(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToCurrencyMap.class
                    )
                );
                break;
            case CURRENCY_EXCHANGE_RATER_STRING:
                result = cellSaveCurrencyExchangeRater(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.class
                    )
                );
                break;
            case DATE_TIME_SYMBOLS_STRING:
                result = cellSaveDateTimeSymbols(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToDateTimeSymbolsMap.class
                    )
                );
                break;
            case DECIMAL_NUMBER_SYMBOLS_STRING:
                result = cellSaveDecimalNumberSymbols(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToDecimalNumberSymbolsMap.class
                    )
                );
                break;
            case FORMATTER_STRING:
                result = cellSaveFormatter(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.class
                    )
                );
                break;
            case FORMULA_STRING:
                result = cellSaveFormulaText(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToSpreadsheetFormulaMap.class
                    )
                );
                break;
            case LOCALE_STRING:
                result = cellSaveLocale(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToLocaleMap.class
                    )
                );
                break;
            case PARSER_STRING:
                result = cellSaveParser(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.class
                    )
                );
                break;
            case STYLE_STRING:
                result = cellSaveStyle(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToTextStyleMap.class
                    )
                );
                break;
            case VALIDATOR_STRING:
                result = cellSaveValidator(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToValidatorSelectorMap.class
                    )
                );
                break;
            case VALUE_TYPE_STRING:
                result = cellSaveValueType(
                    this.spreadsheetId,
                    this.spreadsheetName,
                    this.anchoredSelection(),
                    SpreadsheetCellSaveHistoryToken.parseJson(
                        cursor,
                        SpreadsheetCellReferenceToValueTypeMap.class
                    )
                );
                break;
            default:
                cursor.end();
                result = this; // ignore
                break;
        }

        return result;
    }

    // HistoryTokenVisitor..............................................................................................

    @Override
    void accept(final HistoryTokenVisitor visitor) {
        visitor.visitCellSelect(
            this.spreadsheetId,
            this.spreadsheetName,
            this.anchoredSelection
        );
    }
}
