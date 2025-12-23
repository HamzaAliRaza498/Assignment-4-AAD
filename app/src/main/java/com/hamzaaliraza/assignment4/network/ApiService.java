package com.hamzaaliraza.assignment4.network;

import com.hamzaaliraza.assignment4.models.Product;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

/**
 * ApiService - Retrofit interface for API endpoints
 * Defines API calls to DummyJSON
 */
public interface ApiService {

    /**
     * Get all products
     * Returns a wrapper containing list of products
     */
    @GET("products")
    Call<ProductResponse> getProducts();

    /**
     * Get products with limit
     */
    @GET("products?limit=30")
    Call<ProductResponse> getProductsLimited();

    /**
     * Get single product by ID
     */
    @GET("products/{id}")
    Call<Product> getProduct(@Path("id") int productId);

    /**
     * Product Response wrapper class
     * DummyJSON returns products in this format
     */
    class ProductResponse {
        private List<Product> products;
        private int total;
        private int skip;
        private int limit;

        public List<Product> getProducts() {
            return products;
        }

        public void setProducts(List<Product> products) {
            this.products = products;
        }

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public int getSkip() {
            return skip;
        }

        public void setSkip(int skip) {
            this.skip = skip;
        }

        public int getLimit() {
            return limit;
        }

        public void setLimit(int limit) {
            this.limit = limit;
        }
    }
}
