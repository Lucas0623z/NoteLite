//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                                    F i l a m e n t I n d e x                                   //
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
package com.notelite.omr.glyph.dynamic;

import com.notelite.omr.OMR;
import com.notelite.omr.constant.Constant;
import com.notelite.omr.constant.ConstantSet;
import com.notelite.omr.sheet.Sheet;
import com.notelite.omr.ui.selection.EntityListEvent;
import com.notelite.omr.ui.selection.EntityService;
import com.notelite.omr.ui.selection.IdEvent;
import com.notelite.omr.ui.selection.MouseMovement;
import com.notelite.omr.ui.selection.SelectionHint;
import com.notelite.omr.util.BasicIndex;
import com.notelite.omr.util.Navigable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.SwingUtilities;

/**
 * Class <code>FilamentIndex</code> is a global index for handled filaments in a sheet.
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public class FilamentIndex
        extends BasicIndex<Filament>
{
    //~ Static fields/initializers -----------------------------------------------------------------

    private static final Constants constants = new Constants();

    private static final Logger logger = LoggerFactory.getLogger(FilamentIndex.class);

    /** Events that can be published on filament service. */
    private static final Class<?>[] eventsAllowed = new Class<?>[]
    { EntityListEvent.class, IdEvent.class };

    //~ Instance fields ----------------------------------------------------------------------------

    /** Related sheet. */
    @Navigable(false)
    private final Sheet sheet;

    //~ Constructors -------------------------------------------------------------------------------

    /**
     * Creates a new <code>FilamentIndex</code> object.
     *
     * @param sheet the related sheet
     */
    public FilamentIndex (Sheet sheet)
    {
        super(new AtomicInteger(0));

        this.sheet = sheet;

        // Declared VIP IDs?
        setVipIds(constants.vipFilaments.getValue());

        // User filament service?
        if (OMR.gui != null) {
            FilamentService filamentService = new FilamentService(this, sheet);
            setEntityService(filamentService);

            //
            //            // Subscriptions
            //            for (Class<?> eventClass : eventsRead) {
            //                entityService.subscribeStrongly(eventClass, filamentService);
            //            }
            //
            //            // Subscription on location
            //            sheet.getLocationService().subscribeStrongly(LocationEvent.class, filamentService);
            //
            //
            //            // Specific view on filaments
            //            FilamentView view = new FilamentView(filamentService);
            //            view.setLocationService(sheet.getLocationService());
            //
            //            ScrollView slv = new ScrollView(view);
            //            BoardsPane boardsPane = new BoardsPane(
            //                    new PixelBoard(sheet),
            //                    new FilamentBoard(filamentService, true));
            //
            //            sheet.getAssembly().addViewTab(SheetTab.FILAMENT_TAB, slv, boardsPane);
        } else {
            entityService = null;
        }
    }

    //~ Methods ------------------------------------------------------------------------------------

    //---------//
    // getName //
    //---------//
    @Override
    public String getName ()
    {
        return "filamentIndex";
    }

    //----------//
    // getSheet //
    //----------//
    /**
     * @return the sheet
     */
    public Sheet getSheet ()
    {
        return sheet;
    }

    //---------//
    // publish //
    //---------//
    /**
     * Convenient debug UI method to publish and focus on a filament.
     *
     * @param filament the provided filament
     */
    @Override
    public void publish (final Filament filament)
    {
        if (entityService != null) {
            final EntityListEvent event = new EntityListEvent<>(
                    this,
                    SelectionHint.ENTITY_INIT,
                    MouseMovement.PRESSING,
                    filament);

            SwingUtilities.invokeLater( () -> entityService.publish(event));
        }
    }

    //~ Inner Classes ------------------------------------------------------------------------------

    //-----------//
    // Constants //
    //-----------//
    private static class Constants
            extends ConstantSet
    {
        private final Constant.String vipFilaments = new Constant.String(
                "",
                "(Debug) Comma-separated values of VIP filaments IDs");
    }

    //-----------------//
    // FilamentService //
    //-----------------//
    @SuppressWarnings("unchecked")
    private static class FilamentService
            extends EntityService<Filament>
    {
        FilamentService (FilamentIndex index,
                         Sheet sheet)
        {
            super(index, sheet.getLocationService(), eventsAllowed);
        }
    }
}
