# Proposal

Issue: [#21 Cerrar una postulación](https://github.com/simonerra/ergonautia/issues/21) · Épica [#15 Registrar y seguir postulaciones](https://github.com/simonerra/ergonautia/issues/15)

## Why

Hoy una postulación que ya no interesa o que nunca tuvo respuesta se queda abierta para siempre, en *Interesado* o *Enviada*, mezclada con las que sí avanzan. Esta story agrega la salida que hace la propia persona: **cerrar** la postulación, con su motivo, para sacarla de las abiertas. Es la segunda transición de estado del aggregate y reutiliza el patrón de la #17.

## What Changes

- **Postulaciones:** el command `CloseApplication` cierra una postulación en *Interesado* o *Enviada* con un **Motivo de cierre** («Sin respuesta» o «Ya no me interesa»), y la postulación pasa a *Cerrada*, un estado final. Desde cualquier otro estado se rechaza (R1 para los finales y R11, nueva, para los abiertos).
- **API:** `POST /api/applications/{id}/closure`.
- **Interfaz:** cada postulación en *Interesado* o *Enviada* de la lista tiene un enlace «Cerrar» que abre un formulario para elegir el motivo. Al guardar, la lista la muestra como «Cerrada» y sin enlaces.

## Capabilities

### New Capabilities

- `applications/application-closing`: cerrar una postulación con su motivo y su paso a *Cerrada*.

### Modified Capabilities

Ninguna.

## Bounded contexts y aggregates

| Bounded context | Aggregate | Qué cambia |
|---|---|---|
| Postulaciones (`applications`) | Postulación (`Application`) | Gana el **Motivo de cierre** (`ClosingReason`) y las transiciones *Interesado* → *Cerrada* y *Enviada* → *Cerrada* |

## Fuera de alcance

- Reabrir una postulación cerrada.
- La marca automática «sin respuesta» tras 3 meses (R7): aquí la persona elige el motivo a mano.
- Retirar una postulación en proceso (`WithdrawApplication`): es otro command y otro estado (*Retirada*).
- Mostrar el motivo o la fecha de cierre: queda por decidir si y dónde (por ejemplo, el detalle de la #19, la lista u otra story); el motivo ya se guarda.
- Separar abiertas de cerradas en la lista (#18).
- Publicar el domain event `ApplicationClosed` a otros módulos: todavía nadie lo escucha.

## Impact

- **Backend:** `ClosingReason` y el método `close` en `Application`; caso de uso `CloseApplication`; migración `V6`; endpoint nuevo.
- **API:** se actualizan `api/openapi.yaml` y la colección de Postman.
- **Frontend:** página `CloseApplicationPage` y enlace en la lista.
- **Docs:** glosario (Motivo de cierre, Cerrar postulación), R11 en `04-postulaciones.md` y el diagrama del aggregate.
- **Tests:** acceptance IT del flujo, unitarios de domain y caso de uso, IT del adapter, tests del frontend y un e2e.
