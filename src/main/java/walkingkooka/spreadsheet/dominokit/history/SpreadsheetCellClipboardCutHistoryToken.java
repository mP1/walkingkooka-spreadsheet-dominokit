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
import walkingkooka.spreadsheet.dominokit.clipboard.ClipboardContextWriteWatcher;
import walkingkooka.spreadsheet.dominokit.clipboard.ClipboardTextItem;
import walkingkooka.spreadsheet.dominokit.clipboard.SpreadsheetCellClipboardKind;
import walkingkooka.spreadsheet.dominokit.fetcher.SpreadsheetDeltaFetcher;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetName;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.spreadsheet.viewport.AnchoredSpreadsheetSelection;
import walkingkooka.tree.json.JsonNode;

import java.util.Optional;

/**
 * A {@link HistoryToken} that represents a CUT to the clipboard of a cell or cell range in part of whole.
 * <pre>
 * /123/SpreadsheetName456/cell/A1/cut/cell
 * /spreadsheet-id/spreadsheet-name/cell/selected-cell-or-cell-range-or-label/cut/SpreadsheetCellValueKind
 * </pre>
 */
public final class SpreadsheetCellClipboardCutHistoryToken extends SpreadsheetCellClipboardHistoryToken {

    static SpreadsheetCellClipboardCutHistoryToken with(final SpreadsheetId spreadsheetId,
                                                        final SpreadsheetName spreadsheetName,
                                                        final AnchoredSpreadsheetSelection anchoredSelection,
                                                        final SpreadsheetCellValueKind SpreadsheetCellValueKind) {
        return new SpreadsheetCellClipboardCutHistoryToken(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            SpreadsheetCellValueKind
        );
    }

    private SpreadsheetCellClipboardCutHistoryToken(final SpreadsheetId spreadsheetId,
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
        return new SpreadsheetCellClipboardCutHistoryToken(
            spreadsheetId,
            spreadsheetName,
            anchoredSelection,
            this.spreadsheetCellValueKind()
        );
    }

    @Override //
    UrlFragment clipboardUrlFragment() {
        return CUT;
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
            new ClipboardContextWriteWatcher() {
                @Override
                public void onSuccess() {
                    final SpreadsheetCellClipboardCutHistoryToken that = SpreadsheetCellClipboardCutHistoryToken.this;
                    final SpreadsheetDeltaFetcher fetcher = context.spreadsheetDeltaFetcher();
                    final SpreadsheetId spreadsheetId1 = that.spreadsheetId();
                    final AnchoredSpreadsheetSelection anchoredSelection = that.anchoredSelection();
                    final SpreadsheetSelection selection = anchoredSelection.selection();

                    switch (kind) {
                        case CELL:
                            fetcher.deleteCells(
                                spreadsheetId1,
                                context.viewport(
                                    Optional.of(
                                        anchoredSelection
                                    )
                                )
                            );
                            break;
                        case FORMULA:
                            fetcher.patchFormula(
                                spreadsheetId1,
                                selection,
                                JsonNode.nullNode() // delete formulas
                            );
                            break;
                        case FORMATTER:
                            fetcher.patchFormatter(
                                spreadsheetId1,
                                selection,
                                SpreadsheetCell.NO_FORMATTER
                            );
                            break;
                        case PARSER:
                            fetcher.patchParser(
                                spreadsheetId1,
                                selection,
                                SpreadsheetCell.NO_PARSER
                            );
                            break;
                        case STYLE:
                            fetcher.patchStyle(
                                spreadsheetId1,
                                selection,
                                JsonNode.nullNode()
                            );
                            break;
                        case OUTPUT:
                            throw new UnsupportedOperationException("Cut formatted-value is not supported");
                    }
                }

                @Override
                public void onFailure(final Object cause) {

                }
            }
        );
    }

    // HistoryTokenVisitor..............................................................................................

    @Override
    void accept(final HistoryTokenVisitor visitor) {
        visitor.visitCellClipboardCut(
            this.spreadsheetId,
            this.spreadsheetName,
            this.anchoredSelection,
            this.spreadsheetCellValueKind()
        );
    }
}
