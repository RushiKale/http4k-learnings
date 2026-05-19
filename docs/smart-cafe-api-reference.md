# Smart Cafe API Reference + Line-by-Line Notes

This document focuses only on API understanding.

## 1) Current API level overview

## Recommended implementation order

Build in this order:

1. `MenuItem` (data shape)
2. `MenuStore` (data source)
3. `MenuApiHandler` (HTTP response logic)
4. Route wiring in `TemplateApp.kt`

Why this order:

- You define the data first.
- Then you define where that data comes from.
- Then you expose it through an API handler.
- Finally, you connect the route.

## Base idea

- Page endpoint returns HTML
- API endpoint returns JSON
- Both use same data source (`MenuStore`)

## Current endpoint

### `GET /api/menu`

Purpose:
- Return the current menu as JSON list.

Response status:
- `200 OK`

Response content type:
- `application/json`

Response body shape:

```json
[
  {
    "id": "coffee-flat-white",
    "name": "Flat White",
    "description": "Smooth espresso with steamed milk.",
    "price": "3.20",
    "available": true
  }
]
```

## Data model used by API

`MenuItem` fields:

- `id`: unique item id
- `name`: display name
- `description`: short details
- `price`: price as string for now
- `available`: item availability

## API flow (simple)

```text
Client calls GET /api/menu
-> Route match in TemplateApp.kt
-> MenuApiHandler.list()
-> MenuStore.list()
-> JSON lens serializes List<MenuItem>
-> HTTP 200 + JSON response
```

## Why this design now

- Keep learning simple: hardcoded list first
- One source of truth: no duplicate menu lists
- Easy future migration: `MenuStore` can later become DB repository

## 2) Line-by-line explanation

## A) `MenuItem.kt`

```kotlin
data class MenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: String,
    val available: Boolean
)
```

Line-by-line:

1. `data class MenuItem` -> model for one menu row.
2. `id` -> unique key.
3. `name` -> display name.
4. `description` -> item details.
5. `price` -> price for now as text.
6. `available` -> availability flag.

## B) `MenuStore.kt`

```kotlin
class MenuStore {
    fun list(): List<MenuItem> = listOf(
        MenuItem(...),
        MenuItem(...),
        MenuItem(...),
        MenuItem(...)
    )
}
```

Line-by-line:

1. `class MenuStore`
   - Data source class for menu.
2. `fun list(): List<MenuItem>`
   - Returns all menu items.
3. `listOf(...)`
   - Immutable hardcoded list for current learning stage.
4. `MenuItem(...)`
   - One entry in menu.

## C) `MenuApiHandler.kt`

```kotlin
class MenuApiHandler(private val menuStore: MenuStore) {

    @Suppress("UNUSED_PARAMETER")
    fun list(request: Request): Response =
        Response(Status.OK)
            .with(Header.CONTENT_TYPE of ContentType.APPLICATION_JSON)
            .with(MENU_ITEMS_BODY of menuStore.list())

    companion object {
        private val MENU_ITEMS_BODY = Body.auto<List<MenuItem>>().toLens()
    }
}
```

Line-by-line:

1. `MenuApiHandler(private val menuStore: MenuStore)`
   - Handler gets access to menu data via dependency injection.
2. `fun list(request: Request): Response`
   - Function handles list API request.
3. `Response(Status.OK)`
   - Creates response with status 200.
4. `.with(Header.CONTENT_TYPE of ContentType.APPLICATION_JSON)`
   - Marks body type as JSON.
5. `.with(MENU_ITEMS_BODY of menuStore.list())`
   - Gets menu list and writes it to response body.
6. `Body.auto<List<MenuItem>>().toLens()`
   - Configures JSON serialization/deserialization for list of `MenuItem`.

## D) Route wiring in `TemplateApp.kt`

```kotlin
val menuStore = MenuStore()
val menuApiHandler = MenuApiHandler(menuStore)

"/api/menu" bind Method.GET to menuApiHandler::list,
```

Line-by-line:

1. `menuStore` is created once.
2. `menuApiHandler` uses same store.
3. Route line maps `GET /api/menu` to handler function.

## E) Shared source rule

```text
MenuStore
├── used by /api/menu
└── used by /cafe/menu
```

Why important:
- API and page stay consistent.
- Fewer bugs from duplicated data.

## 3) Future API plan (next)

After DB integration, this same endpoint can stay the same externally:

- Path: `GET /api/menu`
- Status: `200`
- Body: list of menu items

Only internal data source changes:

```text
MenuStore (hardcoded)
-> MenuRepository (PostgreSQL)
```

That is a good production pattern: stable API contract, evolving internals.


