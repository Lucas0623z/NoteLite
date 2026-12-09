//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                                    L a g C o n t r o l l e r                                   //
//                                                                                                //
//------------------------------------------------------------------------------------------------//
// <editor-fold defaultstate="collapsed" desc="hdr">
//
//  Copyright © Audiveris 2026. All rights reserved.
//  Copyright © NoteLite 2026. Modified by NoteLite contributors.
//
//  This program is free software: you can redistribute it and/or modify it under the terms of the
//  GNU Affero General Public License as published by the Free Software Foundation, either version
//  3 of the License, or (at your option) any later version.
//
//  This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
//  without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
//  See the GNU Affero General Public License for more details.
//
//  You should have received a copy of the GNU Affero General Public License along with this
//  program.  If not, see <http://www.gnu.org/licenses/>.
//------------------------------------------------------------------------------------------------//
// </editor-fold>
package com.notelite.omr.sheet.ui;

import com.notelite.omr.glyph.GlyphIndex;
import com.notelite.omr.glyph.GlyphsModel;
import com.notelite.omr.glyph.ui.GlyphsController;
import com.notelite.omr.glyph.ui.NestView;
import com.notelite.omr.glyph.ui.SymbolGlyphBoard;
import com.notelite.omr.lag.Lag;
import com.notelite.omr.lag.ui.SectionBoard;
import com.notelite.omr.sheet.Sheet;
import com.notelite.omr.ui.BoardsPane;
import com.notelite.omr.ui.view.ScrollView;

import java.util.Arrays;

/**
 * Class <code>LagController</code> is a first attempt to provide an easy view on a lag in
 * the context of sheet glyphs.
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public class LagController
        extends GlyphsController
{
    //~ Instance fields ----------------------------------------------------------------------------

    /** The underlying lag. */
    private final Lag lag;

    /** Tab name. */
    private final SheetTab tab;

    /** Related user display if any */
    private LagView view;

    //~ Constructors -------------------------------------------------------------------------------

    /**
     * Creates a new <code>LagController</code> object.
     *
     * @param sheet related sheet
     * @param lag   the full horizontal lag
     * @param tab   a name for tab
     */
    public LagController (Sheet sheet,
                          Lag lag,
                          SheetTab tab)
    {
        super(new GlyphsModel(sheet, sheet.getGlyphIndex().getEntityService()));
        this.lag = lag;
        this.tab = tab;
    }

    //~ Methods ------------------------------------------------------------------------------------

    //--------------//
    // displayFrame //
    //--------------//
    private void displayFrame ()
    {
        // Specific rubber display
        view = new LagView(sheet.getGlyphIndex());

        sheet.getStub().getAssembly().addViewTab(
                tab,
                new ScrollView(view),
                new BoardsPane(
                        new PixelBoard(sheet),
                        new SectionBoard(lag, false),
                        new SymbolGlyphBoard(this, true)));
    }

    //---------//
    // refresh //
    //---------//
    /**
     * Refresh the display if any, with proper colors for sections
     */
    public void refresh ()
    {
        if (view == null) {
            displayFrame();
        } else {
            view.repaint();
        }
    }

    //~ Inner Classes ------------------------------------------------------------------------------

    //---------//
    // LagView //
    //---------//
    private class LagView
            extends NestView
    {
        LagView (GlyphIndex glyphIndex)
        {
            super(glyphIndex.getEntityService(), Arrays.asList(lag), sheet);

            setLocationService(sheet.getLocationService());

            setName(tab + "-LagView");
        }
    }
}
