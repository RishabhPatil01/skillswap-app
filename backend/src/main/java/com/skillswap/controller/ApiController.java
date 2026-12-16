package com.skillswap.controller;
import com.skillswap.dto.Dtos.*; import com.skillswap.model.*; import com.skillswap.repo.*; import com.skillswap.service.CoreService;
import jakarta.validation.Valid; import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional; import org.springframework.web.bind.annotation.*;
import java.time.Instant; import java.util.*;
@RestController @RequestMapping("/api") public class ApiController {
 private final CoreService core; private final SkillRepo skills; private final InterestRepo interests;
 private final SwapRepo swaps; private final SessionRepo sessions; private final ConversationRepo convs;
 private final MessageRepo messages; private final ReviewRepo reviews; private final ReportRepo reports;
 private final PasswordEncoder enc;
 public ApiController(CoreService c,SkillRepo s,InterestRepo i,SwapRepo sw,SessionRepo se,ConversationRepo cv,
   MessageRepo m,ReviewRepo r,ReportRepo rp,PasswordEncoder e){
  core=c;skills=s;interests=i;swaps=sw;sessions=se;convs=cv;messages=m;reviews=r;reports=rp;enc=e; }
 static User me(Authentication a){ return (User)a.getPrincipal(); }
 static void own(boolean ok){ if(!ok) throw CoreService.err(HttpStatus.FORBIDDEN,"Not allowed"); }

 @GetMapping("/me") Map<String,Object> myProfile(Authentication a){ return Views.user(me(a)); }
 @PutMapping("/me/profile") Map<String,Object> profile(Authentication a,@RequestBody ProfileReq r){
  var u=me(a); if(r.fullName()!=null)u.fullName=r.fullName(); if(r.bio()!=null)u.bio=r.bio();
  core.users.save(u); return Views.user(u); }
 @PostMapping("/me/password") Map<String,Object> password(Authentication a,@Valid @RequestBody PasswordReq r){
  var u=me(a); own(enc.matches(r.currentPassword(),u.passwordHash));
  u.passwordHash=enc.encode(r.newPassword()); core.users.save(u); return Map.of("message","Password changed"); }
 @GetMapping("/dashboard") Map<String,Object> dashboard(Authentication a){ var u=me(a); var w=core.wallet(u);
  var mySwaps=swaps.findByRequesterOrRecipientOrderByCreatedAtDesc(u,u);
  var mySessions=sessions.findByTeacherOrLearnerOrderByScheduledAtAsc(u,u);
  var m=new LinkedHashMap<String,Object>(); m.put("user",Views.user(u));
  m.put("balance",w.balance); m.put("totalEarned",w.totalEarned); m.put("totalSpent",w.totalSpent);
  m.put("mySkills",skills.findByOwner(u).stream().map(Views::skill).toList());
  m.put("interests",interests.findByOwner(u).stream().map(i->Map.of("id",i.id,"title",i.title,"category",String.valueOf(i.category))).toList());
  m.put("incoming",mySwaps.stream().filter(s->s.recipient.id.equals(u.id)).map(Views::swap).toList());
  m.put("outgoing",mySwaps.stream().filter(s->s.requester.id.equals(u.id)).map(Views::swap).toList());
  m.put("sessions",mySessions.stream().map(Views::session).toList());
  m.put("notifications",core.notifs.findByUserOrderByCreatedAtDesc(u).stream().limit(20)
    .map(n->Map.of("id",n.id,"text",n.text,"read",n.readFlag)).toList());
  return m; }
 @GetMapping("/wallet") Map<String,Object> wallet(Authentication a){ var w=core.wallet(me(a));
  return Map.of("balance",w.balance,"totalEarned",w.totalEarned,"totalSpent",w.totalSpent,
   "transactions",core.txs.findByWalletOrderByCreatedAtDesc(w).stream()
     .map(t->Map.of("id",t.id,"amount",t.amount,"type",t.type,"reference",t.reference,"at",String.valueOf(t.createdAt))).toList()); }
 @PostMapping("/notifications/{id}/read") Map<String,Object> readNotif(Authentication a,@PathVariable Long id){
  var n=core.notifs.findById(id).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Not found"));
  own(n.user.id.equals(me(a).id)); n.readFlag=true; core.notifs.save(n); return Map.of("message","Read"); }

