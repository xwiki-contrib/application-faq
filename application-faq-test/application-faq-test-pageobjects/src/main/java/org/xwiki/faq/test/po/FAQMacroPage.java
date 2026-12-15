/*
 * See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation; either version 2.1 of
 * the License, or (at your option) any later version.
 *
 * This software is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this software; if not, write to the Free
 * Software Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA
 * 02110-1301 USA, or see the FSF site: http://www.fsf.org.
 */
package org.xwiki.faq.test.po;

import org.xwiki.model.reference.EntityReference;
import org.xwiki.test.ui.po.LiveTableElement;
import org.xwiki.test.ui.po.ViewPage;

/**
 * Represents a page that lists FAQ entries with the {@code faq} macro.
 *
 * @version $Id$
 * @since 8.5.0
 */
public class FAQMacroPage extends ViewPage
{
    /**
     * Opens a page that calls the {@code faq} macro.
     *
     * @param reference the reference of the page, for example {@code Main.MyFAQs}
     * @return the opened page
     */
    public static FAQMacroPage gotoPage(EntityReference reference)
    {
        getUtil().gotoPage(reference);
        return new FAQMacroPage();
    }

    /**
     * @return the livetable listing the FAQ entries, once it has loaded its rows
     */
    public LiveTableElement getFAQLiveTable()
    {
        LiveTableElement liveTable = new LiveTableElement("faqs");
        liveTable.waitUntilReady();
        return liveTable;
    }
}
