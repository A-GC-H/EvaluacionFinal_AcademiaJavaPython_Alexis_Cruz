package com.axity.vehiclerental.repository;

import com.axity.vehiclerental.entity.Rental;
import com.axity.vehiclerental.entity.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByStatusOrderByStartDateDesc(RentalStatus status);
    List<Rental> findAllByOrderByCreatedAtDesc();
}
