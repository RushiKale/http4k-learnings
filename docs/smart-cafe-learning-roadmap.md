# Smart Café Ordering System: Learning Roadmap

This document is the learning roadmap for building a production-style Smart Café Ordering System while learning the project stack gradually.

The goal is not to rush features. The goal is to understand how the stack works deeply and build confidence one small slice at a time.

## Quick navigation

- [Project scope](#project-smart-café-ordering-system)
- [Phase plan](#phase-plan)
- [HTTP4k basics](#http4k-in-simple-terms)
- [Handlebars basics](#handlebars-in-simple-terms)
- [Full request lifecycle](#full-request-lifecycle)
- [Beginner-friendly project structure](#beginner-friendly-project-structure)
- [Day 1 tiny application](#day-1-tiny-application)
- [Why route first?](#why-route-first)
- [API - GET List](#api---get-list)
- [Important learning rule](#important-learning-rule)

## Background

You already have experience with:

- Java
- Groovy
- Kotlin basics
- Spring Boot / Grails concepts

You are learning:

- HTTP4k
- Handlebars
- Functional-style Kotlin backend development
- Server-side rendering
- Production-style backend architecture

Project stack:

- Kotlin
- HTTP4k
- Handlebars
- Gradle
- PostgreSQL
- Docker

## Mentoring style

We will work like a senior engineer mentoring a new teammate.

Principles:

1. Move slowly and progressively.
2. Build one small thing at a time.
3. Explain why, not just how.
4. Compare with Spring Boot or Grails when helpful.
5. Understand request lifecycle before adding complexity.
6. Prefer mental models over memorising syntax.
7. Use production-grade thinking from the beginning.
8. Review code for maintainability, testability, and clarity.
9. Debug problems instead of hiding them.
10. Avoid jumping to database/auth/Docker before the basics are clear.

## Learning order

We will learn in this order:

1. **Development first** — routes, handlers, models, Handlebars pages, forms, database, Admin menu management, Customer order placement, and production-style structure.
2. **Testing second** — once the development flow is clear, we will learn unit tests, handler tests, template tests, integration tests, and test strategy.

Why this order:

- First you need to understand how the application works.
- Then testing will make more sense because you will know what behavior you are protecting.
- We may still run existing tests after code changes, but deep testing concepts will come after the development fundamentals.

## Project: Smart Café Ordering System

The application will focus on two sides only:

### Customer side

- View available café menu items
- Select items
- Place an order
- See order confirmation

### Admin side

- Add menu items
- Update menu items
- Delete menu items
- View orders placed by customers

We are intentionally not building these yet:

- Kitchen / live order dashboard
- Advanced authentication system
- Reporting dashboard
- Payments
- Real-time order updates

Why we are reducing scope:

- It keeps the project realistic for learning.
- It still teaches the important production concepts.
- Admin menu CRUD + customer ordering gives us enough depth without overwhelming the first version.

## Phase plan

### Phase 1: HTTP4k + Handlebars fundamentals

Focus:

- Basic HTTP4k server
- Routes
- Handlers
- Request / response flow
- First Handlebars page
- Layouts
- Static menu page
- Simple form submission

Target outcome:

- Understand how a browser request becomes an HTML page.
- Understand how backend data reaches Handlebars.

### Phase 2: Admin menu management with PostgreSQL

Focus:

- PostgreSQL integration
- Repository pattern
- Menu item CRUD for Admin
- Basic SQL and migrations
- Dockerised local database

Target outcome:

- Admin can add, update, delete, and view menu items stored in PostgreSQL.

### Phase 3: Customer order placement

Focus:

- Customer menu page
- Order form
- Submit order
- Persist order in PostgreSQL
- Order confirmation page

Target outcome:

- Customer can place an order using menu items managed by Admin.

### Phase 4: Admin order view

Focus:

- Admin can view orders placed by customers
- Order status basics
- Simple filtering by order status
- Clear separation between Customer pages and Admin pages

Target outcome:

- Admin can manage menu items and see customer orders from one admin area.

### Phase 5: Production-quality development practices

Focus:

- Filters / middleware
- Validation
- Error handling
- Logging
- Clean architecture
- Service/repository boundaries

Target outcome:

- Build features in a maintainable, testable way.

### Phase 6: Docker, deployment, and production improvements

Focus:

- Docker basics
- Running app + database locally
- Deployment basics
- Configuration
- Scalability discussions
- Operational concerns

Target outcome:

- Understand how the app moves from local development to production-like environments.

### Phase 7: Testing strategy

Focus:

- Unit tests
- HTTP4k handler tests
- Handlebars template tests
- Repository/database tests
- Integration tests
- Test data setup
- What to test vs what not to test

Target outcome:

- Understand how to protect application behavior with tests after you understand the development flow.

## HTTP4k in simple terms

HTTP4k is a Kotlin library for building HTTP applications.

The core mental model is:

```text
Request in → function runs → Response out
```

A handler is just a function that receives a request and returns a response.

Conceptually:

```kotlin
val handler: HttpHandler = { request ->
    Response(Status.OK).body("Hello")
}
```

In HTTP4k, route wiring is explicit:

```kotlin
"/menu" bind Method.GET to menuHandler
```

### Spring Boot comparison

In Spring Boot, you might write:

```kotlin
@GetMapping("/menu")
fun menu(): String = "menu"
```

Spring Boot hides routing and handler wiring behind annotations.

HTTP4k makes that wiring visible and explicit.

```text
Spring Boot: annotations + framework magic
HTTP4k: functions + explicit composition
```

## Handlebars in simple terms

Handlebars is an HTML template engine.

It lets us write HTML with placeholders:

```handlebars
<h1>{{pageTitle}}</h1>
```

If Kotlin passes this model:

```json
{
  "pageTitle": "Smart Café Menu"
}
```

Handlebars renders:

```html
<h1>Smart Café Menu</h1>
```

Important: Handlebars does not fetch data by itself.

The backend prepares the data and gives it to the template.

```text
Kotlin prepares data
→ Handlebars receives data
→ Handlebars creates HTML
→ Browser receives final HTML
```

This is server-side rendering.

## Full request lifecycle

Example request:

```text
GET /cafe/menu
```

Flow:

```text
Browser
  ↓
HTTP4k router
  ↓
Route matches /cafe/menu
  ↓
Menu handler runs
  ↓
Handler builds page model
  ↓
Handlebars renders HTML
  ↓
HTTP4k returns 200 OK
  ↓
Browser displays page
```

Another way to think about it:

```text
Route decides where
Handler decides what data/response
Template decides how it looks
```

## Beginner-friendly project structure

Long-term structure:

```text
src/main/kotlin/com/springernature/http4k/template/
  Main.kt
  CafeApp.kt

  cafe/
    CafeRoutes.kt
    CafeHandler.kt

  admin/
    AdminRoutes.kt
    AdminHandler.kt
    AdminMenuHandler.kt
    AdminOrderHandler.kt

  customer/
    CustomerRoutes.kt
    CustomerMenuHandler.kt
    CustomerOrderHandler.kt

  orders/
    Order.kt
    OrderRepository.kt

  menu/
    MenuItem.kt
    MenuRepository.kt

src/main/frontend/handlebars/templates/
  layouts/
    layout.hbs

  pages/
    cafe-home.hbs
    menu.hbs
    order-form.hbs
    order-success.hbs
    admin-menu.hbs
    admin-orders.hbs
```

We will not create all of this immediately. It is the destination, not Day 1.

## Day 1 tiny application

First feature:

```text
GET /cafe
```

Render a simple page:

```text
Welcome to Smart Café
```

Second small feature:

```text
GET /cafe/menu
```

Render a static menu:

```text
Coffee - £3.00
Tea - £2.00
Sandwich - £5.50
Cake - £4.00
```

No database yet.
No authentication yet.
No admin dashboard yet.
No Docker changes yet.

Day 1 goal:

```text
Route → Handler → Model → Handlebars → HTML
```

## Day 1 tasks

### Task 1: Explain the basics back

Answer these in your own words:

1. What is an HTTP4k handler?
2. What does Handlebars do?
3. Does Handlebars fetch data from the backend?
4. What is the difference between route, handler, and template?

### Task 2: Identify files in the existing project

Find these files:

1. Routes: `TemplateApp.kt`
2. Homepage handler: `Home.kt`
3. Homepage template: `home.hbs`
4. Layout wrapper: `layout.hbs`

### Task 3: Think before coding

Question:

If the browser opens:

```text
/cafe/menu
```

Which part should know about the URL?

Options:

1. `MenuItem`
2. `CafeHandler`
3. `CafeRoutes`
4. `menu.hbs`

Expected answer: `CafeRoutes`, because routes decide which URL maps to which handler.

## What we will build next

After Day 1 understanding is clear, we will implement:

```text
GET /cafe/menu
```

With a hardcoded list of `MenuItem` first (no DB yet).

### Why route first?

Before the handler or template can do anything, HTTP4k must know that the URL exists.

For example, if the browser opens:

```text
/cafe/menu
```

HTTP4k checks the registered routes.

If we do not register this route, the request flow stops immediately:

```text
Browser requests /cafe/menu
→ HTTP4k router checks known routes
→ no match found
→ 404 Not Found
```

So the first wiring step is:

```kotlin
"/cafe/menu" bind Method.GET to menuHandler::showMenu
```

This means:

```text
If request is GET /cafe/menu
→ call showMenu()
```

Mental model:

```text
No route → no handler → no template → 404
```

### Why menu page before API?

For this project, the first important learning path is server-side rendering:

```text
Kotlin data → Handlebars page → HTML
```

So we will build in this order:

1. Create `MenuItem` model.
2. Create a hardcoded list of `MenuItem`.
3. Render the menu list on a Handlebars page.
4. Then expose the same list as JSON API.

The API will come after the page:

```text
GET /api/menu
```

Why not API first?

- This application uses Handlebars/server-side rendering.
- We first want to understand how backend data reaches HTML.
- Once that is clear, returning the same data as JSON becomes easier.

Good architecture:

```text
MenuStore
├── used by /cafe/menu page
└── used by /api/menu API
```

Easy rule: keep one menu list in one place, so page and API always match.

Simple note on list type:

- **Immutable list**: fixed list, just read and show it.
- **Mutable list**: app can add/remove/update items in memory.

For this phase, immutable is easier and safer.

### API - GET List

This is the first API we will create:

```text
GET /api/menu
```

It is a list API because it returns a collection of menu items.

### Why create a Menu API?

Even though our first page is server-side rendered with Handlebars, an API is still useful.

The page and the API serve different consumers:

```text
/cafe/menu
→ used by browser users
→ returns HTML
→ rendered with Handlebars

/api/menu
→ used by machines, JavaScript, mobile apps, integrations, or future frontend features
→ returns JSON
```

The API helps us learn another important HTTP4k path:

```text
Request → Handler → Model → JSON Response
```

This is different from the Handlebars page path:

```text
Request → Handler → Model → Template → HTML Response
```

Both should use the same data source:

```text
MenuStore
  ↓
MenuPageHandler  → HTML page
MenuApiHandler   → JSON response
```

Why this matters:

- The menu page and menu API always show the same items.
- We do not duplicate menu data in two places.
- Later, when `MenuStore` becomes a PostgreSQL repository, both page and API continue to work.
- It teaches a clean production habit: separate data source from delivery format.

Spring Boot comparison:

```text
Spring Boot HTML page:
Controller → Model → Thymeleaf/GSP view

Spring Boot API:
RestController → Object → JSON
```

In HTTP4k, the same idea is explicit:

```text
HTML route → handler returns template ViewModel
API route  → handler returns JSON body
```

For our first API, we will keep it very small:

```text
GET /api/menu
```

It returns the same hardcoded list of `MenuItem` as JSON.

Example response:

```json
[
  {
    "id": "coffee",
    "name": "Flat White",
    "description": "Smooth espresso with steamed milk",
    "price": "3.20",
    "available": true
  }
]
```

Important rule:

```text
Do not create a second fake list for the API.
Use the same MenuStore as the Handlebars page.
```

Then later we will evolve it to:

```text
PostgreSQL → Repository → Handler → Handlebars
```

## Important learning rule

Do not jump directly to database, auth, or Docker.

First master this:

```text
Request → Handler → Model → Template → Response
```

Everything else builds on top of that.




