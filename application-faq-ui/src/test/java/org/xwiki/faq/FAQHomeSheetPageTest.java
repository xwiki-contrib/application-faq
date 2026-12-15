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
import org.xwiki.model.script.ModelScriptService;
import org.xwiki.test.annotation.ComponentList;
import org.xwiki.test.page.HTML50ComponentList;
import org.xwiki.test.page.PageTest;
import org.xwiki.test.page.XWikiSyntax21ComponentList;

import com.xpn.xwiki.doc.XWikiDocument;
import com.xpn.xwiki.web.XWikiServletResponseStub;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Page test of {@code FAQCode.FAQHomeSheet}.
 *
 * @version $Id$
 */
@HTML50ComponentList
@XWikiSyntax21ComponentList
@ComponentList({
    ModelScriptService.class
})
class FAQHomeSheetPageTest extends PageTest
{
    private static final DocumentReference FAQ_HOME_SHEET =
        new DocumentReference("xwiki", "FAQCode", "FAQHomeSheet");

    private static final DocumentReference FAQ_HOME_CLASS =
        new DocumentReference("xwiki", "FAQCode", "FAQHomeClass");

    // The location passed to sendRedirect by the sheet. The default response stub of the page test framework ignores
    // redirects, so the stub set in setUp records it here.
    private String redirect;

    @BeforeEach
    void setUp()
    {
        this.context.setResponse(new XWikiServletResponseStub()
        {
            @Override
            public void sendRedirect(String location)
            {
                FAQHomeSheetPageTest.this.redirect = location;
            }
        });
    }

    @Test
    void createFAQEntryRedirectsToTheInlineEditor() throws Exception
    {
        loadPage(FAQ_HOME_CLASS);
        XWikiDocument sheet = loadPage(FAQ_HOME_SHEET);
        XWikiDocument home = new XWikiDocument(new DocumentReference("xwiki", "FAQ", "WebHome"));
        home.newXObject(FAQ_HOME_CLASS, this.context);
        this.xwiki.saveDocument(home, this.context);

        this.request.put("createFAQ", "true");
        this.request.put("question", "How to test?");
        this.request.put("parent", "xwiki:FAQ.WebHome");
        this.context.setDoc(home);
        home.getRenderedContent(sheet.getContent(), sheet.getSyntax(), false, sheet, true, this.context);

        assertEquals("/xwiki/bin/edit/FAQ/How%20to%20test?editor=inline&template=FAQCode.FAQTemplate"
            + "&parent=xwiki%3AFAQ.WebHome&title=How%20to%20test", this.redirect);
    }
}
