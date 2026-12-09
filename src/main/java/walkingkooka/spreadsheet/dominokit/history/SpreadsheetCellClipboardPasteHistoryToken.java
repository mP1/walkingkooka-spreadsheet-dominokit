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
import walkingkooka.predicate.Predicates;
import walkingkooka.spreadsheet.dominokit.AppContext;
import walkingkooka.spreadsheet.dominokit.clipboard.ClipboardContextReadWatcher;
import walkingkooka.spreadsheet.dominokit.clipboard.ClipboardTextItem;
import walkingkooka.spreadsheet.dominokit.clipboard.SpreadsheetCellClipboardKind;
import walkingkooka.spreadsheet.dominokit.fetcher.SpreadsheetDeltaFetcher;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetName;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.spreadsheet.viewport.AnchoredSpreadsheetSelection;

import java.util.List;

/**
 * A {@link HistoryToken} that represents a PASTE from the clipboard over a cell or cell range. The paste operation
 * may replace the entire contents of each cell or just the formula or style. {@link SpreadsheetCellValueKind}.
 * <pre>
 * /123/SpreadsheetName456/cell/A1/paste/cell
 * /spreadsheet-id/spreadsheet-name/cell/selected-cell-or-cell-range-or-label/paste/SpreadsheetCellValueKind
 * </pre>
 */
public final class SpreadsheetCellClipboardPasteHistoryToken extends SpreadsheetCellClipboardHistoryToken {

    static SpreadsheetCellClipboardPasteHistoryToken with(final SpreadsheetId spreadsheetId,
                                                          final SpreadsheetName spreadsheetName,
                                                          final AnchoredSpreadsheetSelection anchoredSelection,
                                                          final SpreadsheetCellValueKind SpreadsheetCellValueKind) {
        return new SpreadsheetCellClipboardPasteHistoryToken(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            SpreadsheetCellValueKind
        );
    }

    private SpreadsheetCellClipboardPasteHistoryToken(final SpreadsheetId spreadsheetId,
                                                      final SpreadsheetName spreadsheetName,
                                                      final AnchoredSpreadsheetSelection anchoredSelection,
                                                      final SpreadsheetCellValueKind SpreadsheetCellValueKind) {
        super(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            SpreadsheetCellValueKind
        );
    }

    @Override //
    HistoryToken replaceSpreadsheetIdSpreadsheetNameAnchoredSelection(final SpreadsheetId spreadsheetId,
                                                                      final SpreadsheetName spreadsheetName,
                                                                      final AnchoredSpreadsheetSelection anchoredSelection) {
        return new SpreadsheetCellClipboardPasteHistoryToken(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            this.spreadsheetCellValueKind()
        );
    }

    @Override //
    UrlFragment clipboardUrlFragment() {
        return PASTE;
    }

    @Override
    void onHistoryTokenChangeClipboard(final AppContext context) {
        final SpreadsheetCellRangeReference cellRange = context.spreadsheetViewportCache()
            .resolveIfLabelOrFail(
                SpreadsheetCellClipboardPasteHistoryToken.this.anchoredSelection()
                    .selection()
            ).toCellRange();

        context.readClipboardItem(
            Predicates.is(ClipboardTextItem.MEDIA_TYPE),
            new ClipboardContextReadWatcher() {
                @Override
                public void onSuccess(final List<ClipboardTextItem> items) {
                    final SpreadsheetCellClipboardPasteHistoryToken that = SpreadsheetCellClipboardPasteHistoryToken.this;
                    final SpreadsheetDeltaFetcher fetcher = context.spreadsheetDeltaFetcher();
                    final SpreadsheetId spreadsheetId1 = that.spreadsheetId();
                    final SpreadsheetCellClipboardKind spreadsheetCellClipboardKind = SpreadsheetCellClipboardKind.valueOf(
                        that.spreadsheetCellValueKind()
                            .name()
                    );;

                    for (final ClipboardTextItem item : items) {
                        spreadsheetCellClipboardKind.saveOrUpdateCells(
                            fetcher,
                            spreadsheetId1,
                            item.toSpreadsheetCellRange(context)
                                .move(cellRange)
                        );
                    }
                }

                @Override
                public void onFailure(final Object cause) {
                    context.error("Paste failed", cause);
                }
            }
        );
    }

    // HistoryTokenVisitor..............................................................................................

    @Override
    void accept(final HistoryTokenVisitor visitor) {
        visitor.visitCellClipboardPaste(
            this.spreadsheetId,
            this.spreadsheetName,
            this.anchoredSelection,
            this.spreadsheetCellValueKind()
        );
    }
}
