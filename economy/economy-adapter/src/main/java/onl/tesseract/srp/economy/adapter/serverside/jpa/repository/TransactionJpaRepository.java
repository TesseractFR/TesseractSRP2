package onl.tesseract.srp.economy.adapter.serverside.jpa.repository;

import onl.tesseract.srp.economy.adapter.serverside.jpa.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, Long> {
}
