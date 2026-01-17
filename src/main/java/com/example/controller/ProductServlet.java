package com.example.controller;

import com.example.dao.ProductDAO;
import com.example.model.Product;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * ProductServlet handles all product-related operations
 * Supports actions: list, new, edit, delete, save
 */
@WebServlet("/products")
public class ProductServlet extends HttpServlet {
    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "new":
                showNewForm(request, response);
                break;
            case "edit":
                showEditForm(request, response);
                break;
            case "delete":
                deleteProduct(request, response);
                break;
            default:
                listProducts(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("save".equals(action)) {
            saveProduct(request, response);
        }
    }

    /**
     * Display list of all products
     */
    private void listProducts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Product> products = productDAO.getAllProducts();
        request.setAttribute("products", products);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/product-list.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Show form for creating new product
     */
    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/product-form.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Show form for editing existing product
     */
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        Product product = productDAO.getProductById(id);

        if (product != null) {
            request.setAttribute("product", product);
        }

        RequestDispatcher dispatcher = request.getRequestDispatcher("/product-form.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Save product (create or update)
     */
    private void saveProduct(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String priceStr = request.getParameter("price");
        String description = request.getParameter("description");

        try {
            Product product = new Product();
            product.setName(name);
            product.setPrice(Double.parseDouble(priceStr));
            product.setDescription(description);

            if (idStr != null && !idStr.isEmpty()) {
                // Update existing product
                product.setId(Integer.parseInt(idStr));
                productDAO.updateProduct(product);
            } else {
                // Create new product
                productDAO.insertProduct(product);
            }

            response.sendRedirect("products?action=list");
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid price format");
            RequestDispatcher dispatcher = request.getRequestDispatcher("/product-form.jsp");
            dispatcher.forward(request, response);
        }
    }

    /**
     * Delete product by ID
     */
    private void deleteProduct(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        productDAO.deleteProduct(id);
        response.sendRedirect("products?action=list");
    }
}
