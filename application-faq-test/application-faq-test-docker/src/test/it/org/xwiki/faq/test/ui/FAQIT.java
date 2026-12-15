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
package org.xwiki.faq.test.ui;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.xwiki.faq.test.po.FAQEntryEditPage;
import org.xwiki.faq.test.po.FAQHomePage;
import org.xwiki.faq.test.po.FAQMacroPage;
import org.xwiki.model.reference.DocumentReference;
import org.xwiki.panels.test.po.ApplicationsPanel;
import org.xwiki.repository.test.SolrTestUtils;
import org.xwiki.rest.model.jaxb.Object;
import org.xwiki.search.test.po.SolrSearchResult;
import org.xwiki.test.docker.junit5.TestConfiguration;
import org.xwiki.test.docker.junit5.TestReference;
import org.xwiki.test.docker.junit5.UITest;
import org.xwiki.test.ui.TestUtils;
import org.xwiki.test.ui.po.ViewPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UI tests for the FAQ application.
 *
 * @version $Id$
 */
@UITest
class FAQIT
{
    // Note: we use a dot in the page name to verify it's supported by the FAQ application and we use an accent to
    // verify encoding.
    private static final String QUESTION = "Test.entrée de FAQ";

    private static final String NESTED_QUESTION = "Nested entrée de FAQ";

    private static final List<String> FAQ_SPACE = List.of("FAQ");

    private static final String FAQ_CLASS = "FAQCode.FAQClass";

    // The FAQ created in a nested space by addFAQInNestedSpace, searched by searchFAQEntry.
    private static FAQHomePage nestedHomePage;

    @BeforeAll
    static void beforeAll(TestUtils setup)
    {
        // Login as superadmin to have the rights to create FAQ homes and entries.
        setup.loginAsSuperAdmin();
    }

    @Test
    @Order(1)
    void addFAQEntry()
    {
        // Navigate to the FAQ app by clicking in the Application Panel.
        // This verifies that the FAQ application is registered in the Applications Panel.
        // It also verifies that the Translation is registered properly.
        FAQHomePage homePage = gotoFAQHomeFromApplicationsPanel();

        // Add FAQ entry
        FAQEntryEditPage entryPage = homePage.addFAQEntry(QUESTION);
        entryPage.setAnswer("content");
        ViewPage vp = entryPage.clickSaveAndView();

        // Go back to the home page by clicking in the breadcrumb (this verifies that the new entry has the FAQ home
        // specified in the breadcrumb).
        vp.clickBreadcrumbLink("FAQ");

        // Assert Livetable:
        // - verify that the Translation has been applied by checking the Translated livetable column name
        // - verify that the Livetable contains our new FAQ entry
        assertTrue(homePage.getFAQLiveTable().hasRow("Question", QUESTION + "?"));
    }

    /**
     * Verify that it's possible to add a new FAQ altogether, in a different space. Also make sure it works when
     * creating that new FAQ in a Nested Space.
     */
    @Test
    @Order(2)
    void addFAQInNestedSpace(TestUtils setup, TestReference homeReference) throws Exception
    {
        // Create a new FAQ home page
        setup.rest().savePage(homeReference);
        Object faqHome = setup.rest().object(homeReference, "FAQCode.FAQHomeClass");
        faqHome.getProperties().add(TestUtils.RestTestUtils.property("description", "new FAQ"));
        setup.rest().add(faqHome);
        FAQHomePage homePage = new FAQHomePage(homeReference);
        homePage.gotoPage();

        // Add FAQ entry
        FAQEntryEditPage entryPage = homePage.addFAQEntry(NESTED_QUESTION);
        entryPage.setAnswer("new content");
        ViewPage vp = entryPage.clickSaveAndView();

        // Go back to the home page by clicking in the breadcrumb (this verifies that the new entry has the FAQ home
        // specified in the breadcrumb).
        vp.clickBreadcrumbLink(homeReference.getLastSpaceReference().getName());

        // Assert Livetable:
        // - verify that the Translation has been applied by checking the Translated livetable column name
        // - verify that the Livetable contains our new FAQ entry
        assertTrue(homePage.getFAQLiveTable().hasRow("Question", NESTED_QUESTION + "?"));

        // A FAQ needs its own search page to search its entries.
        setup.rest().savePage(new DocumentReference("FAQSearch", homeReference.getLastSpaceReference()),
            "{{include reference=\"FAQCode.FAQSearch\"/}}", "");
        nestedHomePage = homePage;
    }

