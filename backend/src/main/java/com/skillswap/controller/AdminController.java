package com.skillswap.controller;
import com.skillswap.dto.Dtos.*; import com.skillswap.model.*; import com.skillswap.repo.*; import com.skillswap.service.CoreService;
import jakarta.validation.Valid; import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api") public class AdminController {
 private final CoreService core; private final SwapRepo swaps; private final SessionRepo sessions; private final ReportRepo reports;
 public AdminController(CoreService c,SwapRepo s,SessionRepo se,ReportRepo r){core=c;swaps=s;sessions=se;reports=r;}
 @GetMapping("/admin/students") List<Map<String,Object>> students(){
  return core.users.findAll().stream().map(Views::user).toList(); }
 @GetMapping("/admin/overview") Map<String,Object> overview(){
  return Map.of("students",core.users.count(),"swaps",swaps.count(),"sessions",sessions.count(),
   "openReports",reports.findAllByOrderByCreatedAtDesc().stream().filter(r->"OPEN".equals(r.status)).count()); }
 @GetMapping("/admin/reports") List<Map<String,Object>> reports(){
  return reports.findAllByOrderByCreatedAtDesc().stream().map(r->Map.<String,Object>of(
   "id",r.id,"targetType",r.targetType,"targetId",r.targetId,"reason",r.reason,"status",r.status)).toList(); }
 @GetMapping("/admin/audit") List<Map<String,Object>> audit(){
  return core.audits.findAllByOrderByCreatedAtDesc().stream().limit(100).map(a->Map.<String,Object>of(
   "actor",String.valueOf(a.actorEmail),"action",a.action,"details",String.valueOf(a.details),"at",String.valueOf(a.createdAt))).toList(); }
 // NOTE: no admin endpoint reads private messages - by design.
 @PostMapping("/verifier/verify") Map<String,Object> verify(Authentication a,@Valid @RequestBody VerifyReq r){
  var u=core.users.findById(r.userId()).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"User not found"));
  u.verificationStatus=Enums.VerificationStatus.valueOf(r.status()); core.users.save(u);
  core.audit(((User)a.getPrincipal()).email,"VERIFICATION_"+r.status(),"user "+u.email);
  core.notify(u,"Your college verification status is now "+r.status());
  return Views.user(u); }
 @GetMapping("/verifier/pending") List<Map<String,Object>> pending(){
  return core.users.findAll().stream().filter(u->u.role==Enums.Role.STUDENT).map(Views::user).toList(); }
}
