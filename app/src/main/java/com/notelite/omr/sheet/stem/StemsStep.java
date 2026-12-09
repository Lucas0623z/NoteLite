//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                                        S t e m s S t e p                                       //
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
package com.notelite.omr.sheet.stem;

import com.notelite.omr.sheet.Sheet;
import com.notelite.omr.sheet.SystemInfo;
import com.notelite.omr.sig.inter.BeamGroupInter;
import com.notelite.omr.step.AbstractSystemStep;
import com.notelite.omr.step.StepException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class <code>StemsStep</code> implements <b>STEMS</b> step, which establishes all
 * possible relations between stems and note heads or beams.
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public class StemsStep
        extends AbstractSystemStep<Void>
{
    //~ Static fields/initializers -----------------------------------------------------------------

    private static final Logger logger = LoggerFactory.getLogger(StemsStep.class);

    //~ Constructors -------------------------------------------------------------------------------

    /**
     * Creates a new StemsStep object.
     */
    public StemsStep ()
    {
    }

    //~ Methods ------------------------------------------------------------------------------------

    //----------//
    // doEpilog //
    //----------//
    @Override
    protected void doEpilog (Sheet sheet,
                             Void context)
        throws StepException
    {
        // Further beams processing
        for (SystemInfo system : sheet.getSystems()) {
            new StemsRetriever(system).finalizeBeams();

            // Compute all contextual grades (for better visual check)
            system.getSig().contextualize();
        }
    }

    //----------//
    // doProlog //
    //----------//
    /**
     * Make sure that beams are gathered into {@link BeamGroupInter} instances.
     * <p>
     * This is needed to stay compatible with .omr files built before 5.2 release
     *
     * @param sheet the sheet to check
     * @return null
     * @throws StepException if step got stopped
     */
    @Override
    @SuppressWarnings("deprecation")
    protected Void doProlog (Sheet sheet)
        throws StepException
    {
        for (SystemInfo system : sheet.getSystems()) {
            BeamGroupInter.checkSystemForOldBeamGroup(system);
        }

        return null;
    }

    //----------//
    // doSystem //
    //----------//
    @Override
    public void doSystem (SystemInfo system,
                          Void context)
        throws StepException
    {
        new StemsRetriever(system).process();
    }
}
