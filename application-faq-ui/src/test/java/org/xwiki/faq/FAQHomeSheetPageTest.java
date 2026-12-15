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

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.xwiki.model.reference.DocumentReference;
import org.xwiki.model.script.ModelScriptService;
import org.xwiki.rendering.internal.macro.box.DefaultBoxMacro;
import org.xwiki.rendering.internal.macro.message.ErrorMessageMacro;
import org.xwiki.security.SecurityConfiguration;
import org.xwiki.security.authorization.Right;
import org.xwiki.security.authorization.script.SecurityAuthorizationScriptService;
import org.xwiki.security.authorization.script.internal.RightConverter;
import org.xwiki.security.script.SecurityScriptService;
import org.xwiki.test.annotation.ComponentList;
import org.xwiki.test.junit5.mockito.MockComponent;
import org.xwiki.test.page.HTML50ComponentList;
import org.xwiki.test.page.PageTest;
import org.xwiki.test.page.XWikiSyntax21ComponentList;
import org.xwiki.velocity.VelocityManager;

import com.xpn.xwiki.doc.XWikiDocument;
import com.xpn.xwiki.web.XWikiServletResponseStub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Page test of {@code FAQCode.FAQHomeSheet}.
 *
 * @version $Id$
 */
@HTML50ComponentList
@XWikiSyntax21ComponentList
@ComponentList({
    ModelScriptService.class,
    SecurityScriptService.class,
    SecurityAuthorizationScriptService.class,
    RightConverter.class,
    DefaultBoxMacro.class,
    ErrorMessageMacro.class
})
class FAQHomeSheetPageTest extends PageTest
{
    private static final DocumentReference FAQ_HOME_SHEET =
        new DocumentReference("xwiki", "FAQCode", "FAQHomeSheet");

    private static final DocumentReference FAQ_HOME_CLASS =
        new DocumentReference("xwiki", "FAQCode", "FAQHomeClass");

    @MockComponent
    private SecurityConfiguration securityConfiguration;

    // The location passed to sendRedirect by the sheet. The default response stub of the page test framework ignores
    // redirects, so the stub set in setUp records it here.
    private String redirect;

    private XWikiDocument sheet;

    @BeforeEach
    void setUp() throws Exception
    {
        this.context.setResponse(new XWikiServletResponseStub()
        {
            @Override
            public void sendRedirect(String location)
            {
                FAQHomeSheetPageTest.this.redirect = location;
            }
        });
        loadPage(FAQ_HOME_CLASS);
        this.sheet = loadPage(FAQ_HOME_SHEET);
    }

    @Test
    void createFAQEntryRedirectsToTheInlineEditor() throws Exception
    {
        this.request.put("createFAQ", "true");
        this.request.put("question", "How to test?");
        this.request.put("parent", "xwiki:FAQ.WebHome");
        render(newFAQHome());

        assertEquals("/xwiki/bin/edit/FAQ/How%20to%20test?editor=inline&template=FAQCode.FAQTemplate"
            + "&parent=xwiki%3AFAQ.WebHome&title=How%20to%20test", this.redirect);
    }

    @Test
    void createFAQEntryWithoutQuestionShowsAnError() throws Exception
    {
        when(this.oldcore.getMockContextualAuthorizationManager().hasAccess(eq(Right.EDIT), any()))
            .thenReturn(true);
        this.request.put("createFAQ", "true");
        this.request.put("question", " ? ");

        Document result = render(newFAQHome());

        assertNull(this.redirect);
        assertEquals("platform.faq.create.empty", result.select("#newfaq .errormessage").text());
    }

    @Test
    void displayDescription() throws Exception
    {
        XWikiDocument home = newFAQHome();
        home.getXObject(FAQ_HOME_CLASS).setLargeStringValue("description", "About **this** FAQ");

        assertEquals("About this FAQ", render(home).select(".faqAbout").text());
    }

    @Test
    void guestIsAskedToLogIn() throws Exception
    {
        this.oldcore.getMocker().<VelocityManager>getInstance(VelocityManager.class).getVelocityContext()
            .put("isGuest", true);

        Document result = render(newFAQHome());

        assertTrue(result.select("#newfaq").isEmpty());
        assertTrue(result.select(".add-faq").text().contains("platform.faq.need"));
    }

    @Test
    void pageWithoutFAQHomeObjectShowsAMessage() throws Exception
    {
        XWikiDocument page = new XWikiDocument(new DocumentReference("xwiki", "Main", "WebHome"));

        assertEquals("This class sheet must be applied on a document containing an FAQCode.FAQHomeClass object",
            render(page).text());
    }

    private XWikiDocument newFAQHome() throws Exception
    {
        XWikiDocument home = new XWikiDocument(new DocumentReference("xwiki", "FAQ", "WebHome"));
        home.newXObject(FAQ_HOME_CLASS, this.context);
        return home;
    }

    private Document render(XWikiDocument document) throws Exception
    {
        this.xwiki.saveDocument(document, this.context);
        this.context.setDoc(document);
        return Jsoup.parse(document.getRenderedContent(this.sheet.getContent(), this.sheet.getSyntax(), false,
            this.sheet, true, this.context));
    }
}
