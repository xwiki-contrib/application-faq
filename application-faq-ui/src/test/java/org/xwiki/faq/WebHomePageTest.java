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
import org.junit.jupiter.api.Test;
import org.xwiki.model.reference.DocumentReference;
import org.xwiki.rendering.RenderingScriptServiceComponentList;
import org.xwiki.rendering.internal.configuration.DefaultRenderingConfigurationComponentList;
import org.xwiki.rendering.internal.macro.message.InfoMessageMacro;
import org.xwiki.rendering.script.RenderingScriptService;
import org.xwiki.test.annotation.ComponentList;
import org.xwiki.test.page.HTML50ComponentList;
import org.xwiki.test.page.PageTest;
import org.xwiki.test.page.XWikiSyntax21ComponentList;

import com.xpn.xwiki.doc.XWikiDocument;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page test of {@code FAQCode.WebHome}.
 *
 * @version $Id$
 */
@HTML50ComponentList
@XWikiSyntax21ComponentList
@RenderingScriptServiceComponentList
@DefaultRenderingConfigurationComponentList
@ComponentList({
    InfoMessageMacro.class,
    RenderingScriptService.class
})
class WebHomePageTest extends PageTest
{
    private static final DocumentReference WEB_HOME = new DocumentReference("xwiki", "FAQCode", "WebHome");

    @Test
    void renderWithSpecialCharactersInPageName() throws Exception
    {
        XWikiDocument webHome = loadPage(WEB_HOME);
        XWikiDocument document =
            new XWikiDocument(new DocumentReference("xwiki", "Space", "a\" /}}{{info}}b{{/info}}"));
        this.context.setDoc(document);

        Document result = render(webHome, document);

        assertTrue(result.select(".infomessage").isEmpty(), result.outerHtml());
    }

    private Document render(XWikiDocument sheet, XWikiDocument document)
    {
        return Jsoup.parse(
            document.getRenderedContent(sheet.getContent(), sheet.getSyntax(), false, sheet, true, this.context));
    }
}
