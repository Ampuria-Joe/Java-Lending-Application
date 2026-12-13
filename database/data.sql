-- Optional sample data for H2; run manually after schema creation.
INSERT INTO customers(first_name,last_name,email,phone_number,loan_limit) VALUES ('John','Kamau','john@example.com','+254712345678',50000.00);
INSERT INTO loan_products(name,min_amount,max_amount,interest_rate,tenure,tenure_type,service_fee_type,service_fee_value,daily_fee_rate,late_fee_amount,days_after_due_before_fees,max_installments,active) VALUES ('Quick Cash 30',500.00,20000.00,10.00,30,'DAYS','PERCENTAGE',2.00,0.50,200.00,3,3,TRUE);
