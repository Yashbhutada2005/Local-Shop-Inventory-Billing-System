package com.example.shop.controller;

import com.example.shop.service.CatalogService;
import com.example.shop.service.SaleService;
import com.example.shop.service.SaleService.LineInput;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SaleController {
    private final CatalogService catalog;
    private final SaleService sales;

    public SaleController(CatalogService catalog, SaleService sales) {
        this.catalog = catalog;
        this.sales = sales;
    }

    @GetMapping("/sales/new")
    public String newSale(Model model) {
        model.addAttribute("products", catalog.active());
        model.addAttribute("rows", List.of(1));
        return "sale-form";
    }

    @PostMapping("/sales")
    public String create(@RequestParam("productId") List<String> productIds,
            @RequestParam("quantity") List<String> quantities,
            @RequestParam(defaultValue="0") java.math.BigDecimal discount,
            @RequestParam(defaultValue="0") java.math.BigDecimal tax, RedirectAttributes redirect) {
        try {
            if (productIds.size() != quantities.size()) {
                throw new IllegalArgumentException("Bill items were incomplete.");
            }
            List<LineInput> lines = new ArrayList<>();
            for (int i = 0; i < productIds.size(); i++) {
                String id = productIds.get(i).trim();
                String quantity = quantities.get(i).trim();
                if (id.isEmpty() && quantity.isEmpty()) continue;
                if (id.isEmpty() || quantity.isEmpty()) {
                    throw new IllegalArgumentException("Choose a product and quantity on each used row.");
                }
                lines.add(new LineInput(Long.parseLong(id), Integer.parseInt(quantity)));
            }
            long saleId = sales.create(lines,discount,tax).getId();
            redirect.addFlashAttribute("success", "Bill created and stock updated.");
            return "redirect:/sales/" + saleId;
        } catch (IllegalArgumentException | ArithmeticException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/sales/new";
        }
    }

    @GetMapping("/sales")
    public String list(Model model) {
        model.addAttribute("sales", sales.all());
        return "sales";
    }

    @GetMapping("/sales/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("sale", sales.get(id));
        return "sale-detail";
    }

    @PostMapping("/sales/{saleId}/returns")
    public String returnItem(@PathVariable long saleId, @RequestParam long itemId,
            @RequestParam int quantity, RedirectAttributes redirect) {
        try {
            sales.returnItem(saleId, itemId, quantity);
            redirect.addFlashAttribute("success", "Return recorded and stock restored.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/sales/" + saleId;
    }
}
