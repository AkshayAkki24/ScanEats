package com.scan.eats.repository;


import com.scan.eats.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.stereotype.Repository;

@Repository
@EnableJpaRepositories
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {


}
