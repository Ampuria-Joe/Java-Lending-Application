package com.lending.product;
import org.springframework.data.jpa.repository.JpaRepository;
import com.lending.product.LoanProduct;
public interface LoanProductRepository extends JpaRepository<LoanProduct, Long> {
}
