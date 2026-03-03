package com.example.bai4.controller;

import com.example.bai4.model.Product;
import com.example.bai4.service.CategoryService;
import com.example.bai4.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;
    
    @GetMapping
    public String index(Model model) {
        model.addAttribute("listproduct", productService.getAll());
        return "product/products";
    }
    
    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }
    
    @PostMapping("/create")
    public String create(@Valid @ModelAttribute Product product, 
                        BindingResult result,
                        @RequestParam("imageProduct") MultipartFile imageProduct,
                        @RequestParam("category.id") int categoryId,
                        Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
        
        if (imageProduct.isEmpty()) {
            result.rejectValue("image", "error.product", "Vui lòng chọn hình ảnh");
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
        
        try {
            product.setCategory(categoryService.get(categoryId));
            productService.updateImage(product, imageProduct);
            productService.add(product);
            return "redirect:/products";
        } catch (IllegalArgumentException e) {
            result.rejectValue("image", "error.product", e.getMessage());
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
    }
    
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Product product = productService.get(id);
        if (product == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }
    
    @PostMapping("/edit/{id}")
    public String edit(@PathVariable int id,
                      @Valid @ModelAttribute Product product,
                      BindingResult result,
                      @RequestParam("imageProduct") MultipartFile imageProduct,
                      @RequestParam("category.id") int categoryId,
                      Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
        
        product.setId(id);
        product.setCategory(categoryService.get(categoryId));
        
        if (!imageProduct.isEmpty()) {
            try {
                productService.updateImage(product, imageProduct);
            } catch (IllegalArgumentException e) {
                result.rejectValue("image", "error.product", e.getMessage());
                model.addAttribute("categories", categoryService.getAll());
                return "product/edit";
            }
        } else {
            Product existingProduct = productService.get(id);
            if (existingProduct != null) {
                product.setImage(existingProduct.getImage());
            }
        }
        
        productService.update(product);
        return "redirect:/products";
    }
    
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        productService.delete(id);
        return "redirect:/products";
    }
    
    @GetMapping("/home/search")
    public String search(@RequestParam(required = false) String keyword, Model model) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            model.addAttribute("listproduct", 
                productService.getAll().stream()
                    .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()))
                    .toList());
        } else {
            model.addAttribute("listproduct", productService.getAll());
        }
        return "product/products";
    }
}
