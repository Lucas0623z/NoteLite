//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                                     G r i d B u i l d e r                                      //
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
package com.notelite.omr.sheet.grid;

import com.notelite.omr.OMR;
import com.notelite.omr.constant.Constant;
import com.notelite.omr.constant.ConstantSet;
import com.notelite.omr.glyph.dynamic.Filament;
import com.notelite.omr.glyph.dynamic.FilamentBoard;
import com.notelite.omr.glyph.dynamic.FilamentView;
import com.notelite.omr.sheet.Sheet;
import com.notelite.omr.sheet.ui.PixelBoard;
import com.notelite.omr.sheet.ui.SheetAssembly;
import com.notelite.omr.sheet.ui.SheetTab;
import static com.notelite.omr.sheet.ui.SheetTab.FILAMENT_TAB;
import com.notelite.omr.sig.ui.InterBoard;
import com.notelite.omr.step.StepException;
import com.notelite.omr.ui.BoardsPane;
import com.notelite.omr.ui.selection.EntityService;
import com.notelite.omr.ui.view.ScrollView;
import com.notelite.omr.util.Navigable;
import com.notelite.omr.util.StopWatch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class <code>GridBuilder</code> computes the grid of systems of a sheet picture, based on
 * the retrieval of horizontal staff lines and of vertical bar lines.
 * <p>
 * The actual processing is delegated to 3 companions:
 * <ul>
 * <li>{@link LinesRetriever} for retrieving horizontal staff lines.</li>
 * <li>{@link BarsRetriever} for retrieving vertical bar lines.</li>
 * </ul>
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public class GridBuilder
{
    //~ Static fields/initializers -----------------------------------------------------------------

    private static final Constants constants = new Constants();

    private static final Logger logger = LoggerFactory.getLogger(GridBuilder.class);

    //~ Instance fields ----------------------------------------------------------------------------

    /** Companion in charge of staff lines. */
    public final LinesRetriever linesRetriever;

    /** Companion in charge of bar lines. */
    public final BarsRetriever barsRetriever;

    /** Related sheet. */
    @Navigable(false)
    private final Sheet sheet;

    //~ Constructors -------------------------------------------------------------------------------

    /**
     * Retrieve the frames of all staff lines.
     *
     * @param sheet the sheet to process
     */
    public GridBuilder (Sheet sheet)
    {
        this.sheet = sheet;

        barsRetriever = new BarsRetriever(sheet);
        linesRetriever = new LinesRetriever(sheet, barsRetriever);

        if (constants.showGrid.isSet() && (OMR.gui != null)) {
            sheet.addItemRenderer(barsRetriever);
            sheet.addItemRenderer(linesRetriever);
        }
    }

    //~ Methods ------------------------------------------------------------------------------------

    //-----------//
    // buildInfo //
    //-----------//
    /**
     * Compute and display the system frames of the sheet picture.
     *
     * @throws StepException if step was stopped
     */
    public void buildInfo ()
        throws StepException
    {
        final StopWatch watch = new StopWatch("GridBuilder");

        try {
            // Create the vertical and horizontal lags
            watch.start("createBothLags");
            linesRetriever.createBothLags();

            // Display
            if (OMR.gui != null) {
                sheet.getSheetEditor().refresh();

                final SheetAssembly assembly = sheet.getStub().getAssembly();

                // Inter board
                assembly.addBoard(SheetTab.DATA_TAB, new InterBoard(sheet));

                // Filament board
                EntityService<Filament> fService = sheet.getFilamentIndex().getEntityService();
                assembly.addBoard(SheetTab.DATA_TAB, new FilamentBoard(fService, false));

                // Filament view?
                if (constants.displayFilaments.isSet()) {
                    final FilamentView view = new FilamentView(fService);
                    view.setLocationService(sheet.getLocationService());
                    assembly.addViewTab(
                            FILAMENT_TAB,
                            new ScrollView(view),
                            new BoardsPane(
                                    new PixelBoard(sheet),
                                    new FilamentBoard(fService, true)));
                }
            }

            // Retrieve the horizontal staff lines filaments with long sections
            watch.start("retrieveLines");
            linesRetriever.retrieveLines();

            // Complete horizontal lag with short horizontal sections
            linesRetriever.addShortSections();

            // Retrieve the vertical barlines and thus the systems
            watch.start("retrieveBarlines");
            barsRetriever.process();

            // Complete the staff lines w/ sections & filaments left over
            watch.start("completeLines");
            linesRetriever.completeLines();
        } catch (StepException se) {
            throw se;
        } catch (Throwable ex) {
            logger.warn("Error in GridBuilder: {}", ex.toString(), ex);
        } finally {
            if (constants.printWatch.isSet()) {
                watch.print();
            }
        }
    }

    //~ Inner Classes ------------------------------------------------------------------------------

    //-----------//
    // Constants //
    //-----------//
    private static class Constants
            extends ConstantSet
    {
        private final Constant.Boolean printWatch =
                new Constant.Boolean(false, "Should we print out the stop watch?");

        private final Constant.Boolean showGrid =
                new Constant.Boolean(false, "Should we show the details of grid?");

        private final Constant.Boolean displayFilaments =
                new Constant.Boolean(false, "Should we show the filaments view?");
    }
}
