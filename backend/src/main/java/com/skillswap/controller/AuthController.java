package com.skillswap.controller;
import com.skillswap.dto.Dtos.*; import com.skillswap.model.*; import com.skillswap.repo.*; import com.skillswap.security.JwtService; import com.skillswap.service.CoreService;
import jakarta.validation.Valid; import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional; import org.springframework.web.bind.annotation.*;
import java.time.Instant; import java.util.*;
@RestController @RequestMapping("/api") public class AuthController {
 private final CoreService core; private final JwtService jwt; private final PasswordEncoder enc;
 @Value("${skillswap.college-name}") String college;
 public AuthController(CoreService c,JwtService j,PasswordEncoder e){core=c;jwt=j;enc=e;}
 @GetMapping("/health") Map<String,Object> health(){ return Map.of("status","ok","college",college); }
 @PostMapping("/auth/register") @Transactional Map<String,Object> register(@Valid @RequestBody Register r){
  if(core.users.findByEmail(r.email().toLowerCase()).isPresent()) throw CoreService.err(HttpStatus.CONFLICT,"Email already registered");
  var u=new User(); u.fullName=r.fullName(); u.email=r.email().toLowerCase(); u.passwordHash=enc.encode(r.password());
  u.bio=r.bio(); u.collegeName=college; core.users.save(u); core.wallet(u);
  String token=core.issueToken(u,Enums.TokenType.EMAIL_VERIFY,24);
  var out=new HashMap<String,Object>(); out.put("message","Registered. Verify your email to continue.");
  if("dev-log".equals(core.mailMode)) out.put("devVerificationToken",token); // local dev only, never in production mail mode
  return out; }
 @PostMapping("/auth/verify-email") Map<String,Object> verify(@Valid @RequestBody TokenReq r){
  var u=core.consumeToken(r.token(),Enums.TokenType.EMAIL_VERIFY); u.emailVerified=true; core.users.save(u);
  return Map.of("message","Email verified"); }
 @PostMapping("/auth/resend-verification") Map<String,Object> resend(@Valid @RequestBody EmailReq r){
  var out=new HashMap<String,Object>(); out.put("message","If the account exists, a verification email was sent.");
  core.users.findByEmail(r.email().toLowerCase()).filter(u->!u.emailVerified).ifPresent(u->{
    String t=core.issueToken(u,Enums.TokenType.EMAIL_VERIFY,24);
    if("dev-log".equals(core.mailMode)) out.put("devVerificationToken",t); });
  return out; }
 @PostMapping("/auth/login") Map<String,Object> login(@Valid @RequestBody Login r){
  var u=core.users.findByEmail(r.email().toLowerCase()).orElseThrow(()->CoreService.err(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
  if(u.lockedUntil!=null && u.lockedUntil.isAfter(Instant.now())) throw CoreService.err(HttpStatus.LOCKED,"Account temporarily locked");
  if(!enc.matches(r.password(),u.passwordHash)){ u.failedAttempts++;
    if(u.failedAttempts>=5){ u.lockedUntil=Instant.now().plusSeconds(900); u.failedAttempts=0; }
    core.users.save(u); throw CoreService.err(HttpStatus.UNAUTHORIZED,"Invalid credentials"); }
  if(!u.emailVerified) throw CoreService.err(HttpStatus.FORBIDDEN,"Email not verified");
  u.failedAttempts=0; core.users.save(u);
  return Map.of("token",jwt.issue(u.email,u.role.name()),"user",Views.user(u)); }
 @PostMapping("/auth/forgot-password") Map<String,Object> forgot(@Valid @RequestBody EmailReq r){
  var out=new HashMap<String,Object>(); out.put("message","If the account exists, a reset email was sent.");
  core.users.findByEmail(r.email().toLowerCase()).ifPresent(u->{
    String t=core.issueToken(u,Enums.TokenType.PASSWORD_RESET,1);
    if("dev-log".equals(core.mailMode)) out.put("devResetToken",t); });
  return out; }
 @PostMapping("/auth/reset-password") Map<String,Object> reset(@Valid @RequestBody ResetReq r){
  var u=core.consumeToken(r.token(),Enums.TokenType.PASSWORD_RESET);
  u.passwordHash=enc.encode(r.newPassword()); core.users.save(u); return Map.of("message","Password reset"); }
}
