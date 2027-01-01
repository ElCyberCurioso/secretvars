package secretvars.ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridLayout;

/**
 * Texto de ayuda de varias líneas, una etiqueta por línea.
 *
 * No se usa HTML porque Burp lo desactiva en los componentes de las extensiones (propiedad
 * "html.disable") y las etiquetas mostrarían el código fuente.
 */
final class TextLines extends JPanel
{
    TextLines(String... lines)
    {
        super(new GridLayout(0, 1, 0, 2));
        for (String line : lines)
        {
            add(new JLabel(line));
        }
    }
}
