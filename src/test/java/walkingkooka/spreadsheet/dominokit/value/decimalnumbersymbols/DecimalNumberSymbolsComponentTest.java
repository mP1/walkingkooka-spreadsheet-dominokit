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

package walkingkooka.spreadsheet.dominokit.value.decimalnumbersymbols;

import org.junit.jupiter.api.Test;
import walkingkooka.math.DecimalNumberContextTesting;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.spreadsheet.dominokit.value.ValueTextBoxComponentLikeTesting;

import java.util.Optional;

public final class DecimalNumberSymbolsComponentTest implements ValueTextBoxComponentLikeTesting<DecimalNumberSymbolsComponent, DecimalNumberSymbols>,
    DecimalNumberContextTesting {

    @Test
    public void testParseAndText() {
        this.checkEquals(
            DECIMAL_NUMBER_SYMBOLS,
            DecimalNumberSymbols.parse(DECIMAL_NUMBER_SYMBOLS.text())
        );
    }

    @Test
    public void testSetStringValue() {
        this.treePrintAndCheck(
            DecimalNumberSymbolsComponent.empty()
                .setStringValue(
                    Optional.of(
                        DECIMAL_NUMBER_SYMBOLS.text()
                    )
                ),
            "DecimalNumberSymbolsComponent\n" +
                "  ValueTextBoxComponent\n" +
                "    TextBoxComponent\n" +
                "      [-,+,0,$,.,e,\",\",∞,.,NaN,%,‰] icons=mdi-close-circle REQUIRED\n"
        );
    }

    @Test
    public void testSetStringValueWithInvalid() {
        this.treePrintAndCheck(
            DecimalNumberSymbolsComponent.empty()
                .setStringValue(
                    Optional.of(
                        "hello, !"
                    )
                ),
            "DecimalNumberSymbolsComponent\n" +
                "  ValueTextBoxComponent\n" +
                "    TextBoxComponent\n" +
                "      [hello, !] icons=mdi-close-circle REQUIRED\n" +
                "      Errors\n" +
                "        Invalid token count 2 != 12\n"
        );
    }

    // ValueComponent...................................................................................................

    @Override
    public DecimalNumberSymbolsComponent createComponent() {
        return DecimalNumberSymbolsComponent.empty();
    }

    // class............................................................................................................

    @Override
    public Class<DecimalNumberSymbolsComponent> type() {
        return DecimalNumberSymbolsComponent.class;
    }
}
