package group.digitalspeak.taskly.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import group.digitalspeak.taskly.model.entity.Space;

public interface SpaceRepository extends JpaRepository<Space, UUID> {

}
