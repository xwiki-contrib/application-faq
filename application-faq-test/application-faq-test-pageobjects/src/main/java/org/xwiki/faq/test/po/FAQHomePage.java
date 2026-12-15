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

import java.util.Arrays;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.xwiki.model.EntityType;
import org.xwiki.model.reference.DocumentReference;
import org.xwiki.model.reference.EntityReference;
import org.xwiki.model.reference.WikiReference;
import org.xwiki.search.test.po.SolrSearchPage;
import org.xwiki.test.ui.po.DeletePageConfirmationPage;
import org.xwiki.test.ui.po.LiveTableElement;
import org.xwiki.test.ui.po.ViewPage;

/**
 * Represents actions that can be done on a FAQ home page.
 *
 * @version $Id$
 * @since 4.3M2
 */
public class FAQHomePage extends ViewPage
{
    /**
     * Main wiki id.
     */
    public static final String MAIN_WIKI = "xwiki";

    /**
     * FAQ home page document reference.
     */
    public static final FAQHomePage DEFAULT_FAQ_HOME_PAGE = new FAQHomePage(
        new DocumentReference(MAIN_WIKI, Arrays.asList("FAQ"), "WebHome"));

    private static final String SEARCH_FORM_XPATH = "//div[contains(@class, 'search-faq')]";

    private EntityReference homeReference;


    /**
     * @param homeReference the reference to the home page where the FAQ app is installed (several versions of the FAQ
     *        app can be installed in the same wiki)
     */
    public FAQHomePage(EntityReference homeReference)
    {
        this.homeReference = homeReference;
    }

    /**
     * Opens the home page.
     */
    public void gotoPage()
    {
        getUtil().gotoPage(this.homeReference);
    }

    /**
     * @return the String reference to the space where the FAQ app is installed (e.g. "{@code Space1.Space2})
     * @since 7.2RC1
     */
    public String getSpaces()
    {
        return getUtil().serializeReference(
            this.homeReference.extractReference(EntityType.SPACE).removeParent(new WikiReference(MAIN_WIKI)));
    }

    /**
     * @return the name of the home page where the FAQ app is installed (e.g. "{@code WebHome})
     */
    public String getPage()
    {
        return this.homeReference.getName();
    }

    /**
     * @param faqName the name of the FAQ entry to add
     * @return the new FAQ entry page
     */
    public FAQEntryEditPage addFAQEntry(String faqName)
    {
        WebElement faqNameField = getDriver().findElement(By.name("question"));
        WebElement faqNameButton = getDriver().findElement(By.xpath(
            "//div[contains(@class, 'faq-link add-faq')]//input[contains(@class, 'btn btn-success')]"));
        faqNameField.clear();
        faqNameField.sendKeys(faqName);
        faqNameButton.click();
        return new FAQEntryEditPage();
    }

    /**
     * @return the FAQ livetable element
     */
    public LiveTableElement getFAQLiveTable()
    {
        LiveTableElement lt = new LiveTableElement("faqs");
        lt.waitUntilReady();
        return lt;
    }

    /**
     * Opens the edit form of a FAQ entry from the FAQ livetable.
     *
     * @param question the question of the FAQ entry, without the trailing question mark
     * @return the edit page of the FAQ entry
     * @since 8.5.0
     */
    public FAQEntryEditPage editFAQEntry(String question)
    {
        clickFAQEntryAction(question, "edit");
        return new FAQEntryEditPage();
    }

    /**
     * Deletes a FAQ entry from the FAQ livetable and waits until the deletion is done.
     *
     * @param question the question of the FAQ entry, without the trailing question mark
     * @since 8.5.0
     */
    public void deleteFAQEntry(String question)
    {
        clickFAQEntryAction(question, "delete");
        new DeletePageConfirmationPage().confirmDeletePage().waitUntilFinished();
    }

    /**
     * Searches the FAQ entries of this FAQ with the "Search FAQ" form.
     *
     * @param text the text to search for
     * @return the search results page
     * @since 8.5.0
     */
    public SolrSearchPage searchFAQ(String text)
    {
        WebElement searchField = getDriver().findElement(By.xpath(SEARCH_FORM_XPATH + "//input[@name = 'text']"));
        searchField.clear();
        searchField.sendKeys(text);
        getDriver().findElement(By.xpath(SEARCH_FORM_XPATH + "//input[@type = 'submit']")).click();
        return new SolrSearchPage();
    }

    private void clickFAQEntryAction(String question, String action)
    {
        getFAQLiveTable();
        getDriver().findElement(By.xpath(String.format(
            "//tbody[@id = 'faqs-display']/tr[td//a[. = '%s?']]//a[contains(@class, 'action%s')]", question, action)))
            .click();
    }
}
