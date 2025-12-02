package com.scan.eats.service;

import com.scan.eats.model.Restaurant;
import com.scan.eats.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository repo;

    public RestaurantService(RestaurantRepository repo) {
        this.repo = repo;
    }

    public List<Restaurant> getAllRestaurants() {
        return repo.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return repo.findById(id);
    }

    public void addRestaurant(Restaurant r) {
        repo.save(r);
    }

    public void deleteRestaurant(Long id) {
        repo.delete(id);
    }
}
