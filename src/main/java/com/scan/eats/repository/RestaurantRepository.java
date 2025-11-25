package com.scan.eats.repository;


import com.scan.eats.model.Restaurant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RestaurantRepository {

    private final JdbcTemplate jdbcTemplate;

    public RestaurantRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Restaurant> findAll() {
        String sql = "SELECT id, name, cuisine, rating, price, time, image FROM scaneats.restaurant";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Restaurant.class));
    }

    public Restaurant findById(Long id) {
        String sql = "SELECT id, name, cuisine, rating, price, time, image FROM scaneats.restaurant WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(Restaurant.class), id);
    }

    public int save(Restaurant r) {
        String sql = "INSERT INTO scaneats.restaurant (name, cuisine, rating, price, time, image) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, r.getName(), r.getCuisine(), r.getRating(),
                r.getPrice(), r.getTime(), r.getImage());
    }

    public int delete(Long id) {
        String sql = "DELETE FROM scaneats.restaurant WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }


}
