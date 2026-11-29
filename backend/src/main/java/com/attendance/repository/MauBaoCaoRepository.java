package com.attendance.repository;
import com.attendance.entity.MauBaoCao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MauBaoCaoRepository extends JpaRepository<MauBaoCao, Long> {
    List<MauBaoCao> findByGiangVienId(Long gvId);
}
