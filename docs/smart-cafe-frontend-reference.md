# Smart Cafe Frontend Reference

This document explains the frontend side of the Smart Cafe app in simple terms.

## Quick navigation

- [Frontend implementation order](#frontend-implementation-order)
- [Current page](#current-page)
- [Important frontend files](#important-frontend-files)
- [Frontend rendering flow](#frontend-rendering-flow)
- [Line-by-line: `cafe-menu.hbs`](#line-by-line-cafe-menuhbs)
- [Model contract from backend](#model-contract-from-backend)
- [Debugging checklist](#debugging-checklist)

## Frontend implementation order

Build frontend in this order:

1. `cafe-menu.hbs` (how page should look)
2. `cafe-menu.json` (page template/default model)
3. `layout.hbs` usage (shared wrapper)
4. Backend model key contract (for example: `menuItems`)
5. CSS/JS assets check

Why this order:
- You decide UI structure first.
- Then you connect model keys.
- Then you ensure shared layout and assets work.

## Current page

Current menu page template:

- `src/main/frontend/handlebars/templates/pages/cafe-menu.hbs`

It renders:
- page heading
- list of menu items
- each item name, description, and price

## Important frontend files

- `src/main/frontend/handlebars/templates/pages/cafe-menu.hbs`
  - page HTML structure
- `src/main/frontend/handlebars/templates/layouts/layout.hbs`
  - common wrapper (head, header, footer, script loading)
- `src/main/frontend/handlebars/context-data/pages/cafe-menu.json`
  - page-level template selector/default fields
- `src/main/frontend/generated/context-data/assets.json`
  - generated asset mapping used by `{{asset ...}}`

## Frontend rendering flow

```text
Request /cafe/menu
-> backend handler builds model
-> model includes menuItems
-> Handlebars picks cafe-menu.hbs
-> layout.hbs wraps page
-> final HTML sent to browser
```

## Line-by-line: `cafe-menu.hbs`

```handlebars
{{~asset "main-core.css"~}}
{{~asset "main-enhanced.css" enhanced=true~}}
{{~asset "main.js"~}}

{{#>layout}}
<main id="main-content">
  <h1 data-test="menu-page-heading">Smart Cafe Menu</h1>
  <ul data-test="menu-items-list">
    {{#each menuItems}}
      <li data-test="menu-item">
        <h2>{{name}}</h2>
        <p>{{description}}</p>
        <p>Price: {{price}}</p>
      </li>
    {{/each}}
  </ul>
</main>
{{/layout}}
```

What each block does:

1. `{{asset ...}}` lines
   - register CSS/JS for this page.
2. `{{#>layout}} ... {{/layout}}`
   - inject this page into shared layout wrapper.
3. `<h1>`
   - page heading.
4. `{{#each menuItems}}`
   - loop over list from backend model.
5. `{{name}}`, `{{description}}`, `{{price}}`
   - render one menu item fields.

## Model contract from backend

Template expects key:

- `menuItems`

If backend sends a different key (for example `menu`), loop will not render.

Expected item fields used in template:

- `name`
- `description`
- `price`

## Debugging checklist

### Page loads but no menu items

- Verify handler model contains key `menuItems`
- Verify template loop uses `{{#each menuItems}}`
- Verify list is not empty in `MenuStore`

### Page styling/scripts missing

- Verify generated assets exist in:
  - `src/main/frontend/generated/assets`
  - `src/main/frontend/generated/context-data/assets.json`
- Verify template has required `{{asset ...}}` lines

### Wrong template rendered

- Verify page context JSON points to correct template name
- Verify filename matches template name expected by backend model

## One-line mental model

```text
Frontend template decides how page looks; backend model decides what data appears.
```
