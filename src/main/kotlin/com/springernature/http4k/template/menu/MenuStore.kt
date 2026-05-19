package com.springernature.http4k.template.menu

class MenuStore { // service layer
    fun list(): List<MenuItem> = listOf(
        MenuItem(
            id = "coffee-flat-white",
            name = "Flat White",
            description = "Smooth espresso with steamed milk.",
            price = "3.20",
            available = true
        ),
        MenuItem(
            id = "tea-masala",
            name = "Masala Tea",
            description = "Spiced Indian tea with milk.",
            price = "2.50",
            available = true
        ),
        MenuItem(
            id = "sandwich-veg",
            name = "Veg Sandwich",
            description = "Toasted sandwich with vegetables and cheese.",
            price = "5.50",
            available = true
        ),
        MenuItem(
            id = "cake-chocolate",
            name = "Chocolate Cake",
            description = "Rich chocolate cake slice.",
            price = "4.00",
            available = true
        )
    )
}

