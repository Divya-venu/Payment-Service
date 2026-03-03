package com.tradeaxis.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;


import com.tradeaxis.payment.entity.Refunds;

public interface RefundRepository extends JpaRepository<Refunds, String> {
	

}
