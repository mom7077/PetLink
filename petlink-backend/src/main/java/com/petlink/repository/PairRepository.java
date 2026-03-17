package com.petlink.repository;

import com.petlink.entity.Pair;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PairRepository extends JpaRepository<Pair, String> {
}
