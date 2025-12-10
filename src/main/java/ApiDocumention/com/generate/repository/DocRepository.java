package ApiDocumention.com.generate.repository;

import ApiDocumention.com.generate.entity.Doc;
import ApiDocumention.com.generate.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocRepository extends JpaRepository<Doc, Long> {
    List<Doc> findByUserOrderByCreatedAtDesc(User user);
}

