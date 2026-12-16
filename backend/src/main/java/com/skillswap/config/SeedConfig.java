package com.skillswap.config;
import com.skillswap.model.*; import com.skillswap.service.CoreService;
import org.springframework.beans.factory.annotation.Value; import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*; import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class SeedConfig {
 @Bean CommandLineRunner seed(CoreService core,PasswordEncoder enc,
   @Value("${skillswap.seed-dev-accounts}") boolean seedDev,
   @Value("${skillswap.admin-email:}") String adminEmail,@Value("${skillswap.admin-password:}") String adminPw,
   @Value("${skillswap.college-name}") String college){
  return args->{
   if(!adminEmail.isBlank() && !adminPw.isBlank() && core.users.findByEmail(adminEmail).isEmpty()){
     var u=new User(); u.fullName="Administrator"; u.email=adminEmail; u.passwordHash=enc.encode(adminPw);
     u.role=Enums.Role.ADMIN; u.emailVerified=true; u.verificationStatus=Enums.VerificationStatus.VERIFIED; u.collegeName=college;
     core.users.save(u); core.wallet(u); core.audit("system","ADMIN_BOOTSTRAP",adminEmail); }
   if(seedDev){ // DEVELOPMENT ONLY sample accounts - never enable in production
     mk(core,enc,college,"Demo Student One","student1@skillswap.dev","Student@123",Enums.Role.STUDENT,50);
     mk(core,enc,college,"Demo Student Two","student2@skillswap.dev","Student@123",Enums.Role.STUDENT,50);
     mk(core,enc,college,"Demo Verifier","verifier@skillswap.dev","Verifier@123",Enums.Role.VERIFIER,0);
     mk(core,enc,college,"Demo Admin","admin@skillswap.dev","Admin@123",Enums.Role.ADMIN,0); }
  }; }
 static void mk(CoreService core,PasswordEncoder enc,String college,String name,String email,String pw,Enums.Role role,int credits){
  if(core.users.findByEmail(email).isPresent()) return;
  var u=new User(); u.fullName=name; u.email=email; u.passwordHash=enc.encode(pw); u.role=role;
  u.emailVerified=true; u.verificationStatus=Enums.VerificationStatus.VERIFIED; u.collegeName=college;
  core.users.save(u); core.wallet(u);
  if(credits>0) core.credit(u,credits,Enums.TxType.ADMIN_ADJUST,"seed-"+email); }
}
