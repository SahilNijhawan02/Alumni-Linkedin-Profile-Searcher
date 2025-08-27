package com.alumni.repository;

import com.alumni.model.AlumniProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlumniProfileRepository extends JpaRepository<AlumniProfile, Long> {

    @Query("SELECT a FROM AlumniProfile a WHERE " +
           "LOWER(a.university) LIKE LOWER(CONCAT('%', :university, '%')) AND " +
           "LOWER(a.currentRole) LIKE LOWER(CONCAT('%', :designation, '%')) " +
           "AND (:passoutYear IS NULL OR a.passoutYear = :passoutYear)")
    List<AlumniProfile> findByUniversityAndDesignationAndPassoutYear(
            @Param("university") String university,
            @Param("designation") String designation,
            @Param("passoutYear") Integer passoutYear
    );

    @Query("SELECT a FROM AlumniProfile a WHERE " +
           "LOWER(a.university) LIKE LOWER(CONCAT('%', :university, '%')) AND " +
           "LOWER(a.currentRole) LIKE LOWER(CONCAT('%', :designation, '%'))")
    List<AlumniProfile> findByUniversityAndDesignation(
            @Param("university") String university,
            @Param("designation") String designation
    );

    List<AlumniProfile> findByUniversityContainingIgnoreCase(String university);
} 