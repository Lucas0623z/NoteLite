//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                                  K e y S h a r p S y m b o l                                   //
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
package com.notelite.omr.ui.symbol;

import com.notelite.omr.glyph.Shape;

/**
 * Class <code>KeySharpSymbol</code> displays a Key Signature symbol.
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public class KeySharpSymbol
        extends KeySymbol
{
    //~ Constructors -------------------------------------------------------------------------------

    /**
     * Creates a new KeySharpSymbol object.
     *
     * @param key    the key value: 1..7 for sharps
     * @param shape  the related shape
     * @param family the selected MusicFont family
     */
    public KeySharpSymbol (int key,
                           Shape shape,
                           MusicFamily family)
    {
        super(key, shape, family, Shape.SHARP);
    }
}
