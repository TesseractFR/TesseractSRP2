package onl.tesseract.srp.economy.adapter.serverside.jpa.repository;

import onl.tesseract.srp.economy.adapter.serverside.jpa.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AccountJpaRepository extends JpaRepository<AccountEntity, UUID> {
}
