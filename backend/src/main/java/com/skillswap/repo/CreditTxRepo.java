package com.skillswap.repo;
import com.skillswap.model.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CreditTxRepo extends JpaRepository<CreditTx,Long> { List<CreditTx> findByWalletOrderByCreatedAtDesc(Wallet w); boolean existsByReferenceAndType(String r,Enums.TxType t); }
