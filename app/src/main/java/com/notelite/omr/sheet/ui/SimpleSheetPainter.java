//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                               S i m p l e S h e e t P a i n t e r                              //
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

import com.notelite.omr.sheet.Sheet;

import java.awt.Graphics2D;

/**
 * Interface <code>SimpleSheetPainter</code> is a simple painter working on a sheet.
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public interface SimpleSheetPainter
{
    //~ Methods ------------------------------------------------------------------------------------

    /**
     * Paint some sheet-related data to the provided graphics context.
     *
     * @param sheet the related sheet
     * @param g     the output graphics context
     */
    void paint (Sheet sheet,
                Graphics2D g);
}
