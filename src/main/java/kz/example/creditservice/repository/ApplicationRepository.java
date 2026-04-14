package kz.example.creditservice.repository;

import kz.example.creditservice.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    /** Выборка заявок с ml_score > 60. */
    List<Application> findAllByMlScoreGreaterThan(double threshold);

    /** Все заявки, отсортированные по ml_score по убыванию (для админа). */
    List<Application> findAllByOrderByMlScoreDesc();
}
