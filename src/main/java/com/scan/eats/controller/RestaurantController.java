package com.scan.eats.controller;

import com.scan.eats.model.Restaurant;
import com.scan.eats.repository.RestaurantRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000") //React Frontend
@RestController
@RequestMapping("/api/restraurants")
public class RestaurantController {

    private final RestaurantRepository repo;

    public RestaurantController(RestaurantRepository repo){
        this.repo = repo;
    }

    @GetMapping
    public List<Restaurant> getAll(){
        return repo.findAll();
    }

    @PostMapping
    public Restaurant addRestraurant(@RequestBody Restaurant restaurant){
        return repo.save(restaurant);
    }

    @DeleteMapping
    public void deleteRestraurant(@PathVariable Long id){
        repo.deleteById(id);
    }
}
