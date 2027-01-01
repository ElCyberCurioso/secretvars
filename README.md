<div align="center">

# SecretVars

**Tus credenciales, fuera de tus peticiones.**

La extensión de Burp Suite que guarda tokens, API keys y contraseñas en un único sitio<br>
y los inserta en cada petición justo en el momento de enviarla.

[![Build](https://github.com/ElCyberCurioso/secretvars/actions/workflows/build.yml/badge.svg)](https://github.com/ElCyberCurioso/secretvars/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/ElCyberCurioso/secretvars?label=release)](https://github.com/ElCyberCurioso/secretvars/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Java 17+](https://img.shields.io/badge/java-17%2B-orange)
![Burp Montoya API](https://img.shields.io/badge/Burp-Montoya%20API-ff6633)

[Funcionalidades](#funcionalidades) ·
[Instalación](#instalación) ·
[Primeros pasos](#primeros-pasos) ·
[Referencia](#referencia) ·
[Seguridad](#seguridad-y-privacidad) ·
[Preguntas frecuentes](#preguntas-frecuentes)

<br>

<img src="docs/images/repeater.png" alt="Repeater de Burp: la petición contiene los marcadores jwt_admin y api_key, y la respuesta muestra que el servidor ha recibido los valores reales" width="900">

<sub>A la izquierda, lo que tú ves y guardas. A la derecha, lo que el servidor ha recibido de verdad.</sub>

</div>

## ¿Por qué SecretVars?

En una auditoría, el mismo token acaba copiado en decenas de pestañas de Repeater. Cuando caduca, toca
buscarlo y pegarlo otra vez en todas. Y cada captura de pantalla que va al informe es una oportunidad de
filtrar una credencial.

Con SecretVars escribes `{{secret:jwt_admin}}` una vez y te olvidas:

| Sin SecretVars                                            | Con SecretVars                                                     |
|-----------------------------------------------------------|--------------------------------------------------------------------|
| El token caduca y hay que editar cada pestaña             | Cambias el valor una vez y todas las pestañas usan el nuevo        |
| Las credenciales quedan a la vista en Repeater            | En el editor solo aparece el nombre de la variable                 |
| Hay que tacharlas en cada captura de la petición          | Los secretos que has definido ya no aparecen en ella               |
| Codificas en Base64 o URL a mano, fuera de la petición    | Añades `\|b64` o `\|url` al marcador                               |
| Mezclas claves de distintos clientes                      | Cada proyecto guarda las suyas, separadas de las globales          |

## Funcionalidades

### Todos tus secretos en una pestaña

Crea, edita y consulta tus variables desde la pestaña **SecretVars** de Burp. Los valores aparecen
enmascarados, y de un vistazo ves cuántas veces se ha usado cada secreto y cuándo fue la última.

<img src="docs/images/panel.png" alt="Pestaña SecretVars: tabla de secretos con valores enmascarados, ámbito, descripción y número de usos, y ajustes por herramienta" width="900">

Tú decides en qué herramientas actúa: Repeater, Intruder, Proxy, Scanner, Sequencer, otras extensiones… O la
desactivas por completo con una sola casilla.

### ¿Token caducado? Actualízalo desde la respuesta

Repite el login, selecciona el token nuevo en la respuesta y elige
**Extensions › SecretVars › Actualizar valor con la selección**.

<img src="docs/images/menu-contextual.png" alt="Menú contextual sobre una respuesta de login: Extensions, SecretVars, Actualizar valor con la selección, jwt_admin" width="900">

Vuelve a cualquier pestaña y envía. La petición no ha cambiado, pero el servidor ya recibe el token nuevo:

<img src="docs/images/token-renovado.png" alt="La misma petición de Repeater, sin editar: la respuesta muestra que el servidor ha recibido el token nuevo" width="900">

### Comprueba qué vas a enviar

Cuando una petición contiene marcadores, el editor añade una pestaña **SecretVars** junto a *Pretty*, *Raw* y
*Hex*. Muestra la petición resuelta, qué variables se han encontrado y cuáles faltan por definir. Los valores van
enmascarados hasta que marques **Mostrar valores reales**.

<img src="docs/images/vista-resuelta.png" alt="Pestaña SecretVars del editor de peticiones: variables resueltas jwt_admin y api_key, con sus valores enmascarados" width="580">

### Y además

- **Convierte una selección en secreto.** Selecciona una credencial en la petición y SecretVars la guarda y la
  cambia por su marcador.
- **Modificadores encadenables.** Codifica el valor al vuelo en URL, Base64, hexadecimal o JSON.
- **Secretos de proyecto y globales.** Separa las credenciales de cada cliente de las que usas siempre.
- **`Content-Length` siempre correcto.** Se recalcula al sustituir, pero se respeta si lo has manipulado a
  propósito, por ejemplo en pruebas de *request smuggling*.
- **HTTP/1.x y HTTP/2.** En HTTP/1.x, todo lo que no sea un marcador se conserva byte a byte.
- **No interrumpe tu trabajo.** Si algo falla, la petición sale sin modificar; nunca se bloquea el tráfico.

## Instalación

**1. Descarga el JAR.** Lo tienes en la
[última versión publicada](https://github.com/ElCyberCurioso/secretvars/releases/latest), con el nombre
`SecretVars-x.y.z.jar`.

**2. Cárgalo en Burp.** Ve a **Extensions › Installed › Add**, elige el tipo **Java** y selecciona el JAR.

**3. Listo.** Verás la pestaña **SecretVars** en la barra principal.

| Requisito  | Detalle                                                                               |
|------------|---------------------------------------------------------------------------------------|
| Burp Suite | Professional o Community, 2023.x o posterior. Comprobado con Community 2026.8         |
| Java       | El que incluye Burp (17 o superior). No hay que instalar nada más                      |

## Primeros pasos

1. Abre la pestaña **SecretVars** y pulsa **Añadir**. Ponle un nombre, por ejemplo `jwt`, pega el valor y guarda.

   <img src="docs/images/nuevo-secreto.png" alt="Diálogo Nuevo secreto con los campos nombre, ámbito, valor y descripción, y el marcador resultante" width="580">

2. En Repeater, escribe el marcador donde iría el token:

   ```http
   Authorization: Bearer {{secret:jwt}}
   ```

   También puedes insertarlo con clic derecho › **Extensions › SecretVars › Insertar variable**.
3. Envía. El servidor recibe el token y tu pestaña sigue mostrando `{{secret:jwt}}`.

### Un ejemplo completo

Con `jwt` = `eyJhbGciOi...` y `password` = `S3cr3t!`, esto es lo que guardas en Repeater:

```http
POST /api/login?debug={{secret:password|url}} HTTP/1.1
Host: target.local
Authorization: Bearer {{secret:jwt}}
Content-Type: application/json
Content-Length: 45

{"user":"admin","pass":"{{secret:password}}"}
```

Y esto es lo que recibe el servidor, con `Content-Length` ya ajustado:

```http
POST /api/login?debug=S3cr3t%21 HTTP/1.1
Host: target.local
Authorization: Bearer eyJhbGciOi...
Content-Type: application/json
Content-Length: 33

{"user":"admin","pass":"S3cr3t!"}
```

## Referencia

### Marcadores

```
{{secret:NOMBRE}}
{{secret:NOMBRE|mod1|mod2}}
```

- El nombre admite letras, dígitos, `_`, `-` y `.`, y distingue mayúsculas de minúsculas.
- Funciona en la línea de petición (ruta y query), en los nombres y valores de las cabeceras y en el cuerpo.

### Modificadores

Ejemplos con el valor `a"b?>~/1`:

| Modificador | Qué hace                                             | Resultado           |
|-------------|------------------------------------------------------|---------------------|
| `url`       | Percent-encoding de todo salvo `A-Z a-z 0-9 - _ . ~` | `a%22b%3F%3E~%2F1`  |
| `b64`       | Base64 estándar                                      | `YSJiPz5+LzE=`      |
| `b64url`    | Base64 URL-safe sin relleno, como en los JWT         | `YSJiPz5-LzE`       |
| `hex`       | Hexadecimal en minúsculas                            | `6122623f3e7e2f31`  |
| `json`      | Escapado para ir dentro de una cadena JSON           | `a\"b?>~/1`         |

Se aplican de izquierda a derecha: `{{secret:creds|b64|url}}` codifica primero en Base64 y después en URL. Para
autenticación básica, guarda `usuario:contraseña` en `creds` y usa `Authorization: Basic {{secret:creds|b64}}`.

### Ámbitos

| Ámbito       | Dónde se guarda                 | Para qué                                      |
|--------------|---------------------------------|-----------------------------------------------|
| **Proyecto** | Fichero de proyecto `.burp`     | Credenciales y tokens de una auditoría        |
| **Global**   | Preferencias de usuario de Burp | Claves que reutilizas en todos los proyectos  |

Si un nombre existe en ambos, **gana el de Proyecto** y el global aparece como «anulado».

> [!NOTE]
> En un proyecto temporal (el único tipo disponible en Burp Community), los secretos de ámbito Proyecto duran
> lo que dure la sesión. Usa el ámbito Global para conservarlos.

### Menú contextual

Clic derecho › **Extensions › SecretVars** en cualquier editor de mensajes:

| Opción                              | Dónde                                     | Qué hace                                                       |
|-------------------------------------|-------------------------------------------|----------------------------------------------------------------|
| **Insertar variable**               | Peticiones editables                      | Inserta el marcador en el cursor o sustituye la selección      |
| **Convertir selección en secreto…** | Peticiones editables                      | Crea el secreto y cambia la selección por su marcador          |
| **Crear secreto con la selección…** | Respuestas y visores de solo lectura      | Crea el secreto con el texto seleccionado                      |
| **Actualizar valor con la selección** | Cualquier editor, incluidas las respuestas | Asigna el texto seleccionado a un secreto existente          |

<details>
<summary><b>Comportamiento en casos especiales</b></summary>

<br>

- **Variable no definida o modificador desconocido**: el marcador se envía tal cual y se registra un aviso, una
  sola vez, en la pestaña *Output* de la extensión.
- **`Content-Length`**: se recalcula si hay una única cabecera y su valor coincidía con el cuerpo original. Si no
  coincidía o hay varias, no se toca.
- **`Transfer-Encoding: chunked`**: si el marcador está en el cuerpo, los tamaños de chunk no se recalculan; se
  registra un aviso.
- **HTTP/1.x**: se conservan el orden y el formato de las cabeceras, los duplicados y los bytes no ASCII.
- **HTTP/2**: se usa la API estructurada de Burp (ruta, cabeceras y cuerpo) para mantener el protocolo.
- **Valores**: se insertan en UTF-8. La sustitución no es recursiva.
- **Scanner e Intruder**: si un payload queda pegado a un marcador (`{{secret:token}}'`), el marcador se resuelve
  igualmente y el payload queda pegado al valor real.

</details>

## Seguridad y privacidad

SecretVars mantiene las credenciales fuera de los editores y de sus propios registros, que solo contienen
nombres de variable. Tampoco hace conexiones por su cuenta: solo modifica las peticiones que ya envía Burp.

> [!IMPORTANT]
> **No es un gestor de contraseñas.** Ten en cuenta dos cosas:
>
> - Los valores se guardan **sin cifrar** en el fichero `.burp` o en las preferencias de Burp. Trata ambos como
>   material sensible.
> - Las peticiones ya enviadas (Logger, historial del Proxy, resultados de Intruder y Scanner) **sí contienen el
>   valor real**, porque es lo que recibe el servidor. Una respuesta también puede reflejarlo.

El modelo de seguridad completo y la forma de comunicar una vulnerabilidad están en [SECURITY.md](SECURITY.md).

## Preguntas frecuentes

**¿Tengo que editar mis pestañas cuando cambio un valor?**
No. El siguiente envío de cualquier pestaña usa el valor vigente en ese momento.

**¿Interfiere con mis payloads de SSTI?**
No. Solo se reconoce el prefijo exacto `{{secret:`; algo como `{{7*7}}` se envía intacto.

**¿Puedo compartir una petición de Repeater con un compañero?**
Sí: la petición lleva el marcador, no el valor. Tu compañero necesitará definir un secreto con el mismo nombre.
No compartas el fichero `.burp` si contiene secretos de ámbito Proyecto.

**¿Puedo desactivarla un momento?**
Sí, con la casilla **Sustitución activada**. También puedes excluir herramientas concretas.

**He escrito mal el nombre de una variable, ¿qué se envía?**
El marcador literal. Encontrarás un aviso en la pestaña *Output* de la extensión.

## Desarrollo

¿Quieres proponer una mejora o corregir un error? Empieza por [CONTRIBUTING.md](CONTRIBUTING.md). Los cambios de
cada versión están en [CHANGELOG.md](CHANGELOG.md).

<details>
<summary><b>Compilar, probar y publicar</b></summary>

<br>

Necesitas un JDK 17 o superior; Gradle se descarga solo. En Windows usa `gradlew.bat`.

```bash
git clone https://github.com/ElCyberCurioso/secretvars.git
cd secretvars
./gradlew build                 # compila, ejecuta las pruebas y genera el JAR en build/libs/
./gradlew coreTests             # motor de sustitución, reescritura HTTP/1 y almacén
./gradlew handlerSimulation     # flujo Repeater -> HttpHandler con una API Montoya simulada
```

| Ruta                         | Contenido                                                     |
|------------------------------|---------------------------------------------------------------|
| `src/main/java/secretvars/core/` | Motor, reescritura HTTP/1 y almacén, sin dependencias de Burp |
| `src/main/java/secretvars/burp/` | `HttpHandler`, menú contextual, pestaña del editor y ajustes  |
| `src/main/java/secretvars/ui/`   | Pestaña de gestión y diálogo de edición                       |
| `src/test/java/secretvars/`      | Pruebas autocontenidas y simulación de la API                 |
| `.github/workflows/`             | Integración continua y publicación de versiones               |

Para publicar una versión, añade su entrada en `CHANGELOG.md` con el formato `## [1.1.0] - AAAA-MM-DD` y sube el
tag:

```bash
git tag v1.1.0
git push origin v1.1.0
```

El workflow `release.yml` compila, ejecuta las pruebas y crea la release con el JAR adjunto y las notas del
CHANGELOG.

</details>

## Licencia

[MIT](LICENSE) © ElCyberCurioso.

Burp Suite y la API Montoya son propiedad de PortSwigger Ltd. Este proyecto no está afiliado a PortSwigger.
Las capturas usan datos ficticios.
