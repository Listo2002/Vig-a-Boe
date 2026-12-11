# 🔭 Vigía BOE

Vigilante de datos públicos españoles: ingiere el sumario diario del **Boletín Oficial del Estado (BOE)**, guarda cada disposición **versionada**, calcula **diffs legibles** cuando algo cambia y genera **alertas** cuando una disposición nueva o modificada coincide con tus palabras clave (subvenciones, vivienda, oposiciones…).

Proyecto de portfolio de Javier Escudero. Sin afiliación con la Agencia Estatal Boletín Oficial del Estado; los datos reales proceden de su API de datos abiertos y su reutilización está sujeta a sus condiciones.

## Qué demuestra

Backend más allá del CRUD:

- **Ingesta** programada (cron laborables 07:30, Europe/Madrid) y manual, con registro de cada ejecución (leídas / nuevas / cambiadas / alertas / error).
- **Idempotencia**: re-ingerir el mismo sumario no crea duplicados ni alertas repetidas (hash SHA-256 de la instantánea de cada disposición).
- **Versionado**: si el título o los metadatos de una disposición cambian entre ingestas (correcciones de errores, ampliaciones de plazo…), se guarda una versión nueva.
- **Diff** línea a línea (LCS implementado a mano) entre versiones, visible en la UI.
- **Alertas** por palabra clave con coincidencia insensible a mayúsculas y acentos; envío de email como *stub* con log (sin secretos ni envíos reales en el MVP).
- **Tests** de diff, matching, parser e ingesta completa con fixtures (sin red).

## Arquitectura

```text
BOE datos abiertos ──► BoeClient ──► BoeSumarioParser ──► IngestionService
                                                              │  hash + versión + diff
                                                              ▼
   Frontend (HTML/JS) ◄── REST API (Spring Boot) ◄── JPA ──► H2 (dev) / PostgreSQL (Docker)
                                                              │
                                                   Alertas por vigilancia
```

- Java 21 · Spring Boot 3.3 · Spring Data JPA · Bean Validation · Actuator
- Frontend estático servido por la propia app (un solo desplegable)
- Docker Compose con PostgreSQL 16

## Ejecutar

Requisitos: JDK 21 y Maven 3.9+ (o Docker).

```bash
mvn spring-boot:run
# http://localhost:8080
```

Con Docker:

```bash
docker compose up --build
```

Al arrancar se siembran **datos de demostración ficticios** (marcados como `demo` en la UI) que simulan dos ingestas: la segunda modifica una disposición y añade otra, para ver versiones, diff y alertas sin esperar a un cambio real. Desactívalo con `SEED_DEMO=false`.

## API

| Método | Ruta | Qué hace |
| --- | --- | --- |
| GET | `/api/health` | Estado y contadores |
| GET | `/api/dashboard` | Últimas disposiciones, alertas, vigilancias e ingestas |
| GET/POST | `/api/watches` | Listar / crear vigilancias |
| PATCH | `/api/watches/{id}/active?active=` | Pausar / activar |
| DELETE | `/api/watches/{id}` | Borrar vigilancia |
| GET | `/api/entries?q=` | Buscar disposiciones |
| GET | `/api/entries/{id}` | Detalle con historial de versiones y diffs |
| GET | `/api/alerts` | Alertas recientes |
| PATCH | `/api/alerts/{id}/read` | Marcar alerta como leída |
| POST | `/api/ingestion/boe?date=AAAA-MM-DD` | Ingerir el sumario BOE de un día (hoy por defecto) |
| GET | `/api/ingestion/runs` | Historial de ingestas |
| POST | `/api/demo/seed` | Sembrar datos ficticios de demostración |

## La API del BOE

- Sumario diario: `GET https://www.boe.es/datosabiertos/api/boe/sumario/{AAAAMMDD}` con cabecera `Accept: application/json` (también ofrece XML). Sin clave.
- Estructura: `data.sumario.diario[].seccion[].departamento[].epigrafe[].item`, donde `item` puede ser objeto o lista según la sección; cada disposición trae `identificador` (p. ej. `BOE-A-2024-10761`), `titulo`, `url_html`, `url_pdf.texto` y `url_xml`.
- Domingos y festivos puede no haber sumario: la ingesta programada lo registra como error de la ejecución sin tumbar la app.
- Documentación oficial: <https://www.boe.es/datosabiertos/documentos/APIsumarioBOE.pdf>

## Tests

```bash
mvn test
```

Cubren el diff LCS, la coincidencia de palabras clave sin acentos, el parser del sumario (items objeto y lista) y la ingesta completa con fixtures: primera ingesta crea, re-ingesta idempotente no duplica, y un sumario modificado crea versión 2 + alerta `CHANGED`.

## Limitaciones honestas

- Se vigila el **sumario** (título y metadatos), no el texto completo de cada disposición; el diff es sobre esa instantánea. Descargar y versionar el XML completo (`url_xml`) es el siguiente paso natural.
- Sin autenticación ni multiusuario: las vigilancias son globales.
- El email es un *stub* con log; conectar SMTP/Resend queda para una iteración posterior.
- BDNS (subvenciones) aún no está integrada; la arquitectura de ingesta admite una segunda fuente.

## Roadmap

- [ ] Versionar el texto completo desde `url_xml` y diff por artículos
- [ ] Segunda fuente: BDNS (Base de Datos Nacional de Subvenciones)
- [ ] Email real y resumen diario
- [ ] Autenticación y vigilancias por usuario
- [ ] Capturas/GIF en este README y demo desplegada
