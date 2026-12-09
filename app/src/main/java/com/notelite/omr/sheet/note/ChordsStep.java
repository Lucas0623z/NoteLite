//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                                       C h o r d s S t e p                                      //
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
package com.notelite.omr.sheet.note;

import com.notelite.omr.sheet.SystemInfo;
import com.notelite.omr.step.AbstractSystemStep;
import com.notelite.omr.step.StepException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class <code>ChordsStep</code> gathers notes into chords and handle their relationships.
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public class ChordsStep
        extends AbstractSystemStep<Void>
{
    //~ Static fields/initializers -----------------------------------------------------------------

    private static final Logger logger = LoggerFactory.getLogger(ChordsStep.class);

    //~ Constructors -------------------------------------------------------------------------------

    /**
     * Creates a new ChordsStep object.
     */
    public ChordsStep ()
    {
    }

    //~ Methods ------------------------------------------------------------------------------------

    //----------//
    // doSystem //
    //----------//
    @Override
    public void doSystem (SystemInfo system,
                          Void context)
        throws StepException
    {
        // Gather all system notes (heads & rests) into chords
        new ChordsBuilder(system).buildHeadChords();
    }
}
