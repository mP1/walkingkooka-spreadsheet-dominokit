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
import walkingkooka.spreadsheet.dominokit.clipboard.ClipboardContextWriteWatchers;
import walkingkooka.spreadsheet.dominokit.clipboard.ClipboardTextItem;
import walkingkooka.spreadsheet.dominokit.clipboard.SpreadsheetCellClipboardKind;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetName;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.spreadsheet.viewport.AnchoredSpreadsheetSelection;

/**
 * A {@link HistoryToken} that represents a COPY to the clipboard of a cell or cell range in part of whole.
 * <pre>
 * /123/SpreadsheetName456/cell/A1/copy/cell
 * /spreadsheet-id/spreadsheet-name/cell/selected-cell-or-cell-range-or-label/copy/SpreadsheetCellValueKind
 * </pre>
 */
public final class SpreadsheetCellClipboardCopyHistoryToken extends SpreadsheetCellClipboardHistoryToken {

    static SpreadsheetCellClipboardCopyHistoryToken with(final SpreadsheetId spreadsheetId,
                                                         final SpreadsheetName spreadsheetName,
                                                         final AnchoredSpreadsheetSelection anchoredSelection,
                                                         final SpreadsheetCellValueKind spreadsheetCellValueKind) {
        return new SpreadsheetCellClipboardCopyHistoryToken(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            spreadsheetCellValueKind
        );
    }

    private SpreadsheetCellClipboardCopyHistoryToken(final SpreadsheetId spreadsheetId,
                                                     final SpreadsheetName spreadsheetName,
                                                     final AnchoredSpreadsheetSelection anchoredSelection,
                                                     final SpreadsheetCellValueKind spreadsheetCellValueKind) {
        super(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            spreadsheetCellValueKind
        );
    }

    @Override //
    HistoryToken replaceSpreadsheetIdSpreadsheetNameAnchoredSelection(final SpreadsheetId spreadsheetId,
                                                                      final SpreadsheetName spreadsheetName,
                                                                      final AnchoredSpreadsheetSelection anchoredSelection) {
        return new SpreadsheetCellClipboardCopyHistoryToken(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            this.spreadsheetCellValueKind()
        );
    }

    @Override //
    UrlFragment clipboardUrlFragment() {
        return COPY;
    }

    @Override
    void onHistoryTokenChangeClipboard(final AppContext context) {
        final SpreadsheetCellValueKind kind = this.spreadsheetCellValueKind();
        final SpreadsheetCellRangeReference range = context.spreadsheetViewportCache()
            .resolveIfLabelOrFail(
                this.anchoredSelection()
                    .selection()
            ).toCellRange();

        final ClipboardTextItem clipboardTextItem = ClipboardTextItem.toJson(
            context.spreadsheetViewportCache()
                .cellRange(range),
            SpreadsheetCellClipboardKind.valueOf(
                kind.name()
            ),
            context
        );

        context.writeClipboardItem(
            clipboardTextItem,
            ClipboardContextWriteWatchers.logging(
                clipboardTextItem,
                context
            )
        );
    }

    // HistoryTokenVisitor..............................................................................................

    @Override
    void accept(final HistoryTokenVisitor visitor) {
        visitor.visitCellClipboardCopy(
            this.spreadsheetId,
            this.spreadsheetName,
            this.anchoredSelection,
            this.spreadsheetCellValueKind()
        );
    }
}
