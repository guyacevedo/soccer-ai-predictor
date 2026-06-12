# Design System — Soccer AI Predictor

Estilo: **minimalista y limpio**. Mucho espacio en blanco, una sola tipografía, un único color de acento (verde césped). Tailwind 4 con tokens definidos en `frontend/src/styles.css` vía `@theme`.

## Tokens

### Color

| Token | Valor | Uso |
|---|---|---|
| `--color-pitch-500` | `#16a34a` | Acento principal (botones, links, foco) |
| `--color-pitch-600` | `#15803d` | Hover de acento |
| `--color-pitch-50`  | `#f0fdf4` | Fondos sutiles de acento |
| `--color-surface`   | `#ffffff` | Superficies (cards) |
| `--color-canvas`    | `#fafafa` | Fondo de página |
| `--color-ink-900`   | `#171717` | Texto principal |
| `--color-ink-500`   | `#737373` | Texto secundario |
| `--color-line`      | `#e5e5e5` | Bordes y divisores |
| `--color-danger`    | `#dc2626` | Errores |

### Tipografía
- Familia: `Inter, system-ui, sans-serif` (token `--font-sans`).
- Escala: 12 / 14 (base) / 16 / 20 / 28 px. Títulos `font-semibold tracking-tight`.

### Espaciado y forma
- Escala de 4px (default de Tailwind).
- Radios: `rounded-xl` para cards, `rounded-lg` para inputs/botones.
- Sombra única: `shadow-sm`; la jerarquía se logra con bordes (`border-line`), no con sombras.

## Componentes base

- **Card**: `bg-surface border border-line rounded-xl p-6`.
- **Botón primario**: `bg-pitch-500 hover:bg-pitch-600 text-white rounded-lg px-4 py-2 font-medium disabled:opacity-50`.
- **Input**: `border border-line rounded-lg px-3 py-2 focus:ring-2 focus:ring-pitch-500 focus:outline-none bg-surface`.
- **Tabla de predicción** (HTML generado por la IA): cabecera `bg-pitch-50 text-ink-900`, filas con `border-b border-line`, celdas `px-3 py-2 text-sm`.
- **`.ranking-list`** (lista `<ol>` de la IA): numeración con círculo de acento, items separados por `border-line`.
- **Error**: banner `bg-red-50 text-danger border border-red-200 rounded-lg p-3 text-sm`, mostrando `error` del `ApiError`.

## Layouts (3 pantallas del MVP)

1. **Auth (login/registro)**: card centrada de 24rem sobre `canvas`, logo ⚽ + título, formulario vertical.
2. **Predicción (form)**: contenedor `max-w-2xl mx-auto`, card con 3 inputs (Equipo Local, Equipo Visitante, Estadio) y botón "Generar pronóstico"; estado de carga con spinner del acento.
3. **Resultado**: misma columna; el HTML de la IA se renderiza dentro de una card con la clase `prediction-content` que estila h2/p/table/ol según los tokens.

Modo oscuro: fuera de alcance del MVP.
