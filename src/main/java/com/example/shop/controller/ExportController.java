package com.example.shop.controller;
import com.example.shop.repository.*;
import com.example.shop.service.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/admin/export")
public class ExportController {
 private final CatalogService catalog;private final SaleService sales;private final JdbcTemplate jdbc;
 public ExportController(CatalogService c,SaleService s,JdbcTemplate j){catalog=c;sales=s;jdbc=j;}
 public static String cell(Object value){String s=String.valueOf(value);if(s.matches("^[=+@\\-\\t\\r].*"))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
 private ResponseEntity<byte[]> download(String name,String type,String text){return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+name+"\"").contentType(MediaType.parseMediaType(type)).body(text.getBytes(StandardCharsets.UTF_8));}
 @GetMapping("/products.csv") public ResponseEntity<byte[]> products(){StringBuilder s=new StringBuilder("SKU,Name,Price,Stock,ReorderLevel,Active\r\n");for(var p:catalog.all())s.append(cell(p.getSku())).append(',').append(cell(p.getName())).append(',').append(p.getPrice()).append(',').append(p.getStock()).append(',').append(p.getReorderLevel()).append(',').append(p.isActive()).append("\r\n");return download("products.csv","text/csv;charset=UTF-8",s.toString());}
 @GetMapping("/sales.csv") public ResponseEntity<byte[]> sales(){StringBuilder s=new StringBuilder("Bill,Date,Gross,Refunds,Net\r\n");for(var b:sales.all())s.append(b.getId()).append(',').append(b.getCreatedAt()).append(',').append(b.getTotal()).append(',').append(b.getRefundTotal()).append(',').append(b.getNetTotal()).append("\r\n");return download("sales.csv","text/csv;charset=UTF-8",s.toString());}
 @GetMapping("/backup.sql") public ResponseEntity<byte[]> backup() throws java.sql.SQLException{
  try(var connection=jdbc.getDataSource().getConnection()){
   if(!connection.getMetaData().getDatabaseProductName().equals("H2"))return ResponseEntity.status(409).body("Use pg_dump for PostgreSQL backups. See docs/BACKUP.md.".getBytes(StandardCharsets.UTF_8));
  }
  List<String> lines=jdbc.queryForList("SCRIPT",String.class);return download("shop-backup.sql","application/sql",String.join("\n",lines));
 }
}
