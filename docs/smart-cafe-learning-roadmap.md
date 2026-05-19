# Smart Café Ordering System: Learning Roadmap

A practical learning roadmap to build one real app while learning this stack:

- Kotlin
- HTTP4k
- Handlebars
- Gradle
- PostgreSQL
- Docker

## Quick navigation

- [Scope](#scope)
- [Learning order](#learning-order)
- [Phase plan](#phase-plan)
- [Core mental models](#core-mental-models)
- [Current feature (now)](#current-feature-now)
- [API - GET List](#api---get-list)
- [Important notes](#important-notes)
- [Debugging checklist](#debugging-checklist)
- [Line-by-line map](#line-by-line-map)

## Scope

We are building only 2 sides now.

### Customer side
- View menu
- Place order
- See confirmation

### Admin side
- Add/update/delete menu
- View customer orders

Not in scope now:
- Kitchen dashboard
- Advanced auth
- Reporting
- Payments
- Real-time updates

## Learning order

1. **Development first**: routes, handlers, templates, forms, DB flow, clean structure.
2. **Testing second**: after behavior is clear.

## Phase plan

1. **HTTP4k + Handlebars basics**
   - first routes, first page, request flow
2. **Admin menu CRUD + PostgreSQL**
3. **Customer order placement + persistence**
4. **Admin order view**
5. **Production-quality development**
   - filters, validation, error handling, logging, clean boundaries
6. **Docker + deployment basics**
7. **Testing strategy**

## Core mental models

### HTTP4k

```text
Request -> Handler -> Response
```

### Handlebars

```text
Model + Template -> HTML
```

### Full page flow

```text
Browser -> Route match -> Handler -> Build model -> Handlebars -> HTML response
```

### API flow

```text
Client -> Route match -> Handler -> Serialize model -> JSON response
```

## Current feature (now)

We have implemented:

- `GET /cafe/menu` (HTML page)
- `GET /api/menu` (JSON list)

Current data source:

- hardcoded **immutable** list in `MenuStore` (no DB yet)

## API - GET List

```text
GET /api/menu
```

Purpose:
- same menu data as page, but JSON format
- useful for integrations/future JS/mobile

Rule:

```text
Use one MenuStore for both page and API.
Do not duplicate menu data.
```

## Important notes

- `TemplateApp.kt`: route wiring (missing route => 404)
- `MenuPageHandler.kt`: builds model for page
- `MenuApiHandler.kt`: returns JSON
- `MenuStore.kt`: one menu source
- `MenuItem.kt`: shared model
- `cafe-menu.hbs`: loops `menuItems`
- `cafe-menu.json`: selects template and page defaults
- `layout.json`: shared layout model
- `assets.json` (generated): maps `{{asset ...}}` to built files

## Debugging checklist

### Route issues
- If 404:
  1. route exists
  2. path/method match
  3. app restarted

### Empty menu on page
- check backend key is `menuItems`
- check template uses `{{#each menuItems}}`

### API empty/wrong
- route exists
- handler returns `Status.OK`
- body lens type matches (`List<MenuItem>`)
- `MenuStore` has data

### CSS/JS not loading
- check generated assets folder exists
- check generated `assets.json` exists
- rerun app with correct hot-reload root

## Line-by-line map

Use this order when reading code:

1. `MenuItem.kt` -> item shape
2. `MenuStore.kt` -> list source
3. `MenuApiHandler.kt` -> API response logic
4. `TemplateApp.kt` -> route wiring
5. `MenuPageHandler.kt` -> page model assembly
6. `cafe-menu.hbs` -> final rendering

End-to-end:

```text
GET /cafe/menu
-> route
-> MenuPageHandler
-> MenuStore
-> Handlebars
-> HTML
```

```text
GET /api/menu
-> route
-> MenuApiHandler
-> MenuStore
-> JSON
```
