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
package org.xwiki.faq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.xwiki.model.reference.DocumentReference;
import org.xwiki.rendering.internal.macro.message.ErrorMessageMacro;
import org.xwiki.test.annotation.ComponentList;
import org.xwiki.test.page.HTML50ComponentList;
import org.xwiki.test.page.PageTest;
import org.xwiki.test.page.XWikiSyntax21ComponentList;

import com.xpn.xwiki.doc.XWikiDocument;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Page test of {@code FAQCode.FAQSheet}.
 *
 * @version $Id$
 */
@HTML50ComponentList
@XWikiSyntax21ComponentList
@ComponentList({
    ErrorMessageMacro.class
})
class FAQSheetPageTest extends PageTest
{
    private static final DocumentReference FAQ_CLASS = new DocumentReference("xwiki", "FAQCode", "FAQClass");

    private XWikiDocument sheet;

    @BeforeEach
    void setUp() throws Exception
    {
        loadPage(FAQ_CLASS);
        this.sheet = loadPage(new DocumentReference("xwiki", "FAQCode", "FAQSheet"));
        this.context.setAction("view");
    }

    @Test
    void viewEntryWithoutAnswerShowsAnError() throws Exception
    {
        XWikiDocument entry = new XWikiDocument(new DocumentReference("xwiki", "FAQ", "Question"));
        entry.newXObject(FAQ_CLASS, this.context);

        assertEquals("<div class=\"box errormessage\"><img src=\"exclamation\" class=\"wikimodel-freestanding\" "
            + "alt=\"exclamation\"/><p>platform.faq.noAnswer</p></div>", render(entry));
    }

    @Test
    void viewEntryWithAnswerShowsTheAnswer() throws Exception
    {
        XWikiDocument entry = new XWikiDocument(new DocumentReference("xwiki", "FAQ", "Question"));
        entry.newXObject(FAQ_CLASS, this.context).setLargeStringValue("answer", "The **answer**");

        assertEquals("<p>The <strong>answer</strong></p>", render(entry));
    }

    @Test
    void viewPageWithoutFAQObjectShowsAMessage() throws Exception
    {
        assertEquals("<p>platform.faq.sheet</p>",
            render(new XWikiDocument(new DocumentReference("xwiki", "Main", "Page"))));
    }

    private String render(XWikiDocument document) throws Exception
    {
        this.xwiki.saveDocument(document, this.context);
        this.context.setDoc(document);
        return document.getRenderedContent(this.sheet.getContent(), this.sheet.getSyntax(), false, this.sheet, true,
            this.context);
    }
}
