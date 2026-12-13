package com.lending.customer;
import org.springframework.data.jpa.repository.JpaRepository;
import com.lending.customer.Customer;
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
