package com.blueprints.core.jpa;

import com.blueprints.core.model.Blueprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BlueprintJpaRepository extends JpaRepository<Blueprint, UUID> {
}
