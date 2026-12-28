package org.openmrs.module.htmlformentry.widget;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;

import org.junit.Test;
import org.openmrs.module.htmlformentry.FormEntryContext;

/**
 *
 */
public class RemoteJsonAutocompleteWidgetTest {
	
	@Test
	public void testGenerateHtml() throws Exception {
		RemoteJsonAutocompleteWidget widget = new RemoteJsonAutocompleteWidget("drug.form");
		
		FormEntryContext fec = mock(FormEntryContext.class);
		when(fec.getFieldName(widget)).thenReturn("w17");
		
		String html = widget.generateHtml(fec);
		assertThat(html, containsString("<input id=\"w17-display\"/>"));
		assertThat(html, containsString("<input id=\"w17-value\" type=\"hidden\" name=\"w17\"/>"));
		assertThat(html, containsString("var displayTemplatew17 = htmlForm.compileMustacheTemplate('{{label}}');"));
		assertThat(html, containsString("var valueTemplatew17 = htmlForm.compileMustacheTemplate('{{value}}');"));
	}
	
	@Test
	public void testGenerateHtmlWithCustomTemplates() {
		RemoteJsonAutocompleteWidget widget = new RemoteJsonAutocompleteWidget("drug.form");
		widget.setDisplayTemplate("{{name}} ('{{dosageForm.display}}')\n\"{{strength}}\"");
		widget.setValueTemplate("Drug:{{id}}");
		
		FormEntryContext fec = mock(FormEntryContext.class);
		when(fec.getFieldName(widget)).thenReturn("w18");
		
		String html = widget.generateHtml(fec);
		assertThat(html, containsString(
		    "var displayTemplatew18 = htmlForm.compileMustacheTemplate('{{name}} (\\'{{dosageForm.display}}\\')\\n\\\"{{strength}}\\\"');"));
		assertThat(html, containsString("var valueTemplatew18 = htmlForm.compileMustacheTemplate('Drug:{{id}}');"));
		assertThat(html, containsString("source: 'drug.form'"));
		assertThat(html, containsString("displayTemplatew18(ui.item)"));
		assertThat(html, containsString("valueTemplatew18(ui.item)"));
	}
	
	@Test
	public void testViewModeAndGetValue() {
		RemoteJsonAutocompleteWidget widget = new RemoteJsonAutocompleteWidget("drug.form");
		widget.setInitialValue(new Option("Aspirin 100mg", "Drug:42", true));
		
		FormEntryContext viewContext = mock(FormEntryContext.class);
		when(viewContext.getMode()).thenReturn(FormEntryContext.Mode.VIEW);
		assertEquals("Aspirin 100mg", widget.generateHtml(viewContext));
		
		FormEntryContext enterContext = mock(FormEntryContext.class);
		when(enterContext.getFieldName(widget)).thenReturn("w19");
		HttpServletRequest request = mock(HttpServletRequest.class);
		when(request.getParameter("w19")).thenReturn("Drug:42");
		assertEquals("Drug:42", widget.getValue(enterContext, request));
	}
	
}
