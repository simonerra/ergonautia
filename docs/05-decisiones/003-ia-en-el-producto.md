# ADR-003: IA en el producto

- **Estado:** aceptada
- **Fecha:** 2026-12-08

## Contexto

La IA ayuda en tres problemas de la [visión](../01-producto/vision.md): evaluar la compatibilidad de un aviso, adaptar el CV y preparar entrevistas. También puede **buscar ofertas** con la herramienta de búsqueda web que ofrecen los proveedores. Hay que decidir cómo entra la IA sin romper los principios: los datos son de la persona, la persona decide y la IA se usa con permiso.

Restricciones:
- Las suscripciones de consumo (ChatGPT Plus, Claude Pro) **no dan acceso por API**; la API se paga por uso.
- Recorrer portales como LinkedIn con un bot (**scraping**) infringe sus términos de uso.
- Una API key no puede ir dentro de una app que se distribuye: cualquiera podría extraerla.

## Decisión

La IA entra en **tres modos**, todos detrás del módulo `ai` (anti-corruption layer, [arquitectura](../04-arquitectura/README.md)). Cada modo es un adapter del mismo port.

| Modo | Cómo funciona | Costo para la persona |
|---|---|---|
| **Manual** | Ergonautia arma el prompt; la persona lo copia a su IA y pega la respuesta | Ninguno extra: usa su suscripción |
| **Integrado** | Un botón llama al proveedor con **Spring AI**, con la API key de la persona o con **Ollama** (modelo local) | Pago por uso, o gratis con Ollama |
| **Ergonautia Cloud** *(futuro comercial)* | Suscripción con cuota de uso; las llamadas pasan por un servicio de Ergonautia | Suscripción mensual |

Reglas:
1. **Sin scraping.** Ergonautia nunca recorre portales por su cuenta. La búsqueda de ofertas usa solo la búsqueda web del proveedor de IA o fuentes oficiales (API, RSS, correos de alertas).
2. **Enlace al original.** Un aviso encontrado guarda su enlace y un resumen; no se redistribuye el contenido completo.
3. **Solo lo necesario y con permiso.** Antes de enviar datos a un proveedor, la persona ve qué se envía y lo confirma.
4. **La key se guarda en local**, en la carpeta de datos de la persona, nunca en el repositorio.

## Orden de construcción

1. Core sin IA: registrar y seguir postulaciones.
2. IA en modo manual: valida los prompts y su valor sin costo.
3. IA integrada: compatibilidad, CV adaptado y preparación de entrevistas.
4. Búsqueda de ofertas con búsqueda web (Navegación).
5. Ergonautia Cloud: solo si el producto se valida y se decide comercializar.

## Consecuencias

- ✅ Cada persona elige según su bolsillo; cambiar de proveedor es cambiar un adapter.
- ✅ El modo manual entrega valor desde temprano, sin pagar API.
- ⚠️ La búsqueda web trae duplicados y avisos antiguos: hay que filtrar y deduplicar.
- ⚠️ Antes de comercializar, revisar con un abogado los términos del proveedor de IA y de los portales.
