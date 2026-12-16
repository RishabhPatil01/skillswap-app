package com.skillswap.service;
import com.skillswap.model.*; import com.skillswap.repo.*;
import org.springframework.beans.factory.annotation.Value; import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.security.*; import java.time.Instant; import java.util.*;
@Service public class CoreService {
 public final UserRepo users; public final WalletRepo wallets; public final CreditTxRepo txs;
 public final NotificationRepo notifs; public final AuditRepo audits; public final AuthTokenRepo tokens;
 @Value("${skillswap.credit-reward}") public int creditReward;
 @Value("${skillswap.mail-mode}") public String mailMode;
 public CoreService(UserRepo u,WalletRepo w,CreditTxRepo t,NotificationRepo n,AuditRepo a,AuthTokenRepo tk){
  users=u;wallets=w;txs=t;notifs=n;audits=a;tokens=tk; }
 public static ResponseStatusException err(HttpStatus s,String m){ return new ResponseStatusException(s,m); }
 public Wallet wallet(User u){ return wallets.findByUser(u).orElseGet(()->{ var w=new Wallet(); w.user=u; return wallets.save(w); }); }
 public void notify(User u,String text){ var n=new Notification(); n.user=u; n.text=text; notifs.save(n); }
 public void audit(String actor,String action,String details){ var a=new AuditLog(); a.actorEmail=actor; a.action=action; a.details=details; audits.save(a); }
 public String hash(String raw){ try{ var d=MessageDigest.getInstance("SHA-256").digest(raw.getBytes());
   return HexFormat.of().formatHex(d);}catch(Exception e){throw new RuntimeException(e);} }
 /** Creates a one-time token. In dev-log mail mode the raw token is returned to the caller for local testing only. */
 public String issueToken(User u,Enums.TokenType type,long hours){
   String raw=UUID.randomUUID()+"."+UUID.randomUUID();
   var t=new AuthToken(); t.user=u; t.tokenHash=hash(raw); t.type=type; t.expiresAt=Instant.now().plusSeconds(hours*3600); tokens.save(t);
   if("dev-log".equals(mailMode)) System.out.println("[DEV MAIL] "+type+" token for "+u.email+": "+raw);
   return raw; }
 public User consumeToken(String raw,Enums.TokenType type){
   var t=tokens.findByTokenHash(hash(raw)).orElseThrow(()->err(HttpStatus.BAD_REQUEST,"Invalid token"));
   if(t.used||t.type!=type||t.expiresAt.isBefore(Instant.now())) throw err(HttpStatus.BAD_REQUEST,"Token expired or already used");
   t.used=true; tokens.save(t); return t.user; }
 /** Atomic ledger credit. Duplicate reference+type is rejected by DB unique constraint and pre-check. */
 public synchronized void credit(User u,int amount,Enums.TxType type,String ref){
   if(txs.existsByReferenceAndType(ref,type)) throw err(HttpStatus.CONFLICT,"Duplicate credit transaction");
   var w=wallet(u); w.balance+=amount; if(amount>0)w.totalEarned+=amount; wallets.save(w);
   var tx=new CreditTx(); tx.wallet=w; tx.amount=amount; tx.type=type; tx.reference=ref; txs.save(tx); }
 public synchronized void debit(User u,int amount,String ref){
   var w=wallet(u); if(w.balance<amount) throw err(HttpStatus.BAD_REQUEST,"Insufficient credit balance");
   if(txs.existsByReferenceAndType(ref,Enums.TxType.SPEND)) throw err(HttpStatus.CONFLICT,"Duplicate debit");
   w.balance-=amount; w.totalSpent+=amount; wallets.save(w);
   var tx=new CreditTx(); tx.wallet=w; tx.amount=-amount; tx.type=Enums.TxType.SPEND; tx.reference=ref; txs.save(tx); }
}
