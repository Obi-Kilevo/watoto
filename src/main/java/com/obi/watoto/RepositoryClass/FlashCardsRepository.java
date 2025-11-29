package com.obi.watoto.RepositoryClass;

import com.obi.watoto.EntityClass.FlashCardsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlashCardsRepository extends JpaRepository<FlashCardsEntity, Long> {

    List<FlashCardsEntity> findByLevel(Integer level);

    @Query("SELECT DISTINCT f.level FROM FlashCardsEntity f ORDER BY f.level")
    List<Integer> findDistinctLevels();
}