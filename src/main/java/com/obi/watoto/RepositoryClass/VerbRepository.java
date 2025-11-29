package com.obi.watoto.RepositoryClass;

import com.obi.watoto.EntityClass.VerbEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VerbRepository extends JpaRepository<VerbEntity, Long> {

    List<VerbEntity> findByKidName(String kidName);

    boolean existsByWordAndKidName(String word, String kidName);

    @Query("SELECT COUNT(v) FROM VerbEntity v WHERE v.kidName = :kidName")
    long countByKidName(@Param("kidName") String kidName);
}