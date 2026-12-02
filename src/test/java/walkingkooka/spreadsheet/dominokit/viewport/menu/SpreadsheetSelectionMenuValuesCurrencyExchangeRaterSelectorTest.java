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

package walkingkooka.spreadsheet.dominokit.viewport.menu;

import org.dominokit.domino.ui.menu.Menu;
import org.junit.jupiter.api.Test;
import walkingkooka.collect.list.Lists;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.spreadsheet.dominokit.contextmenu.SpreadsheetContextMenu;
import walkingkooka.spreadsheet.dominokit.contextmenu.SpreadsheetContextMenuFactory;
import walkingkooka.spreadsheet.dominokit.history.HistoryToken;
import walkingkooka.spreadsheet.dominokit.history.SpreadsheetCellCurrencySelectHistoryToken;
import walkingkooka.spreadsheet.dominokit.history.SpreadsheetCellHistoryToken;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.SpreadsheetCell;

import java.util.List;
import java.util.Optional;

public final class SpreadsheetSelectionMenuValuesCurrencyExchangeRaterSelectorTest extends SpreadsheetSelectionMenuValuesTestCase<SpreadsheetSelectionMenuValuesCurrencyExchangeRaterSelector, CurrencyExchangeRaterSelector> {

    @Test
    public void testBuild() {
        this.buildAndCheck(
            HistoryToken.cellCurrencyExchangeRaterSelect(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                CELL
            ),
            Lists.empty(), // recentCurrencyExchangeRaterSelector
            Optional.empty(), // summary
            "\"Cell A1 Menu\" id=Cell-MenuId\n" +
                "  \"Currency Exchange Rater\" id=test-CurrencyExchangeRater-SubMenu\n" +
                "    (mdi-close) \"Clear...\" [/123/SpreadsheetName456/cell/A1/currencyExchangeRater/save/] id=test-CurrencyExchangeRater-clear-MenuItem\n" +
                "    -----\n" +
                "    \"Edit...\" [/123/SpreadsheetName456/cell/A1/currencyExchangeRater] id=test-CurrencyExchangeRater-edit-MenuItem\n"
        );
    }

    @Test
    public void testBuildWithSpreadsheetCellFormulaHistoryToken() {
        this.buildAndCheck(
            HistoryToken.cellFormula(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                CELL
            ).currency()
                .cast(SpreadsheetCellCurrencySelectHistoryToken.class),
            Lists.empty(), // recentCurrencyExchangeRaterSelector
            Optional.empty(), // summary
            "\"Cell A1 Menu\" id=Cell-MenuId\n" +
                "  \"Currency Exchange Rater\" id=test-CurrencyExchangeRater-SubMenu\n" +
                "    (mdi-close) \"Clear...\" [/123/SpreadsheetName456/cell/A1/currency/save/] id=test-CurrencyExchangeRater-clear-MenuItem\n" +
                "    -----\n" +
                "    \"Edit...\" [/123/SpreadsheetName456/cell/A1/currency] id=test-CurrencyExchangeRater-edit-MenuItem\n"
        );
    }

    @Test
    public void testBuildWithChecked() {
        this.buildAndCheck(
            HistoryToken.cellCurrencyExchangeRaterSelect(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                CELL
            ),
            Lists.empty(), // recentCurrencyExchangeRaterSelector
            Optional.of(
                SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                    .setCurrencyExchangeRater(OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR)
            ),
            "\"Cell A1 Menu\" id=Cell-MenuId\n" +
                "  \"Currency Exchange Rater\" id=test-CurrencyExchangeRater-SubMenu\n" +
                "    (mdi-close) \"Clear...\" [/123/SpreadsheetName456/cell/A1/currencyExchangeRater/save/] id=test-CurrencyExchangeRater-clear-MenuItem\n" +
                "    -----\n" +
                "    \"Edit...\" [/123/SpreadsheetName456/cell/A1/currencyExchangeRater] id=test-CurrencyExchangeRater-edit-MenuItem\n"
        );
    }

    @Test
    public void testBuildWithRecentCurrencies() {
        this.buildAndCheck(
            HistoryToken.cellCurrencyExchangeRaterSelect(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                CELL
            ),
            Lists.of(
                CURRENCY_EXCHANGE_RATER_SELECTOR,
                DIFFERENT_CURRENCY_EXCHANGE_RATER_SELECTOR
            ), // recentCurrencyExchangeRaterSelector
            Optional.empty(),
            "\"Cell A1 Menu\" id=Cell-MenuId\n" +
                "  \"Currency Exchange Rater\" id=test-CurrencyExchangeRater-SubMenu\n" +
                "    (mdi-close) \"Clear...\" [/123/SpreadsheetName456/cell/A1/currencyExchangeRater/save/] id=test-CurrencyExchangeRater-clear-MenuItem\n" +
                "    -----\n" +
                "    \"Edit...\" [/123/SpreadsheetName456/cell/A1/currencyExchangeRater] id=test-CurrencyExchangeRater-edit-MenuItem\n" +
                "    -----\n" +
                "    \"test-currency-exchange-rater-111\" [/123/SpreadsheetName456/cell/A1/currencyExchangeRater/save/test-currency-exchange-rater-111] id=test-CurrencyExchangeRater-recent-0-MenuItem\n" +
                "    \"test-different-currency-exchange-rater-222\" [/123/SpreadsheetName456/cell/A1/currencyExchangeRater/save/test-different-currency-exchange-rater-222] id=test-CurrencyExchangeRater-recent-1-MenuItem\n"
        );
    }

    private void buildAndCheck(final SpreadsheetCellHistoryToken historyToken,
                               final List<CurrencyExchangeRaterSelector> recentCurrencyExchangeRaterSelectors,
                               final Optional<SpreadsheetCell> summary,
                               final String expected) {
        final SpreadsheetSelectionMenuContext context = this.context(
            historyToken,
            recentCurrencyExchangeRaterSelectors,
            summary
        );

        final SpreadsheetContextMenu menu = SpreadsheetContextMenuFactory.with(
            Menu.create(
                "Cell-MenuId",
                "Cell A1 Menu",
                Optional.empty(), // no icon
                Optional.empty() // no badge
            ),
            context
        );

        SpreadsheetSelectionMenuValuesCurrencyExchangeRaterSelector.with(
            historyToken,
            menu,
            context
        ).build();

        this.treePrintAndCheck(
            menu,
            expected
        );
    }

    private SpreadsheetSelectionMenuContext context(final HistoryToken historyToken,
                                                    final List<CurrencyExchangeRaterSelector> recentCurrencyExchangeRaterSelectors,
                                                    final Optional<SpreadsheetCell> summary) {
        return new FakeSpreadsheetSelectionMenuContext() {

            @Override
            public HistoryToken historyToken() {
                return historyToken;
            }

            @Override
            public String idPrefix() {
                return "test-";
            }

            @Override
            public List<CurrencyExchangeRaterSelector> recentCurrencyExchangeRaterSelectors() {
                return recentCurrencyExchangeRaterSelectors;
            }

            @Override
            public Optional<SpreadsheetCell> selectionSummary() {
                return summary;
            }
        };
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetSelectionMenuValuesCurrencyExchangeRaterSelector> type() {
        return SpreadsheetSelectionMenuValuesCurrencyExchangeRaterSelector.class;
    }
}
