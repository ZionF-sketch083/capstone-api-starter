package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.models.User;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.Collections;
import java.util.List;

// add the annotations to make this a REST controller
// add the annotation to make this controller the endpoint for the following url
    // http://localhost:8080/categories
// add annotation to allow cross site origin requests
@RestController
@RequestMapping("categories")
@CrossOrigin
public class CategoriesController
{
    private final CategoryService categoryService;
    private final ProductService productService;


    // create an Autowired constructor to inject the categoryService and productService

    public CategoriesController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // add the appropriate annotation for a get action
    @GetMapping
    public List<Category> getAll(@RequestParam(required = false) String name,
                                 @RequestParam(required = false) String description) {
        // find and return all categories
        return categoryService.getAllCategories();
    }

    // add the appropriate annotation for a get action
    @GetMapping("/{id}")
    public Category getById(@PathVariable int id) {
        // get the category by id
        if (id <= 0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The id must be 1 or more, not " + id);
        }

        Category category = categoryService.getById(id);

        if (category == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Id not found");
        }

        return category;
    }

    // the url to return all products in category 1 would look like this
    // http://localhost:8080/categories/1/products
    @GetMapping("{categoryId}/products")
    public List<Product> getProductsById(@PathVariable int categoryId) {
        // get a list of product by categoryId
        if (categoryId <= 0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The category id must be 1 or more, not" + categoryId);
        }

        Product product = productService.getById(categoryId);

        if (product == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category Id not found");
        }

        return Collections.singletonList(product);
    }

    // add annotation to call this method for a POST action
    // add annotation to ensure that only an ADMIN can call this function
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Category> addCategory(@RequestBody Category category) {
        // insert the category and return it with status 201 Created

        Category saved = categoryService.create(category);

        if (saved == null){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This id " + category.getCategoryId() + " is already exists");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // add annotation to call this method for a PUT (update) action - the url path must include the categoryId
    // add annotation to ensure that only an ADMIN can call this function
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Category updateCategory(@PathVariable int id, @RequestBody Category category) {
        // update the category by id and return the updated category (200 OK)
        Category updated = categoryService.update(id, category);

        if (updated == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This id " + category.getCategoryId() + "cannot be found");
        }

        return updated;
    }


    // add annotation to call this method for a DELETE action - the url path must include the categoryId
    // add annotation to ensure that only an ADMIN can call this function
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id) {
        // delete the category by id and return status 204 No Content
        if (categoryService.getById(id) == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This id " + id + "cannot be found");
        }

        categoryService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
