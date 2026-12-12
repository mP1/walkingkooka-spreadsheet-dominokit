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
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.value.SpreadsheetCellReferenceToValueTypeMap;
import walkingkooka.spreadsheet.viewport.AnchoredSpreadsheetSelection;
import walkingkooka.text.cursor.TextCursor;
import walkingkooka.validation.ValueType;

import java.util.Map;
import java.util.Optional;

/**
 * This {@link HistoryToken} is used by to paste a {@link ValueType} for many cells over another range.
 * <pre>
 * /123/SpreadsheetName456/cell/A1/save/valueType/XYZ
 *
 * /spreadsheet-id/spreadsheet-name/cell/cell or cell-range or label/save/valueType/{@link ValueType} for each selected cell.
 * </pre>
 */
public final class SpreadsheetCellSaveValueTypeHistoryToken extends SpreadsheetCellSaveMapHistoryToken<Optional<ValueType>> {

    static SpreadsheetCellSaveValueTypeHistoryToken with(final SpreadsheetId spreadsheetId,
                                                         final SpreadsheetName spreadsheetName,
                                                         final AnchoredSpreadsheetSelection anchoredSelection,
                                                         final Map<SpreadsheetCellReference, Optional<ValueType>> value) {
        return new SpreadsheetCellSaveValueTypeHistoryToken(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            SpreadsheetCellReferenceToValueTypeMap.EMPTY.setMap(value)
        );
    }

    private SpreadsheetCellSaveValueTypeHistoryToken(final SpreadsheetId spreadsheetId,
                                                     final SpreadsheetName spreadsheetName,
                                                     final AnchoredSpreadsheetSelection anchoredSelection,
                                                     final SpreadsheetCellReferenceToValueTypeMap value) {
        super(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            value
        );
    }

    @Override //
    SpreadsheetCellSaveValueTypeHistoryToken replace(final SpreadsheetId spreadsheetId,
                                                     final SpreadsheetName spreadsheetName,
                                                     final AnchoredSpreadsheetSelection anchoredSelection,
                                                     final Map<SpreadsheetCellReference, Optional<ValueType>> value) {
        return new SpreadsheetCellSaveValueTypeHistoryToken(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            SpreadsheetCellReferenceToValueTypeMap.EMPTY.setMap(value)
        );
    }

    @Override
    SpreadsheetCellReferenceToValueTypeMap parseSaveValue(final TextCursor cursor) {
        return parseJson(
            cursor,
            SpreadsheetCellReferenceToValueTypeMap.class
        );
    }

    // HasUrlFragment...................................................................................................

    @Override
    UrlFragment urlFragmentSaveEntity() {
        return VALUE_TYPE;
    }

    // HistoryWatcher...................................................................................................

    @Override
    void onHistoryTokenChange0(final HistoryToken previous,
                               final AppContext context) {
        context.spreadsheetDeltaFetcher()
            .patchCellsValueType(
                this.spreadsheetId,
                this.anchoredSelection().selection(),
                this.value()
            );
        context.pushHistoryToken(previous);
    }
}
