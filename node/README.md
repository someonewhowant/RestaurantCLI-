# Vanilla Restaurant Management System

A command-line restaurant management system built with Node.js that handles orders, inventory, staff, and budget management.

## Features

- **Order Management**: Create, manage, and close restaurant orders
- **Inventory Control**: Track stock levels and restock ingredients
- **Staff Management**: Hire and fire employees with different roles
- **Budget Tracking**: Monitor income and expenses with detailed reporting
- **Sales Statistics**: View daily sales reports and top-selling items
- **Recipe Management**: View technology cards for dishes

## Commands

### Order Management
- `open <table_id>` - Open a new order for a table
- `add <item_id> [quantity]` - Add item to current order
- `total` - Show current order total
- `close` - Close current order and process payment
- `orders` - List all active orders
- `current` - Show details of current order

### Inventory & Stock
- `stock` - Show current inventory levels
- `lowstock` - Show items with low stock
- `restock <ingredient_id> <quantity>` - Restock inventory

### Staff Management
- `staff` - List all staff members
- `waiters` - List only waiters
- `hire <role> <name>` - Hire new staff member
- `fire <id>` - Fire staff member

### Budget Management
- `budget` - Show current budget and recent transactions
- `expense <amount> "description"` - Add expense to budget
- `income <amount> "description"` - Add income to budget

### Statistics & Reports
- `stats / день` - Show today's sales statistics
- `recipes` - Show technology cards for dishes
- `menu` - Show restaurant menu

### Administration
- `clear` - Clear all active orders
- `clear-history` - Clear sales history
- `help` - Show this help message
- `exit / quit` - Exit the application

## Installation

1. Clone the repository
2. Install dependencies: `npm install`
3. Run the application: `node index.js`

## Project Structure

```
vanilla-restaraunt/
├── index.js              # Main application entry point
├── Restaurant.js         # Core restaurant business logic
├── config.js             # Configuration constants
├── package.json          # Project dependencies and metadata
├── active_orders.json    # Active orders data
├── sales_history.json    # Sales history data
├── inventory.json        # Inventory data
├── staff.json            # Staff data
├── budget.json           # Budget data
├── cli/
│   ├── commands.js       # Command processing logic
│   └── ui.js             # User interface functions
└── models/
    ├── Order.js          # Order model
    ├── Table.js          # Table model
    ├── Inventory.js      # Inventory model
    ├── Staff.js          # Staff model
    └── Budget.js         # Budget model
```

## License

MIT