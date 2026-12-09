//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                                       B i n a r y S t e p                                      //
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
package com.notelite.omr.step;

import com.notelite.omr.constant.Constant;
import com.notelite.omr.constant.ConstantSet;
import com.notelite.omr.image.FilterDescriptor;
import com.notelite.omr.image.PixelFilter;
import com.notelite.omr.run.Orientation;
import com.notelite.omr.run.RunTable;
import com.notelite.omr.run.RunTableFactory;
import com.notelite.omr.sheet.Picture;
import com.notelite.omr.sheet.Picture.SourceKey;
import com.notelite.omr.sheet.ProcessingSwitch;
import com.notelite.omr.sheet.ProcessingSwitches;
import com.notelite.omr.sheet.Sheet;
import com.notelite.omr.sheet.ui.SheetTab;
import com.notelite.omr.util.StopWatch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ij.process.ByteProcessor;

/**
 * Class <code>BinaryStep</code> implements <b>BINARY</b> step, which binarizes the initial
 * sheet image, using proper filter, to come up with a black-and-white image.
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public class BinaryStep
        extends AbstractStep
{
    //~ Static fields/initializers -----------------------------------------------------------------

    private static final Constants constants = new Constants();

    private static final Logger logger = LoggerFactory.getLogger(BinaryStep.class);

    //~ Constructors -------------------------------------------------------------------------------

    /**
     * Creates a new BinaryStep object.
     */
    public BinaryStep ()
    {
    }

    //~ Methods ------------------------------------------------------------------------------------

    //-----------//
    // displayUI //
    //-----------//
    @Override
    public void displayUI (OmrStep step,
                           Sheet sheet)
    {
        sheet.createBinaryView();
    }

    //------//
    // doit //
    //------//
    @Override
    public void doit (Sheet sheet)
        throws StepException
    {
        // Run filtering process
        runBinarizationFilter(sheet);

        // Dispose of GRAY source
        sheet.getPicture().disposeSource(SourceKey.GRAY);

        // Discard GRAY image from disk?
        final ProcessingSwitches switches = sheet.getStub().getProcessingSwitches();
        final boolean keepGray = switches.getValue(ProcessingSwitch.keepGrayImages);

        if (!keepGray) {
            sheet.getPicture().discardImage(Picture.ImageKey.GRAY);
        }

    }

    //-----------------------//
    // runBinarizationFilter //
    //-----------------------//

    /**
     * Filters a sheet using its selected binary filter.
     *
     * @param sheet the sheet whose image will be filtered.
     */
    public static void runBinarizationFilter (final Sheet sheet)
    {
        final StopWatch watch = new StopWatch("Binary step for " + sheet.getId());
        watch.start("Getting initial source");

        final Picture picture = sheet.getPicture();
        ByteProcessor initial = picture.getSource(SourceKey.GRAY);

        FilterDescriptor desc = sheet.getStub().getBinarizationFilter();

        logger.debug("{}", "Binarization");

        PixelFilter filter = desc.getFilter(initial);
        watch.start("Binarize source");

        ByteProcessor binary = filter.filteredImage();

        watch.start("Create binary RunTable");

        RunTableFactory vertFactory = new RunTableFactory(Orientation.VERTICAL);
        RunTable wholeVertTable = vertFactory.createTable(binary);
        picture.setTable(Picture.TableKey.BINARY, wholeVertTable, true);

        if (constants.printWatch.isSet()) {
            watch.print();
        }
    }

    //-------------//
    // getSheetTab //
    //-------------//
    @Override
    public SheetTab getSheetTab ()
    {
        return SheetTab.BINARY_TAB;
    }

    //---------//
    // hasGray //
    //---------//
    /**
     * Check whether the provided source has at least a gray pixel.
     *
     * @param source the source to inspect
     * @return true if at least one pixel is neither black nor white
     */
    private boolean hasGray (ByteProcessor source)
    {
        for (int i = source.getPixelCount() - 1; i >= 0; i--) {
            int val = source.get(i);

            if ((val != 0) && (val != 255)) {
                return true;
            }
        }

        return false;
    }

    //~ Inner Classes ------------------------------------------------------------------------------

    //-----------//
    // Constants //
    //-----------//
    private static class Constants
            extends ConstantSet
    {
        private final Constant.Boolean printWatch = new Constant.Boolean(
                false,
                "Should we print out the stop watch?");
    }
}
