package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId) {
        // load the user's cart rows, look up each product, and build the ShoppingCart
        List<CartItem> items = shoppingCartRepository.findByUserId(userId);

        ShoppingCart cart = new ShoppingCart();

        for (CartItem item : items) {
            Product product = productService.getById(item.getProductId());

            ShoppingCartItem shoppingCartItem = new ShoppingCartItem();

            shoppingCartItem.setProduct(product);

            shoppingCartItem.setQuantity(item.getQuantity());

            cart.getItems().put(item.getProductId(), shoppingCartItem);
        }

        return cart;
    }

    // add additional methods here
    public CartItem addItem(int userId, int productId){
        Product newProduct = new Product();
        CartItem newItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (newItem == null){
            newItem = new CartItem();

            newItem.setUserId(userId);
            newItem.setProductId(productId);
            newItem.setQuantity(1);
        } else {
            newItem.setQuantity(newItem.getQuantity() + 1);
        }

        return shoppingCartRepository.save(newItem);

    }

}
