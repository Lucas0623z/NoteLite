//------------------------------------------------------------------------------------------------//
//                                                                                                //
//                                     R e l a t i o n T a s k                                    //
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
package com.notelite.omr.sig.ui;

import com.notelite.omr.sig.SIGraph;
import com.notelite.omr.sig.inter.Inter;
import com.notelite.omr.sig.relation.Relation;

/**
 * Class <code>RelationTask</code> acts on relations, by linking or unlinking inters.
 *
 * @author Hervé Bitteur
 * @author NoteLite Contributors
 */
public abstract class RelationTask
        extends UITask
{
    //~ Instance fields ----------------------------------------------------------------------------

    protected final Relation relation;

    protected Inter source;

    protected Inter target;

    //~ Constructors -------------------------------------------------------------------------------

    /**
     * Creates a new <code>RelationTask</code> object.
     *
     * @param sig        the underlying sig
     * @param relation   the relation task is focused upon
     * @param actionName name for action
     */
    public RelationTask (SIGraph sig,
                         Relation relation,
                         String actionName)
    {
        super(sig, actionName);
        this.relation = relation;
    }

    //~ Methods ------------------------------------------------------------------------------------

    /**
     * @return the relation
     */
    public Relation getRelation ()
    {
        return relation;
    }

    /**
     * @return the source
     */
    public Inter getSource ()
    {
        return source;
    }

    /**
     * @return the target
     */
    public Inter getTarget ()
    {
        return target;
    }

    @Override
    public String toString ()
    {
        StringBuilder sb = new StringBuilder(actionName);
        sb.append(" ").append(relation);
        sb.append(" src:").append(source);
        sb.append(" tgt:").append(target);

        return sb.toString();
    }
}
