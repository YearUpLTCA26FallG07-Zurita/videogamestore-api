![logo.png](../capstone-client-videogamestore/images/covers/logo.png)

A Spring Boot REST API for an online video game store. Shoppers can browse and search for games and gaming accessories, then build a shopping cart that is saved to their account. Administrators can manage the store's categories and products.

## Features

**Guest Users Can:**

* Browse all categories and products
* See every product in a category
* Search products by category, subcategory, minimum price and maximum price
* Register for an account and log in

**Registered Users Can**

* View their cart, with line totals and a cart total
* Add a product, or add another of one already in the cart
* Change the quantity of a product
* Clear the cart
* Log out and find the cart just as they left it

**Administrators Can**

* Add, update and delete categories
* Add, update and delete products

## Screenshots

### Home page
![home.png](readme_images/home.png)

### Product search

![search.png](readme_images/search.png)

### Shopping cart

![cart.png](readme_images/cart.png)

### Testing in Insomnia

![insomnia.png](readme_images/insomnia.png)

## Process

Each request passes through three layers:

1. **Controllers** receive the request and send back a response with a status code.
2. **Services** hold the business rules.
3. **Repositories** read from and write to the database.

## Endpoints

| Method | URL | What it does | Who can use it |
|---|---|---|---|
| POST | `/register` | Create an account | Everyone |
| POST | `/login` | Log in and receive a token | Everyone |
| GET | `/categories` | List all categories | Everyone |
| GET | `/categories/{id}` | Show one category | Everyone |
| GET | `/categories/{id}/products` | List a category's products | Everyone |
| POST | `/categories` | Add a category | Admin |
| PUT | `/categories/{id}` | Update a category | Admin |
| DELETE | `/categories/{id}` | Delete a category | Admin |
| GET | `/products` | List or search products | Everyone |
| GET | `/products/{id}` | Show one product | Everyone |
| POST | `/products` | Add a product | Admin |
| PUT | `/products/{id}` | Update a product | Admin |
| DELETE | `/products/{id}` | Delete a product | Admin |
| GET | `/cart` | Show the shopper's cart | Logged in |
| POST | `/cart/products/{id}` | Add a product to the cart | Logged in |
| PUT | `/cart/products/{id}` | Change a product's quantity | Logged in |
| DELETE | `/cart` | Clear the cart | Logged in |

Product search accepts any mix of `cat`, `subCategory`, `minPrice` and `maxPrice`. For example:

```
GET /products?cat=1&subCategory=RPG&maxPrice=60
```

## Original Bug Fixes

**Products were missing from search results.** The search only returned featured products, so many products never appeared. A filter was missing in the ProductService.search method.

**Stock changes were not saved.** Updating a product returned `200 OK`, but its stock stayed the same. `ProductService.update()` copied every field except `stock`, so I added the missing line.

Unit tests cover both fixes, so the bugs can't return unnoticed.

## Interesting Code

This is how the API makes sure only an administrator can delete a category:

```java
@DeleteMapping("/{id}")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public ResponseEntity<Void> deleteCategory(@PathVariable int id)
{
    Category categoryToDelete = categoryService.getById(id);

    if (categoryToDelete == null)
    {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    categoryService.delete(id);

    return ResponseEntity.noContent().build();
}
```

The interesting line is `@PreAuthorize`. Spring Security checks the rule inside it **before** the method runs, using the role of the user whose token came with the request. If the check fails, nothing inside the method happens, so the category is safe.

The same request gets a different answer depending on who sends it:

| Who sends it | Response |
|---|---|
| Nobody is logged in | `401 Unauthorized` |
| A logged-in shopper | `403 Forbidden` |
| An administrator | `204 No Content`, and the category is deleted |

I like this because one line protects the whole method. The security rule sits right above the code it guards, so the method itself only has to deal with categories.

That line matters, too. The project's security settings let every request through to the controllers, so without `@PreAuthorize`, anyone could delete a category.

## Users

The database script includes two accounts for trying it out. Both use the password `password`:

* `user` is a shopper
* `admin` is an administrator