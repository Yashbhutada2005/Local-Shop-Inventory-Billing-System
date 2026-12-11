package com.example.shop.controller;

import com.example.shop.service.CatalogService;
import com.example.shop.service.SaleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final CatalogService catalog;
    private final SaleService sales;

    public HomeController(CatalogService catalog, SaleService sales) {
        this.catalog = catalog;
        this.sales = sales;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("productCount", catalog.active().size());
        model.addAttribute("lowStock", catalog.lowStock());
        var allSales = sales.all();
        model.addAttribute("saleCount", allSales.size());
        model.addAttribute("recentSales", allSales.stream().limit(5).toList());
        model.addAttribute("netRevenue", sales.netRevenue());
        return "home";
    }
}