    /**
     * Verify that searching from each FAQ home only lists the entries of that FAQ. The answers of the entries of both
     * FAQs created by the previous tests contain the searched text.
     */
    @Test
    @Order(3)
    void searchFAQEntry(TestUtils setup, TestConfiguration testConfiguration) throws Exception
    {
        new SolrTestUtils(setup, testConfiguration.getServletEngine()).waitEmptyQueue();

        FAQHomePage homePage = FAQHomePage.DEFAULT_FAQ_HOME_PAGE;
        homePage.gotoPage();
        List<String> titles =
            homePage.searchFAQ("content").getSearchResults().stream().map(SolrSearchResult::getTitle).toList();

        assertEquals(List.of(QUESTION + "?"), titles);

        nestedHomePage.gotoPage();
        titles = nestedHomePage.searchFAQ("content").getSearchResults().stream().map(SolrSearchResult::getTitle)
            .toList();
        assertEquals(List.of(NESTED_QUESTION + "?"), titles);
    }

    @Test
    @Order(4)
    void editFAQEntry()
    {
        FAQHomePage homePage = FAQHomePage.DEFAULT_FAQ_HOME_PAGE;
        homePage.gotoPage();

        FAQEntryEditPage entryPage = homePage.editFAQEntry(QUESTION);
        assertEquals("content", entryPage.getAnswer());
        entryPage.setAnswer("edited content");
        ViewPage vp = entryPage.clickSaveAndView();

        assertTrue(vp.getContent().contains("edited content"));
    }

    @Test
    @Order(5)
    void deleteFAQEntry(TestUtils setup) throws Exception
    {
        FAQHomePage homePage = FAQHomePage.DEFAULT_FAQ_HOME_PAGE;
        homePage.gotoPage();

        homePage.deleteFAQEntry(QUESTION);

        assertFalse(setup.pageExists(FAQ_SPACE, QUESTION));
        homePage.gotoPage();
        assertFalse(homePage.getFAQLiveTable().hasRow("Question", QUESTION + "?"));
    }

    /**
     * Verify that a simple user can reach the FAQ from the Applications Panel, and add, edit and delete a FAQ entry.
     */
    @Test
    @Order(6)
    void manageFAQEntryAsSimpleUser(TestUtils setup) throws Exception
    {
        String question = "Question de FAQUser";
        setup.createUserAndLogin("FAQUser", "FAQUserPassword");

        FAQHomePage homePage = gotoFAQHomeFromApplicationsPanel();
        FAQEntryEditPage entryPage = homePage.addFAQEntry(question);
        entryPage.setAnswer("user content");
        entryPage.clickSaveAndView();

        homePage.gotoPage();
        entryPage = homePage.editFAQEntry(question);
        assertEquals("user content", entryPage.getAnswer());
        entryPage.setAnswer("edited user content");
        ViewPage vp = entryPage.clickSaveAndView();
        assertTrue(vp.getContent().contains("edited user content"));

        homePage.gotoPage();
        homePage.deleteFAQEntry(question);
        assertFalse(setup.pageExists(FAQ_SPACE, question));
        homePage.gotoPage();
        assertFalse(homePage.getFAQLiveTable().hasRow("Question", question + "?"));
    }

    /**
     * Verify that the {@code faq} macro, called from a page that is not a FAQ home, lists only the entries matching
     * its space and tag filter.
     */
    @Test
    @Order(7)
    void filterFAQEntriesByTag(TestUtils setup, TestReference testReference) throws Exception
    {
        setup.loginAsSuperAdmin();
        DocumentReference taggedEntry = new DocumentReference("Tagged", testReference.getLastSpaceReference());
        addFAQEntry(setup, taggedEntry, "Tagged question");
        Object tags = setup.rest().object(taggedEntry, "XWiki.TagClass");
        tags.getProperties().add(TestUtils.RestTestUtils.property("tags", "faqtag"));
        setup.rest().add(tags);
        addFAQEntry(setup, new DocumentReference("Untagged", testReference.getLastSpaceReference()),
            "Untagged question");

        String space = setup.serializeLocalReference(testReference.getLastSpaceReference());
        setup.rest().savePage(testReference, String.format("{{faq filter=\"space=%s&tag=faqtag\"/}}", space), "");

        assertTrue(FAQMacroPage.gotoPage(testReference).getFAQLiveTable()
            .hasExactRows("Question", List.of("Tagged question?")));
    }

    private void addFAQEntry(TestUtils setup, DocumentReference reference, String question) throws Exception
    {
        setup.rest().savePage(reference, "", question);
        Object entry = setup.rest().object(reference, FAQ_CLASS);
        entry.getProperties().add(TestUtils.RestTestUtils.property("answer", "answer"));
        setup.rest().add(entry);
    }

    private FAQHomePage gotoFAQHomeFromApplicationsPanel()
    {
        ViewPage vp = ApplicationsPanel.gotoPage().clickApplication("FAQ");

        // Verify we're on the right page!
        FAQHomePage homePage = FAQHomePage.DEFAULT_FAQ_HOME_PAGE;
        assertEquals(homePage.getSpaces(), vp.getMetaDataValue("space"));
        assertEquals(homePage.getPage(), vp.getMetaDataValue("page"));
        return homePage;
    }
}