 @GetMapping("/skills") List<Map<String,Object>> explore(@RequestParam(required=false) String q,
   @RequestParam(required=false) String category){
  return skills.findByActiveTrueOrderByCreatedAtDesc().stream()
   .filter(s->q==null||s.title.toLowerCase().contains(q.toLowerCase())||s.owner.fullName.toLowerCase().contains(q.toLowerCase()))
   .filter(s->category==null||category.equalsIgnoreCase(s.category)).map(Views::skill).toList(); }
 @PostMapping("/skills") Map<String,Object> createSkill(Authentication a,@Valid @RequestBody SkillReq r){
  var s=new SkillListing(); s.owner=me(a); apply(s,r); skills.save(s); return Views.skill(s); }
 @PutMapping("/skills/{id}") Map<String,Object> editSkill(Authentication a,@PathVariable Long id,@Valid @RequestBody SkillReq r){
  var s=skills.findById(id).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Skill not found"));
  own(s.owner.id.equals(me(a).id)); apply(s,r); skills.save(s); return Views.skill(s); }
 @DeleteMapping("/skills/{id}") Map<String,Object> deleteSkill(Authentication a,@PathVariable Long id){
  var s=skills.findById(id).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Skill not found"));
  own(s.owner.id.equals(me(a).id)); s.active=false; skills.save(s); return Map.of("message","Deleted"); }
 static void apply(SkillListing s,SkillReq r){ s.title=r.title();s.category=r.category();s.description=r.description();
  s.experienceLevel=r.experienceLevel();s.availability=r.availability();s.creditPrice=r.creditPrice(); }
 @PostMapping("/interests") Map<String,Object> interest(Authentication a,@Valid @RequestBody InterestReq r){
  var i=new LearningInterest(); i.owner=me(a); i.title=r.title(); i.category=r.category();
  i.experienceLevel=r.experienceLevel(); i.goals=r.goals(); interests.save(i);
  return Map.of("id",i.id,"title",i.title); }
 @DeleteMapping("/interests/{id}") Map<String,Object> delInterest(Authentication a,@PathVariable Long id){
  var i=interests.findById(id).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Not found"));
  own(i.owner.id.equals(me(a).id)); interests.delete(i); return Map.of("message","Deleted"); }
 @GetMapping("/students/{id}") Map<String,Object> student(@PathVariable Long id){
  var u=core.users.findById(id).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Not found"));
  var m=Views.user(u); m.remove("email");
  m.put("skills",skills.findByOwner(u).stream().filter(s->s.active).map(Views::skill).toList());
  m.put("reviews",reviews.findByReviewee(u).stream().map(r->Map.of("rating",r.rating,"comment",String.valueOf(r.comment))).toList());
  return m; }

 @PostMapping("/swaps") @Transactional Map<String,Object> createSwap(Authentication a,@Valid @RequestBody SwapReq r){
  var me=me(a); var skill=skills.findById(r.requestedSkillId())
    .orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Skill not found"));
  own(!skill.owner.id.equals(me.id));
  if(swaps.existsByRequesterAndRequestedSkillAndStatus(me,skill,Enums.SwapStatus.PENDING))
    throw CoreService.err(HttpStatus.CONFLICT,"Duplicate pending request");
  var s=new SwapRequest(); s.requester=me; s.recipient=skill.owner; s.requestedSkill=skill;
  s.method=Enums.SwapMethod.valueOf(r.method()); s.message=r.message();
  if(s.method==Enums.SwapMethod.DIRECT){ if(r.offeredSkillId()==null) throw CoreService.err(HttpStatus.BAD_REQUEST,"Direct exchange needs an offered skill");
    s.offeredSkill=skills.findById(r.offeredSkillId()).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Offered skill not found"));
    own(s.offeredSkill.owner.id.equals(me.id)); s.creditPrice=0; }
  else { s.creditPrice=skill.creditPrice; // server-side price, never from frontend
    if(core.wallet(me).balance<s.creditPrice) throw CoreService.err(HttpStatus.BAD_REQUEST,"Insufficient credit balance"); }
  swaps.save(s); core.notify(s.recipient,"New swap request for "+skill.title+" from "+me.fullName);
  return Views.swap(s); }
 @PostMapping("/swaps/{id}/{action}") @Transactional Map<String,Object> swapAction(Authentication a,@PathVariable Long id,@PathVariable String action){
  var me=me(a); var s=swaps.findById(id).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Not found"));
  if(s.status!=Enums.SwapStatus.PENDING) throw CoreService.err(HttpStatus.CONFLICT,"Request is no longer pending");
  switch(action){
   case "accept" -> { own(s.recipient.id.equals(me.id)); s.status=Enums.SwapStatus.ACCEPTED;
     if(s.method==Enums.SwapMethod.CREDIT) core.debit(s.requester,s.creditPrice,"swap-"+s.id);
     var c=new Conversation(); c.swapRequest=s; c.participantA=s.requester; c.participantB=s.recipient; convs.save(c);
     core.notify(s.requester,"Your swap request was accepted. Messaging is now unlocked."); }
   case "reject" -> { own(s.recipient.id.equals(me.id)); s.status=Enums.SwapStatus.REJECTED;
     core.notify(s.requester,"Your swap request was rejected."); }
   case "cancel" -> { own(s.requester.id.equals(me.id)); s.status=Enums.SwapStatus.CANCELLED; }
   default -> throw CoreService.err(HttpStatus.BAD_REQUEST,"Unknown action"); }
  swaps.save(s); return Views.swap(s); }

