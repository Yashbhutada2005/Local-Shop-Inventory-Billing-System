package com.example.shop.controller;

import com.example.shop.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProductController {
    private final CatalogService catalog;

    public ProductController(CatalogService catalog) { this.catalog = catalog; }

    @GetMapping("/products")
    public String list(@RequestParam(defaultValue = "") String q, Model model) {
        String query = q.trim().toLowerCase();
        model.addAttribute("products", catalog.all().stream()
                .filter(p -> query.isEmpty() || p.getName().toLowerCase().contains(query)
                        || p.getSku().toLowerCase().contains(query)).toList());
        model.addAttribute("q", q);
        return "products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("form", new ProductForm());
        prepareForm(model, null);
        return "product-form";
    }

    @PostMapping("/products")
    public String create(@Valid @ModelAttribute("form") ProductForm form, BindingResult errors,
            Model model, RedirectAttributes redirect) {
        prepareForm(model, null);
        if (errors.hasErrors()) return "product-form";
        try {
            catalog.create(form.getSku(), form.getName(), form.getPrice(),
                    form.getStock(), form.getReorderLevel());
            redirect.addFlashAttribute("success", "Product added.");
            return "redirect:/products";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "product-form";
        }
    }

    @GetMapping("/products/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAttribute("form", ProductForm.from(catalog.get(id)));
        prepareForm(model, id);
        return "product-form";
    }

    @PostMapping("/products/{id}")
    public String update(@PathVariable long id, @Valid @ModelAttribute("form") ProductForm form,
            BindingResult errors, Model model, RedirectAttributes redirect) {
        prepareForm(model, id);
        if (errors.hasErrors()) return "product-form";
        try {
            catalog.update(id, form.getSku(), form.getName(), form.getPrice(),
                    form.getStock(), form.getReorderLevel());
            redirect.addFlashAttribute("success", "Product updated.");
            return "redirect:/products";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "product-form";
        }
    }

    @PostMapping("/products/{id}/archive")
    public String archive(@PathVariable long id, RedirectAttributes redirect) {
        catalog.setActive(id, false);
        redirect.addFlashAttribute("success", "Product archived.");
        return "redirect:/products";
    }

    @PostMapping("/products/{id}/restore")
    public String restore(@PathVariable long id, RedirectAttributes redirect) {
        catalog.setActive(id, true);
        redirect.addFlashAttribute("success", "Product restored.");
        return "redirect:/products";
    }

    private void prepareForm(Model model, Long id) {
        model.addAttribute("editing", id != null);
        model.addAttribute("formAction", id == null ? "/products" : "/products/" + id);
    }
}
