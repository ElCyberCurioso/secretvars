package secretvars.burp;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.core.ByteArray;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.ui.Selection;
import burp.api.montoya.ui.editor.EditorOptions;
import burp.api.montoya.ui.editor.RawEditor;
import burp.api.montoya.ui.editor.extension.EditorCreationContext;
import burp.api.montoya.ui.editor.extension.ExtensionProvidedHttpRequestEditor;
import burp.api.montoya.ui.editor.extension.HttpRequestEditorProvider;
import secretvars.core.Http1Rewriter;
import secretvars.core.PlaceholderEngine;
import secretvars.core.SecretStore;
import secretvars.core.Substitution;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Pestaña de solo lectura "SecretVars" dentro de los editores de petición, visible cuando la
 * petición contiene marcadores. Muestra la petición tal y como se enviaría y qué variables se
 * resuelven. Por defecto enmascara los valores.
 */
public final class ResolvedRequestEditorProvider implements HttpRequestEditorProvider
{
    private static final String MASK = "********";
    private static final Color PROBLEM = new Color(0xd9534f);
    private static final Color WARNING = new Color(0xf0ad4e);

    private final MontoyaApi api;
    private final SecretStore store;

    public ResolvedRequestEditorProvider(MontoyaApi api, SecretStore store)
    {
        this.api = api;
        this.store = store;
    }

    @Override
    public ExtensionProvidedHttpRequestEditor provideHttpRequestEditor(EditorCreationContext creationContext)
    {
        return new ResolvedEditor();
    }

    private final class ResolvedEditor implements ExtensionProvidedHttpRequestEditor
    {
        private final RawEditor raw = api.userInterface().createRawEditor(EditorOptions.READ_ONLY);
        // Una etiqueta por tipo de mensaje: Burp desactiva el HTML en los componentes de las extensiones.
        private final JLabel resolved = new JLabel(" ");
        private final JLabel masked = new JLabel("Valores enmascarados; sin aplicar modificadores");
        private final JLabel problems = new JLabel();
        private final JLabel warnings = new JLabel();
        private final JCheckBox reveal = new JCheckBox("Mostrar valores reales");
        private final JPanel panel = new JPanel(new BorderLayout());
        private HttpRequestResponse current;

        ResolvedEditor()
        {
            JPanel top = new JPanel(new BorderLayout(10, 0));
            top.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            JPanel status = new JPanel();
            status.setLayout(new BoxLayout(status, BoxLayout.Y_AXIS));
            problems.setForeground(PROBLEM);
            warnings.setForeground(WARNING);
            status.add(resolved);
            status.add(masked);
            status.add(problems);
            status.add(warnings);
            describe(null, List.of());
            top.add(status, BorderLayout.CENTER);
            top.add(reveal, BorderLayout.EAST);
            reveal.addActionListener(e -> render());
            panel.add(top, BorderLayout.NORTH);
            panel.add(raw.uiComponent(), BorderLayout.CENTER);
        }

        @Override
        public HttpRequest getRequest()
        {
            // Solo lectura: se devuelve siempre la petición original con sus marcadores.
            return current == null ? null : current.request();
        }

        @Override
        public void setRequestResponse(HttpRequestResponse requestResponse)
        {
            current = requestResponse;
            render();
        }

        @Override
        public boolean isEnabledFor(HttpRequestResponse requestResponse)
        {
            try
            {
                return requestResponse != null && requestResponse.request() != null
                        && PlaceholderEngine.mayContain(requestResponse.request().toByteArray().getBytes());
            }
            catch (Throwable t)
            {
                return false;
            }
        }

        @Override
        public String caption()
        {
            return "SecretVars";
        }

        @Override
        public Component uiComponent()
        {
            return panel;
        }

        @Override
        public Selection selectedData()
        {
            return raw.selection().orElse(null);
        }

        @Override
        public boolean isModified()
        {
            return false;
        }

        private void render()
        {
            if (current == null || current.request() == null)
            {
                raw.setContents(ByteArray.byteArray(new byte[0]));
                describe(null, List.of());
                return;
            }
            HttpRequest request = current.request();
            boolean show = reveal.isSelected();
            Function<String, String> lookup = show ? store::lookup : n -> store.lookup(n) == null ? null : MASK;

            Http1Rewriter.Result r = Http1Rewriter.rewrite(request.toByteArray().getBytes(), request.bodyOffset(), lookup, show);
            raw.setContents(ByteArray.byteArray(r.bytes()));
            describe(r.stats(), r.warnings());
        }

        /** @param s resultado de la sustitución, o null si no hay petición */
        private void describe(Substitution s, List<String> notices)
        {
            List<String> wrong = new ArrayList<>();
            if (s != null)
            {
                if (!s.missing().isEmpty())
                {
                    wrong.add("No definidas: " + String.join(", ", s.missing()));
                }
                wrong.addAll(s.errors());
            }
            resolved.setText(s == null ? " " : s.used().isEmpty() ? "Ninguna variable resuelta"
                    : "Resueltas: " + String.join(", ", s.used()));
            masked.setVisible(s != null && s.changed() && !reveal.isSelected());
            show(problems, wrong);
            show(warnings, notices);
        }

        private void show(JLabel label, List<String> messages)
        {
            String text = String.join("  |  ", messages);
            label.setText(text);
            label.setToolTipText(text.isEmpty() ? null : text); // por si no cabe en el ancho del editor
            label.setVisible(!text.isEmpty());
        }
    }
}