 @PostMapping("/sessions") Map<String,Object> createSession(Authentication a,@Valid @RequestBody SessionReq r){
  var me=me(a); var s=swaps.findById(r.swapRequestId()).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Swap not found"));
  own(s.requester.id.equals(me.id)||s.recipient.id.equals(me.id));
  if(s.status!=Enums.SwapStatus.ACCEPTED) throw CoreService.err(HttpStatus.CONFLICT,"Swap must be accepted first");
  var ses=new ExchangeSession(); ses.swapRequest=s; ses.teacher=s.recipient; ses.learner=s.requester;
  ses.scheduledAt=Instant.parse(r.scheduledAt()); ses.durationMinutes=r.durationMinutes(); ses.topic=r.topic();
  sessions.save(ses); core.notify(s.recipient.id.equals(me.id)?s.requester:s.recipient,"Session scheduled: "+r.topic());
  return Views.session(ses); }
 @PostMapping("/sessions/{id}/{action}") @Transactional Map<String,Object> sessionAction(Authentication a,@PathVariable Long id,@PathVariable String action){
  var me=me(a); var ses=sessions.findById(id).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Not found"));
  boolean isTeacher=ses.teacher.id.equals(me.id), isLearner=ses.learner.id.equals(me.id);
  own(isTeacher||isLearner);
  switch(action){
   case "cancel" -> { if(ses.status==Enums.SessionStatus.COMPLETED) throw CoreService.err(HttpStatus.CONFLICT,"Already completed");
     ses.status=Enums.SessionStatus.CANCELLED; }
   case "confirm-complete" -> { // two-participant confirmation: neither side can self-award
     if(ses.status==Enums.SessionStatus.COMPLETED||ses.status==Enums.SessionStatus.CANCELLED)
       throw CoreService.err(HttpStatus.CONFLICT,"Session already closed");
     if(isTeacher) ses.teacherConfirmed=true; if(isLearner) ses.learnerConfirmed=true;
     if(ses.teacherConfirmed&&ses.learnerConfirmed){ ses.status=Enums.SessionStatus.COMPLETED;
       if(!ses.rewardGranted){ ses.rewardGranted=true;
         core.credit(ses.teacher,core.creditReward,Enums.TxType.EARN,"session-"+ses.id);
         core.notify(ses.teacher,"You earned "+core.creditReward+" credits for teaching."); }
       ses.swapRequest.status=Enums.SwapStatus.COMPLETED; swaps.save(ses.swapRequest); } }
   default -> throw CoreService.err(HttpStatus.BAD_REQUEST,"Unknown action"); }
  sessions.save(ses); return Views.session(ses); }

 @GetMapping("/conversations") List<Map<String,Object>> conversations(Authentication a){ var me=me(a);
  return convs.findByParticipantAOrParticipantB(me,me).stream().map(c->Map.<String,Object>of(
   "id",c.id,"swapRequestId",c.swapRequest.id,
   "with",c.participantA.id.equals(me.id)?c.participantB.fullName:c.participantA.fullName)).toList(); }
 @GetMapping("/conversations/{id}/messages") List<Map<String,Object>> msgs(Authentication a,@PathVariable Long id){
  var c=participantConv(a,id);
  return messages.findByConversationOrderByCreatedAtAsc(c).stream().map(m->Map.<String,Object>of(
   "id",m.id,"senderName",m.sender.fullName,"body",m.body,"at",String.valueOf(m.createdAt))).toList(); }
 @PostMapping("/conversations/{id}/messages") Map<String,Object> send(Authentication a,@PathVariable Long id,@Valid @RequestBody MessageReq r){
  var c=participantConv(a,id); var m=new Message(); m.conversation=c; m.sender=me(a); m.body=r.body(); messages.save(m);
  var other=c.participantA.id.equals(me(a).id)?c.participantB:c.participantA;
  core.notify(other,"New message from "+me(a).fullName);
  return Map.of("id",m.id,"body",m.body); }
 Conversation participantConv(Authentication a,Long id){
  var c=convs.findById(id).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Conversation not found"));
  own(c.participantA.id.equals(me(a).id)||c.participantB.id.equals(me(a).id)); return c; }

 @PostMapping("/reviews") Map<String,Object> review(Authentication a,@Valid @RequestBody ReviewReq r){
  var me=me(a); var ses=sessions.findById(r.sessionId()).orElseThrow(()->CoreService.err(HttpStatus.NOT_FOUND,"Session not found"));
  own(ses.teacher.id.equals(me.id)||ses.learner.id.equals(me.id));
  if(ses.status!=Enums.SessionStatus.COMPLETED) throw CoreService.err(HttpStatus.CONFLICT,"Session not completed");
  if(reviews.existsBySessionAndReviewer(ses,me)) throw CoreService.err(HttpStatus.CONFLICT,"Already reviewed");
  var rev=new Review(); rev.session=ses; rev.reviewer=me;
  rev.reviewee=ses.teacher.id.equals(me.id)?ses.learner:ses.teacher; rev.rating=r.rating(); rev.comment=r.comment();
  reviews.save(rev); return Map.of("id",rev.id,"rating",rev.rating); }
 @PostMapping("/reports") Map<String,Object> report(Authentication a,@Valid @RequestBody ReportReq r){
  var rep=new Report(); rep.reporter=me(a); rep.targetType=r.targetType(); rep.targetId=r.targetId(); rep.reason=r.reason();
  reports.save(rep); return Map.of("id",rep.id,"status",rep.status); }
}
