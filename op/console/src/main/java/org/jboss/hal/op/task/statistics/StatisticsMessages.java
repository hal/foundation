/*
 *  Copyright 2024 Red Hat
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.jboss.hal.op.task.statistics;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the statistics task. The task enables or disables the {@code statistics-enabled} attribute of all resources
 * that have this attribute.
 */
@MessageBundle(namespace = "hal")
public interface StatisticsMessages {

    /** @return the singleton instance of this bundle. */
    static StatisticsMessages statisticsMsg() {
        return StatisticsMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ shared

    /** Label of the buttons that set the statistics-enabled attribute (or a system property) to true. */
    @Message("True")
    String trueValue();

    /** Label of the buttons that set the statistics-enabled attribute (or a system property) to false. */
    @Message("False")
    String falseValue();

    /** Header of the table column with the expressions, and label of the input field for a new expression. */
    @Message("Expression")
    String expression();

    /** Title of the modal dialog and the menu item that add a new expression. */
    @Message("New expression")
    String newExpression();

    // ------------------------------------------------------ expressions section

    /** Title of the section with the expressions used by the statistics-enabled attributes. */
    @Message("Expressions")
    String expressionsTitle();

    /**
     * Description of the expressions section. {attribute} is the name of the attribute (statistics-enabled) and must
     * not be translated.
     */
    @Message("Expressions found in the <code>{attribute}</code> attributes. The table also shows whether a system "
            + "property has been defined for the expression and, if so, what its value is. Use the buttons to add, "
            + "remove, and change the values of the system properties.")
    SafeHtml expressionsDescription(String attribute);

    /** Header of the table column with the system properties for the expressions. */
    @Message("System property")
    String systemPropertyColumn();

    /** Screen reader text of the table column with the first action button. */
    @Message("First action")
    String firstActionColumn();

    /** Screen reader text of the table column with the second action button. */
    @Message("Second action")
    String secondActionColumn();

    /** Shown in the system property column if no system property is defined for an expression. */
    @Message("undefined")
    String undefined();

    // ------------------------------------------------------ new expression modal

    /** Validation message shown when the entered expression is not valid. */
    @Message("Not a valid expression")
    String invalidExpression();

    /**
     * Description in the modal dialog that adds a new expression. {example} is an example expression and must not be
     * translated.
     */
    @Message("Please enter a valid expression as <code>{example}</code>.")
    SafeHtml enterValidExpression(String example);

    /** Label of the button that confirms the new expression. */
    @Message("Ok")
    String ok();

    // ------------------------------------------------------ resources section

    /** Title of the section with the resources that have a statistics-enabled attribute. */
    @Message("Resources")
    String resourcesTitle();

    /**
     * Description of the resources section. {attribute} is the name of the attribute (statistics-enabled) and must not
     * be translated.
     */
    @Message("Resources with a <code>{attribute}</code> attribute and its current value. Use the toolbar to select and "
            + "filter the resources. You can change the values of all selected resources using the buttons in the "
            + "toolbar. Alternatively, you can also modify the attribute for each resource individually. If the "
            + "<code>{attribute}</code> attribute does not support expressions, the expression dropdown is omitted.")
    SafeHtml resourcesDescription(String attribute);

    /** Header of the table column with the resource addresses. */
    @Message("Resource")
    String resourceColumn();

    /** Header of the table column with the current value of the statistics-enabled attribute. */
    @Message("Statistics enabled")
    String statisticsEnabledColumn();

    /** Screen reader text of the table column with the button that sets the attribute to true. */
    @Message("True action")
    String trueActionColumn();

    /** Screen reader text of the table column with the button that sets the attribute to false. */
    @Message("False action")
    String falseActionColumn();

    /** Screen reader text of the table column with the expression dropdown. */
    @Message("Expression dropdown")
    String expressionDropdownColumn();

    /** Screen reader text of the table column with the row selection checkboxes. */
    @Message("Row select")
    String rowSelectColumn();

    /** Menu item of the bulk selection that deselects all resources. */
    @Message("Select none")
    String selectNone();

    /** Menu item of the bulk selection that selects the filtered resources. {count} is the number of filtered resources. */
    @Message("Select filtered ({count})")
    String selectFiltered(int count);

    /** Menu item of the bulk selection that selects all resources. {count} is the number of all resources. */
    @Message("Select all ({count})")
    String selectAll(int count);

    /** Initial text of the menu item of the bulk selection that selects the filtered resources. */
    @Message("Select filtered")
    String selectFilteredInitial();

    /** Initial text of the menu item of the bulk selection that selects all resources. */
    @Message("Select all")
    String selectAllInitial();

    /** Text of the bulk selection toggle. {count} is the number of selected resources. */
    @Message("{count} selected")
    String selected(int count);

    /** Placeholder of the search input that filters the resources by address. */
    @Message("Filter by resource")
    String filterByResource();

    /** Accessible label of the expression dropdown of a resource. {resource} is the resource address. */
    @Message("Expressions for {resource}")
    String expressionsFor(String resource);

    // ------------------------------------------------------ filter values

    /** Filter value: the statistics-enabled attribute is true. */
    @Message("True")
    String filterTrue();

    /** Filter value: the statistics-enabled attribute is false. */
    @Message("False")
    String filterFalse();

    /** Filter value: the statistics-enabled attribute is an expression. */
    @Message("Expression")
    String filterExpression();

    /** Filter value: the statistics-enabled attribute is not an expression. */
    @Message("No expression")
    String filterNoExpression();

    // ------------------------------------------------------ notifications

    /** Title of the notification shown after all selected resources have been updated. */
    @Message("{count, plural, one {# resource updated} other {# resources updated}}")
    String resourcesUpdatedTitle(int count);

    /** Description of the notification shown after all selected resources have been updated. */
    @Message("{count, plural, one {# resource has been successfully updated.} "
            + "other {# resources have been successfully updated.}}")
    String resourcesUpdated(int count);

    /**
     * Title of the warning shown if only some of the selected resources have been updated. {updated} is the number of
     * updated resources, {selected} the number of selected resources.
     */
    @Message("{updated} / {selected, plural, one {# resource updated} other {# resources updated}}")
    String resourcesPartiallyUpdatedTitle(int updated, int selected);

    /**
     * Description of the warning shown if only some of the selected resources have been updated. {updated} is the
     * number of updated resources, {skipped} the number of resources that do not support expressions.
     */
    @Message("{updated, plural, one {# resource has been updated.} other {# resources have been updated.}} "
            + "{skipped, plural, one {# resource has not been updated because it does not support expressions.} "
            + "other {# resources have not been updated because they do not support expressions.}}")
    String resourcesPartiallyUpdated(int updated, int skipped);

    /** Title of the notification shown when updating one or more resources failed. */
    @Message("Failed to update resources")
    String updateFailedTitle();

    /** Description of the notification shown when updating several resources failed. {count} is the number of resources. */
    @Message("{count, plural, one {An error occurred while updating # resource.} "
            + "other {An error occurred while updating # resources.}}")
    String updateFailed(int count);

    /** Title of the notification shown after a single resource has been updated. */
    @Message("Resources updated")
    String resourceUpdatedTitle();

    /** Description of the notification shown after a single resource has been updated. {resource} is the address. */
    @Message("{resource} has been successfully updated.")
    String resourceUpdated(String resource);

    /** Description of the notification shown when updating a single resource failed. {resource} is the address. */
    @Message("An error occurred while updating {resource}.")
    String resourceUpdateFailed(String resource);
}
