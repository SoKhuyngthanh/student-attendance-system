package com.attendance.repository;
import com.attendance.entity.CauHinhTruong;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CauHinhTruongRepository extends JpaRepository<CauHinhTruong, Long> {
    Optional<CauHinhTruong> findByTruongMaTruong(String maTruong);
}
