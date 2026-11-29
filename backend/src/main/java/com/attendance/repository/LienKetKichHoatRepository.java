package com.attendance.repository;

import com.attendance.entity.LienKetKichHoat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LienKetKichHoatRepository extends JpaRepository<LienKetKichHoat, Long> {
    Optional<LienKetKichHoat> findByGiaTriToken(String token);
    List<LienKetKichHoat> findByTruongMaTruongAndDaSuDungFalse(String maTruong);
}
