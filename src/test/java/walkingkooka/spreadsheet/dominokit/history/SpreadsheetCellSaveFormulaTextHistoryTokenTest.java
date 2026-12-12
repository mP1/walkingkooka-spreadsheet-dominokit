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

import org.junit.jupiter.api.Test;
import walkingkooka.collect.map.Maps;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetName;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.SpreadsheetCellReferenceToSpreadsheetFormulaMap;
import walkingkooka.spreadsheet.viewport.AnchoredSpreadsheetSelection;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellSaveFormulaTextHistoryTokenTest extends SpreadsheetCellSaveMapHistoryTokenTestCase<SpreadsheetCellSaveFormulaTextHistoryToken> {

    @Test
    public void testWithSaveFormulasOutsideRangeFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetCellSaveFormulaTextHistoryToken.with(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                SpreadsheetSelection.A1.setDefaultAnchor(),
                Maps.of(
                    SpreadsheetSelection.parseCell("A2"),
                    SpreadsheetFormula.EMPTY.setText("=1+2")
                )
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Save value includes cells A2 outside A1"
        );
    }

    @Test
    public void testWithSaveFormulasOutsideRangeFails2() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetCellSaveFormulaTextHistoryToken.with(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                SpreadsheetSelection.parseCellRange("A2:A3").setDefaultAnchor(),
                Maps.of(
                    SpreadsheetSelection.A1,
                    SpreadsheetFormula.EMPTY.setText("=1"),
                    SpreadsheetSelection.parseCell("A3"),
                    SpreadsheetFormula.EMPTY.setText("=33"),
                    SpreadsheetSelection.parseCell("A4"),
                    SpreadsheetFormula.EMPTY.setText("=444")
                )
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Save value includes cells A1, A4 outside A2:A3"
        );
    }

    // parse............................................................................................................

    @Test
    public void testParseNoCellsFails() {
        this.parseAndCheck(
            "/123/SpreadsheetName456/cell/A1/save/formula",
            SpreadsheetCellSelectHistoryToken.with(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                SpreadsheetSelection.A1.setDefaultAnchor()
            )
        );
    }

    @Test
    public void testParseOneCell() {
        this.parseAndCheck(
            "/123/SpreadsheetName456/cell/A1/save/formula/{\"A1\":\"=1\"}",
            SpreadsheetCellSaveFormulaTextHistoryToken.with(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                SpreadsheetSelection.A1.setDefaultAnchor(),
                Maps.of(
                    SpreadsheetSelection.A1,
                    SpreadsheetFormula.EMPTY.setText("=1")
                )
            )
        );
    }

    @Test
    public void testParseSeveralCells() {
        this.parseAndCheck(
            "/123/SpreadsheetName456/cell/A1:A2/save/formula/{\"A1\":\"=1\",\"A2\":\"=2\"}",
            SpreadsheetCellSaveFormulaTextHistoryToken.with(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                SpreadsheetSelection.parseCellRange("A1:A2")
                    .setDefaultAnchor(),
                Maps.of(
                    SpreadsheetSelection.A1,
                    SpreadsheetFormula.EMPTY.setText("=1"),
                    SpreadsheetSelection.parseCell("A2"),
                    SpreadsheetFormula.EMPTY.setText("=2")
                )
            )
        );
    }

    @Test
    public void testUrlFragment() {
        final Map<SpreadsheetCellReference, SpreadsheetFormula> cellToFormula = Maps.of(
            SpreadsheetSelection.A1,
            SpreadsheetFormula.EMPTY.setText("'ABC")
        );
        this.urlFragmentAndCheck(
            SpreadsheetCellSaveFormulaTextHistoryToken.with(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                SELECTION,
                cellToFormula
            ),
            "/123/SpreadsheetName456/cell/A1/save/formula/" + marshallMap(cellToFormula)
        );
    }

    @Test
    public void testUrlFragment2() {
        final Map<SpreadsheetCellReference, SpreadsheetFormula> cellToFormula = Maps.of(
            SpreadsheetSelection.A1,
            SpreadsheetFormula.EMPTY.setText("=1+2")
        );

        this.urlFragmentAndCheck(
            SpreadsheetCellSaveFormulaTextHistoryToken.with(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                SELECTION,
                cellToFormula
            ),
            "/123/SpreadsheetName456/cell/A1/save/formula/" + marshallMap(cellToFormula)
        );
    }

    @Test
    public void testUrlFragmentWithMultipleCells() {
        final Map<SpreadsheetCellReference, SpreadsheetFormula> cellToFormulaText = Maps.of(
            SpreadsheetSelection.A1,
            SpreadsheetFormula.EMPTY.setText("=1"),
            SpreadsheetSelection.parseCell("A2"),
            SpreadsheetFormula.EMPTY.setText("=22"),
            SpreadsheetSelection.parseCell("A3"),
            SpreadsheetFormula.EMPTY.setText("=333")
        );

        this.urlFragmentAndCheck(
            SpreadsheetCellSaveFormulaTextHistoryToken.with(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                SpreadsheetSelection.parseCellRange("A1:A3")
                    .setDefaultAnchor(),
                cellToFormulaText
            ),
            "/123/SpreadsheetName456/cell/A1:A3/bottom-right/save/formula/" + marshallMap(cellToFormulaText)
        );
    }

    private static String marshallMap(final Map<SpreadsheetCellReference, SpreadsheetFormula> map) {
        return marshall(
            SpreadsheetCellReferenceToSpreadsheetFormulaMap.EMPTY.setMap(map)
        );
    }

    // setSaveValue.....................................................................................................

    @Test
    public void testSetSaveValueWithDifferentFormula() {
        final SpreadsheetCellReferenceToSpreadsheetFormulaMap value = SpreadsheetCellReferenceToSpreadsheetFormulaMap.EMPTY.setMap(
            Maps.of(
                CELL,
                SpreadsheetFormula.EMPTY.setText("different")
            )
        );

        this.setSaveValueAndCheck(
            this.createHistoryToken(),
            Optional.of(value),
            HistoryToken.cellSaveFormulaText(
                SPREADSHEET_ID,
                SPREADSHEET_NAME,
                SELECTION,
                value
            )
        );
    }

    @Override
    SpreadsheetCellSaveFormulaTextHistoryToken createHistoryToken(final SpreadsheetId id,
                                                                  final SpreadsheetName name,
                                                                  final AnchoredSpreadsheetSelection anchoredSelection) {
        return SpreadsheetCellSaveFormulaTextHistoryToken.with(
            id,
            name,
            anchoredSelection,
            Maps.of(
                SpreadsheetSelection.A1,
                SpreadsheetFormula.EMPTY.setText("=1+2")
            )
        );
    }

    @Override
    public Class<SpreadsheetCellSaveFormulaTextHistoryToken> type() {
        return SpreadsheetCellSaveFormulaTextHistoryToken.class;
    }
}
