package com.attendance.repository;
import com.attendance.entity.Truong;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface TruongRepository extends JpaRepository<Truong, String> {
    Optional<Truong> findByMaTruong(String maTruong);
}
