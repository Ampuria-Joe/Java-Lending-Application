package com.lending.product;
import jakarta.validation.Valid; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/products") public class ProductController {
 private final ProductService service; public ProductController(ProductService s){service=s;}
 @PostMapping public LoanProduct create(@Valid @RequestBody ProductRequest r){return service.create(r);}
 @GetMapping public List<LoanProduct> all(){return service.all();}
 @GetMapping("/{id}") public LoanProduct get(@PathVariable Long id){return service.get(id);}
 @PutMapping("/{id}") public LoanProduct update(@PathVariable Long id,@Valid @RequestBody ProductRequest r){return service.update(id,r);}
}
